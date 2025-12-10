package com.authentication.service.service;

import com.authentication.service.dtos.AuthResponse;
import com.authentication.service.dtos.LoginRequest;
import com.authentication.service.dtos.RegisterRequest;

public interface AuthService {
	
	AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void logout(String token);
	AuthResponse validateToken(String token);
}
