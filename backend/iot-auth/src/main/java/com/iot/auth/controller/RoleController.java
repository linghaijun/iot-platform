package com.iot.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.auth.entity.Permission;
import com.iot.auth.entity.Role;
import com.iot.auth.service.PermissionService;
import com.iot.auth.service.RoleService;
import com.iot.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色 CRUD 接口")
public class RoleController {
    
    private final RoleService roleService;
    private final PermissionService permissionService;
    
    @GetMapping
    @Operation(summary = "获取所有角色")
    public Result<List<Role>> list() {
        return Result.success(roleService.list());
    }
    
    @GetMapping("/page")
    @Operation(summary = "分页查询角色")
    public Result<IPage<Role>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "roleName", required = false) String roleName,
            @RequestParam(value = "roleCode", required = false) String roleCode) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        IPage<Role> result = roleService.lambdaQuery()
                .like(roleName != null, Role::getRoleName, roleName)
                .like(roleCode != null, Role::getRoleCode, roleCode)
                .page(page);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public Result<Role> get(@PathVariable Long id) {
        Role role = roleService.getById(id);
        if (role == null) {
            return Result.error("角色不存在");
        }
        List<Permission> permissions = roleService.getRolePermissions(id);
        role.setPermissions(permissions);
        return Result.success(role);
    }
    
    @PostMapping
    @Operation(summary = "创建角色")
    public Result<Boolean> create(@RequestBody Role role) {
        try {
            boolean success = roleService.createRole(role);
            return success ? Result.success(true) : Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新角色")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Role role) {
        role.setId(id);
        try {
            boolean success = roleService.updateRole(role);
            return success ? Result.success(true) : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = roleService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
    
    @GetMapping("/{id}/permissions")
    @Operation(summary = "获取角色权限")
    public Result<List<Permission>> getPermissions(@PathVariable Long id) {
        List<Permission> permissions = roleService.getRolePermissions(id);
        return Result.success(permissions);
    }
    
    @PostMapping("/{id}/permissions")
    @Operation(summary = "分配角色权限")
    public Result<Boolean> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        try {
            boolean success = roleService.assignPermissions(id, permissionIds);
            return success ? Result.success(true) : Result.error("分配失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
