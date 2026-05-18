package com.inkwell.post.seeder;

import com.inkwell.post.domain.Post;
import com.inkwell.post.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

@Component
public class DevToDataSeeder implements CommandLineRunner {

    @Autowired
    private PostRepository postRepository;

    @Value("${auth-service.url}")
    private String authServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public void run(String... args) throws Exception {
        if (postRepository.count() > 0) {
            System.out.println("Post database is already seeded.");
            return;
        }

        System.out.println("Post database is empty. Starting Dev.to seeding...");
        try {
            String devToUrl = "https://dev.to/api/articles?per_page=15";
            Map[] articles = restTemplate.getForObject(devToUrl, Map[].class);

            if (articles != null && articles.length > 0) {
                for (Map art : articles) {
                    try {
                        // 1. Seed Author in auth-service internally
                        Map userMap = (Map) art.get("user");
                        String username = (String) userMap.get("username");
                        String authorId = seedAuthorInternally(userMap);

                        // 2. Map Post parameters
                        String title = (String) art.get("title");
                        String description = (String) art.get("description");
                        String coverImage = (String) art.get("cover_image");
                        int readingTime = (Integer) art.get("reading_time");
                        int reactions = (Integer) art.get("public_reactions_count");

                        Post post = new Post();
                        post.setPostId(UUID.randomUUID().toString());
                        post.setAuthorId(authorId);
                        post.setAuthorName(userMap.get("name") != null ? (String) userMap.get("name") : username);
                        post.setAuthorAvatarUrl(userMap.get("profile_image_90") != null ? (String) userMap.get("profile_image_90") : "https://picsum.photos/seed/avatar/128/128");
                        post.setTitle(title);
                        post.setSlug(generateSlug(title));
                        post.setContent(description != null ? description : "Real blogging content from Dev.to.");
                        post.setExcerpt(description);
                        post.setFeaturedImageUrl(coverImage != null ? coverImage : "https://picsum.photos/800/400");
                        post.setStatus("PUBLISHED");
                        post.setReadTimeMin(Math.max(1, readingTime));
                        post.setViewCount(new Random().nextInt(500) + 50);
                        post.setLikesCount(reactions);
                        post.setPublishedAt(Instant.now());

                        postRepository.save(post);
                    } catch (Exception innerEx) {
                        System.err.println("Skipped seeding an individual article due to error: " + innerEx.getMessage());
                    }
                }
                System.out.println("Dev.to seeding completed successfully!");
            }
        } catch (Exception e) {
            System.err.println("Dev.to API call failed. Falling back to local mock seeding... Error: " + e.getMessage());
            seedLocalMockData();
        }
    }

    private String seedAuthorInternally(Map userMap) {
        String username = (String) userMap.get("username");
        String name = (String) userMap.get("name");
        String avatarUrl = (String) userMap.get("profile_image_90");
        String email = username + "@inkwell.com";

        Map<String, Object> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("fullName", name != null ? name : username);
        payload.put("email", email);
        payload.put("avatarUrl", avatarUrl);
        payload.put("role", "AUTHOR");
        payload.put("bio", "Author seeded from Dev.to API.");

        try {
            String registerUrl = authServiceUrl + "/auth/internal/user";
            ResponseEntity<Map> response = restTemplate.postForEntity(registerUrl, payload, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return (String) response.getBody().get("userId");
            }
        } catch (Exception ex) {
            System.err.println("Could not register author internally in auth-service. Falling back to local hardcoded UUID. Error: " + ex.getMessage());
        }
        return UUID.randomUUID().toString(); // Fallback UUID
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("^-|-$", "") + "-" + new Random().nextInt(1000);
    }

    private void seedLocalMockData() {
        System.out.println("Seeding local mock posts...");
        String fallbackAuthorId = UUID.randomUUID().toString();
        List<Post> fallbackPosts = List.of(
            new Post(UUID.randomUUID().toString(), fallbackAuthorId, "Getting Started with Spring Boot Microservices", "getting-started-with-spring-boot-microservices-101", "This is an introductory guide to building independent microservices using Spring Boot, Spring Cloud, and API Gateway solutions.", "An introductory guide to Spring Boot microservices.", "https://picsum.photos/id/1/800/400", "PUBLISHED", 4, 120, 32, Instant.now()),
            new Post(UUID.randomUUID().toString(), fallbackAuthorId, "Designing a Reddit and Medium Combo UI in Angular", "designing-a-reddit-and-medium-combo-ui-in-angular-202", "Learn how to build interactive, fast Single Page Applications (SPA) featuring nested Reddit-style discussion collapsing trees and beautiful Lora Medium article layouts.", "Learn how to build interactive Angular applications.", "https://picsum.photos/id/2/800/400", "PUBLISHED", 5, 230, 48, Instant.now()),
            new Post(UUID.randomUUID().toString(), fallbackAuthorId, "Asynchronous Event Handling with RabbitMQ", "asynchronous-event-handling-with-rabbitmq-303", "A deep-dive tutorial into event-driven design using RabbitMQ topic exchanges and spring AMQP listeners to decouple notification microservices.", "A tutorial on event-driven architectures with RabbitMQ.", "https://picsum.photos/id/3/800/400", "PUBLISHED", 6, 85, 19, Instant.now())
        );
        postRepository.saveAll(fallbackPosts);
        System.out.println("Local mock posts seeded successfully!");
    }
}
