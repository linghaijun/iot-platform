package com.iot.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.auth.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    
    List<Permission> findByResource(String resource);
}
