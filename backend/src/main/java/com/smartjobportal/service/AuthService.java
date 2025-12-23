package com.smartjobportal.service;

import com.smartjobportal.dto.RegisterRequest;
import com.smartjobportal.dto.LoginRequest;
import com.smartjobportal.dto.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
