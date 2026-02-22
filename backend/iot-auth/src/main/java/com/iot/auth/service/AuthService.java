package com.iot.auth.service;

import com.iot.auth.dto.LoginRequest;
import com.iot.auth.dto.LoginResponse;
import com.iot.auth.dto.UserInfoResponse;

public interface AuthService {
    
    LoginResponse login(LoginRequest request);
    
    LoginResponse refreshToken(String refreshToken);
    
    void logout(String token);
    
    UserInfoResponse getCurrentUser(String token);
}
