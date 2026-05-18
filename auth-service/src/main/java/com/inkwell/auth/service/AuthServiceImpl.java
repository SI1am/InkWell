package com.inkwell.auth.service;

import com.inkwell.auth.domain.User;
import com.inkwell.auth.dto.RegisterRequest;
import com.inkwell.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE = "READER";
    private static final String DEFAULT_PROVIDER = "LOCAL";
    private static final String DEFAULT_AVATAR_URL = "https://picsum.photos/seed/default-avatar/128/128";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Override
    public User register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setRole(request.getRole() == null ? DEFAULT_ROLE : request.getRole());
        user.setProvider(request.getProvider() == null ? DEFAULT_PROVIDER : request.getProvider());
        user.setBio(request.getBio());
        user.setAvatarUrl(request.getAvatarUrl() == null || request.getAvatarUrl().isBlank() ? DEFAULT_AVATAR_URL : request.getAvatarUrl());
        user.setActive(true);

        return userRepository.save(user);
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        if (!user.isActive()) {
            throw new RuntimeException("Account is suspended");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getUserId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("userId", user.getUserId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("role", user.getRole());
        response.put("avatarUrl", user.getAvatarUrl());

        return response;
    }

    @Override
    public Optional<User> getProfile(String userId) {
        return userRepository.findById(userId);
    }

    @Override
    public User updateProfile(String userId, User profileData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFullName(profileData.getFullName());
        user.setBio(profileData.getBio());
        user.setAvatarUrl(profileData.getAvatarUrl());

        return userRepository.save(user);
    }

    @Override
    public User seedInternalUser(User seedUser) {
        // Idempotent seeding by username or email
        Optional<User> existing = userRepository.findByUsername(seedUser.getUsername());
        if (existing.isPresent()) {
            return existing.get();
        }
        
        Optional<User> existingEmail = userRepository.findByEmail(seedUser.getEmail());
        if (existingEmail.isPresent()) {
            return existingEmail.get();
        }

        if (seedUser.getUserId() == null) {
            seedUser.setUserId(UUID.randomUUID().toString());
        }
        if (seedUser.getPasswordHash() == null) {
            seedUser.setPasswordHash(passwordEncoder.encode("password123"));
        } else {
            seedUser.setPasswordHash(passwordEncoder.encode(seedUser.getPasswordHash()));
        }
        seedUser.setRole(seedUser.getRole() == null ? "AUTHOR" : seedUser.getRole());
        seedUser.setProvider(seedUser.getProvider() == null ? "LOCAL" : seedUser.getProvider());
        seedUser.setActive(true);

        return userRepository.save(seedUser);
    }
}
