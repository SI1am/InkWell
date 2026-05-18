package com.inkwell.comment.controller;

import com.inkwell.comment.domain.Comment;
import com.inkwell.comment.dto.CommentNode;
import com.inkwell.comment.repository.CommentRepository;
import com.inkwell.comment.util.HtmlSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/comments")
public class CommentController {

    @Autowired
    private CommentRepository commentRepository;

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentNode>> getPostCommentTree(@PathVariable("postId") String postId) {
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);

        List<CommentNode> rootNodes = new ArrayList<>();
        Map<String, CommentNode> nodeMap = new HashMap<>();

        // Create tree nodes
        for (Comment c : comments) {
            CommentNode node = new CommentNode(c);
            nodeMap.put(node.getCommentId(), node);
        }

        // Connect hierarchy
        for (Comment c : comments) {
            CommentNode node = nodeMap.get(c.getCommentId());
            if (c.getParentCommentId() == null) {
                rootNodes.add(node);
            } else {
                CommentNode parent = nodeMap.get(c.getParentCommentId());
                if (parent != null) {
                    parent.getReplies().add(node);
                } else {
                    // Orphan fallback
                    rootNodes.add(node);
                }
            }
        }

        return ResponseEntity.ok(rootNodes);
    }

    @PostMapping
    public ResponseEntity<?> addComment(@RequestBody Comment comment) {
        try {
            comment.setCommentId(UUID.randomUUID().toString());
            comment.setContent(HtmlSanitizer.sanitize(comment.getContent()));
            comment.setLikesCount(0);
            comment.setStatus("APPROVED");
            Comment saved = commentRepository.save(comment);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{commentId}/like")
    public ResponseEntity<?> likeComment(@PathVariable("commentId") String commentId) {
        return commentRepository.findById(commentId)
                .map(c -> {
                    c.setLikesCount(c.getLikesCount() + 1);
                    commentRepository.save(c);
                    return ResponseEntity.ok(Map.of("likes", c.getLikesCount()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> softDeleteComment(@PathVariable("commentId") String commentId) {
        return commentRepository.findById(commentId)
                .map(c -> {
                    c.setStatus("DELETED");
                    c.setContent("[comment deleted by user]");
                    commentRepository.save(c);
                    return ResponseEntity.ok(Map.of("message", "Comment deleted (soft-delete applied)"));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
