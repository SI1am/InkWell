package com.inkwell.auth.service;

import com.inkwell.auth.domain.User;
import com.inkwell.auth.dto.RegisterRequest;
import java.util.Map;
import java.util.Optional;

public interface AuthService {
    User register(RegisterRequest request);
    Map<String, Object> login(String email, String password);
    Optional<User> getProfile(String userId);
    User updateProfile(String userId, User profileData);
    User seedInternalUser(User seedUser);
}
