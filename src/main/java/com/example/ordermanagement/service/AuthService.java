package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.request.LoginRequest;
import com.example.ordermanagement.dto.request.RegisterRequest;
import com.example.ordermanagement.dto.response.AuthResponse;
import com.example.ordermanagement.dto.response.UserResponse;

public interface AuthService {
    AuthResponse login(LoginRequest loginRequest);
    UserResponse register(RegisterRequest registerRequest);
}
