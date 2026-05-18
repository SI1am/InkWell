package com.inkwell.post.repository;

import com.inkwell.post.domain.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, String> {
    Optional<Post> findBySlug(String slug);
    List<Post> findByStatusOrderByPublishedAtDesc(String status);
    List<Post> findByAuthorIdOrderByCreatedAtDesc(String authorId);
    List<Post> findByCommunityIdAndStatusOrderByPublishedAtDesc(String communityId, String status);
}
