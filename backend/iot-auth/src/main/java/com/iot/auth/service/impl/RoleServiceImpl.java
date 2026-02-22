package com.iot.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.iot.auth.entity.Permission;
import com.iot.auth.entity.Role;
import com.iot.auth.entity.RolePermission;
import com.iot.auth.mapper.PermissionMapper;
import com.iot.auth.mapper.RoleMapper;
import com.iot.auth.mapper.RolePermissionMapper;
import com.iot.auth.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
    
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;
    
    @Override
    public Role findByCode(String code) {
        return lambdaQuery()
                .eq(Role::getRoleCode, code)
                .one();
    }
    
    @Override
    public List<Permission> getRolePermissions(Long roleId) {
        return roleMapper.findPermissionsByRoleId(roleId);
    }
    
    @Override
    @Transactional
    public boolean assignPermissions(Long roleId, List<Long> permissionIds) {
        rolePermissionMapper.deleteByRoleId(roleId);
        
        for (Long permissionId : permissionIds) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rolePermissionMapper.insert(rp);
        }
        return true;
    }
    
    @Override
    public boolean createRole(Role role) {
        Role existRole = findByCode(role.getRoleCode());
        if (existRole != null) {
            throw new RuntimeException("角色编码已存在");
        }
        return save(role);
    }
    
    @Override
    public boolean updateRole(Role role) {
        Role existRole = getById(role.getId());
        if (existRole == null) {
            throw new RuntimeException("角色不存在");
        }
        if (!existRole.getRoleCode().equals(role.getRoleCode())) {
            Role codeRole = findByCode(role.getRoleCode());
            if (codeRole != null) {
                throw new RuntimeException("角色编码已存在");
            }
        }
        return updateById(role);
    }
}
