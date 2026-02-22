package com.iot.auth.config;

import com.iot.auth.entity.Role;
import com.iot.auth.entity.User;
import com.iot.auth.mapper.RoleMapper;
import com.iot.auth.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        initAdminUser();
    }
    
    private void initAdminUser() {
        User admin = userMapper.findByUsername("admin");
        if (admin != null) {
            String correctHash = passwordEncoder.encode("admin123");
            if (!passwordEncoder.matches("admin123", admin.getPassword())) {
                log.info("Updating admin password hash...");
                admin.setPassword(correctHash);
                userMapper.updateById(admin);
                log.info("Admin password updated successfully");
            }
        }
    }
}
