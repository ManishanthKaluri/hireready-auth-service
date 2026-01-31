package com.hireready.auth.service;

import com.hireready.auth.dto.LoginRequest;
import com.hireready.auth.dto.LoginResponse;
import com.hireready.auth.dto.RegisterRequest;

public interface AuthService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}

