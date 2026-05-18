package com.inkwell.post.controller;

import com.inkwell.post.domain.Post;
import com.inkwell.post.repository.PostRepository;
import com.inkwell.post.util.HtmlSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostRepository postRepository;

    @GetMapping("/feed/published")
    public ResponseEntity<List<Post>> getPublishedFeed() {
        List<Post> posts = postRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED");
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<Post> getPostById(@PathVariable("postId") String postId) {
        return postRepository.findById(postId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<Post> getPostBySlug(@PathVariable("slug") String slug) {
        return postRepository.findBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Post post) {
        try {
            post.setPostId(UUID.randomUUID().toString());
            post.setContent(HtmlSanitizer.sanitize(post.getContent()));
            post.setExcerpt(HtmlSanitizer.sanitize(post.getExcerpt()));
            post.setSlug(post.getTitle().toLowerCase().replaceAll("[^a-z0-9\\s]", "").replaceAll("\\s+", "-") + "-" + new Random().nextInt(100));
            post.setViewCount(0);
            post.setLikesCount(0);
            post.setCreatedAt(Instant.now());
            if ("PUBLISHED".equals(post.getStatus())) {
                post.setPublishedAt(Instant.now());
            }
            Post saved = postRepository.save(post);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{postId}")
    public ResponseEntity<?> updatePost(@PathVariable("postId") String postId, @RequestBody Post postData) {
        return postRepository.findById(postId)
                .map(post -> {
                    post.setTitle(postData.getTitle());
                    post.setContent(HtmlSanitizer.sanitize(postData.getContent()));
                    post.setExcerpt(HtmlSanitizer.sanitize(postData.getExcerpt()));
                    post.setFeaturedImageUrl(postData.getFeaturedImageUrl());
                    post.setStatus(postData.getStatus());
                    if ("PUBLISHED".equals(postData.getStatus()) && post.getPublishedAt() == null) {
                        post.setPublishedAt(Instant.now());
                    }
                    Post saved = postRepository.save(post);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable("postId") String postId) {
        if (postRepository.existsById(postId)) {
            postRepository.deleteById(postId);
            return ResponseEntity.ok(Map.of("message", "Post deleted successfully"));
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{postId}/view")
    public ResponseEntity<?> incrementView(@PathVariable("postId") String postId) {
        return postRepository.findById(postId)
                .map(post -> {
                    post.setViewCount(post.getViewCount() + 1);
                    postRepository.save(post);
                    return ResponseEntity.ok(Map.of("views", post.getViewCount()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{postId}/like")
    public ResponseEntity<?> toggleLike(@PathVariable("postId") String postId) {
        return postRepository.findById(postId)
                .map(post -> {
                    post.setLikesCount(post.getLikesCount() + 1);
                    postRepository.save(post);
                    return ResponseEntity.ok(Map.of("likes", post.getLikesCount()));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/community/{communityId}")
    public ResponseEntity<List<Post>> getCommunityPosts(@PathVariable("communityId") String communityId) {
        List<Post> posts = postRepository.findByCommunityIdAndStatusOrderByPublishedAtDesc(communityId, "PUBLISHED");
        return ResponseEntity.ok(posts);
    }
}
