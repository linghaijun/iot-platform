package com.iot.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    
    private String secret = "iot-platform-jwt-secret-key-must-be-at-least-256-bits-long";
    
    private Long accessTokenExpiration = 7200000L;
    
    private Long refreshTokenExpiration = 604800000L;
    
    private String header = "Authorization";
    
    private String prefix = "Bearer ";
}
