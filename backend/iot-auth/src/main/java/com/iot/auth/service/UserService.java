package com.iot.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.auth.entity.User;
import com.iot.auth.dto.UserInfoResponse;

import java.util.List;

public interface UserService extends IService<User> {
    
    User findByUsername(String username);
    
    UserInfoResponse getUserInfo(Long userId);
    
    List<String> getUserPermissions(Long userId);
    
    boolean createUser(User user);
    
    boolean updateUser(User user);
    
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    
    boolean updateStatus(Long userId, Integer status);
}
