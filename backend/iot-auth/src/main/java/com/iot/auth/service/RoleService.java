package com.iot.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.iot.auth.entity.Permission;
import com.iot.auth.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {
    
    Role findByCode(String code);
    
    List<Permission> getRolePermissions(Long roleId);
    
    boolean assignPermissions(Long roleId, List<Long> permissionIds);
    
    boolean createRole(Role role);
    
    boolean updateRole(Role role);
}
