package com.iot.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.auth.entity.Permission;
import com.iot.auth.mapper.PermissionMapper;
import com.iot.auth.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {
    
    @Override
    public List<Permission> findByResource(String resource) {
        return lambdaQuery()
                .eq(Permission::getResource, resource)
                .list();
    }
}
