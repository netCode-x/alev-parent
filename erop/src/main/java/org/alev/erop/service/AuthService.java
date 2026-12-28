package org.alev.erop.service;

import org.alev.erop.dto.LoginRequest;
import org.alev.erop.dto.LoginResponse;
import org.alev.erop.dto.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest req);
    LoginResponse register(RegisterRequest req);
}