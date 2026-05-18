package com.inkwell.comment.dto;

import com.inkwell.comment.domain.Comment;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class CommentNode {
    private String commentId;
    private String postId;
    private String authorId;
    private String authorName;
    private String authorAvatarUrl;
    private String parentCommentId;
    private String content;
    private int likesCount;
    private String status;
    private Instant createdAt;
    private List<CommentNode> replies = new ArrayList<>();

    public CommentNode(Comment comment) {
        this.commentId = comment.getCommentId();
        this.postId = comment.getPostId();
        this.authorId = comment.getAuthorId();
        this.authorName = comment.getAuthorName();
        this.authorAvatarUrl = comment.getAuthorAvatarUrl();
        this.parentCommentId = comment.getParentCommentId();
        this.content = comment.getContent();
        this.likesCount = comment.getLikesCount();
        this.status = comment.getStatus();
        this.createdAt = comment.getCreatedAt();
    }

    // Getters and Setters
    public String getCommentId() { return commentId; }
    public void setCommentId(String commentId) { this.commentId = commentId; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorAvatarUrl() { return authorAvatarUrl; }
    public void setAuthorAvatarUrl(String authorAvatarUrl) { this.authorAvatarUrl = authorAvatarUrl; }

    public String getParentCommentId() { return parentCommentId; }
    public void setParentCommentId(String parentCommentId) { this.parentCommentId = parentCommentId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getLikesCount() { return likesCount; }
    public void setLikesCount(int likesCount) { this.likesCount = likesCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<CommentNode> getReplies() { return replies; }
    public void setReplies(List<CommentNode> replies) { this.replies = replies; }
}
