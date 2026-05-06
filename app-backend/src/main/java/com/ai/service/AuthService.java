package com.ai.service;

import com.ai.dto.LoginRequest;
import com.ai.dto.RegisterRequest;
import com.ai.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    String login(LoginRequest request);
    void logout();
}