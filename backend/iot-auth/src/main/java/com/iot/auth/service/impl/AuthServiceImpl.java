package com.iot.auth.service.impl;

import com.iot.auth.dto.LoginRequest;
import com.iot.auth.dto.LoginResponse;
import com.iot.auth.dto.UserInfoResponse;
import com.iot.auth.entity.Role;
import com.iot.auth.entity.User;
import com.iot.auth.service.AuthService;
import com.iot.auth.service.RoleService;
import com.iot.auth.service.UserService;
import com.iot.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final UserService userService;
    private final RoleService roleService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    
    private final ConcurrentHashMap<String, String> refreshTokenStore = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Boolean> tokenBlacklist = new ConcurrentHashMap<>();
    
    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());
        User user = userService.findByUsername(request.getUsername());
        if (user == null) {
            log.warn("User not found: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }
        
        log.info("User found: {}, status: {}, password hash: {}", user.getUsername(), user.getStatus(), user.getPassword());
        
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Password mismatch for user: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }
        
        String roleCode = null;
        if (user.getRoleId() != null) {
            Role role = roleService.getById(user.getRoleId());
            if (role != null) {
                roleCode = role.getRoleCode();
            }
        }
        
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRoleId(), roleCode);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        refreshTokenStore.put(refreshToken, user.getUsername());
        
        return new LoginResponse(accessToken, refreshToken, jwtUtil.getAccessTokenExpiration());
    }
    
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("无效的刷新令牌");
        }
        
        if (tokenBlacklist.containsKey(refreshToken)) {
            throw new RuntimeException("令牌已失效");
        }
        
        String username = refreshTokenStore.get(refreshToken);
        if (username == null) {
            throw new RuntimeException("刷新令牌不存在");
        }
        
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        String roleCode = null;
        if (user.getRoleId() != null) {
            Role role = roleService.getById(user.getRoleId());
            if (role != null) {
                roleCode = role.getRoleCode();
            }
        }
        
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRoleId(), roleCode);
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        refreshTokenStore.remove(refreshToken);
        refreshTokenStore.put(newRefreshToken, user.getUsername());
        
        return new LoginResponse(newAccessToken, newRefreshToken, jwtUtil.getAccessTokenExpiration());
    }
    
    @Override
    public void logout(String token) {
        if (token != null && !token.isEmpty()) {
            tokenBlacklist.put(token, true);
            refreshTokenStore.remove(token);
        }
    }
    
    @Override
    public UserInfoResponse getCurrentUser(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("无效的令牌");
        }
        
        if (tokenBlacklist.containsKey(token)) {
            throw new RuntimeException("令牌已失效");
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        return userService.getUserInfo(userId);
    }
}
