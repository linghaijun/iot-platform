package com.iot.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.auth.entity.Permission;
import com.iot.auth.service.PermissionService;
import com.iot.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "权限管理", description = "权限 CRUD 接口")
public class PermissionController {
    
    private final PermissionService permissionService;
    
    @GetMapping
    @Operation(summary = "获取所有权限")
    public Result<List<Permission>> list() {
        return Result.success(permissionService.list());
    }
    
    @GetMapping("/page")
    @Operation(summary = "分页查询权限")
    public Result<IPage<Permission>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "permissionName", required = false) String permissionName,
            @RequestParam(value = "resource", required = false) String resource) {
        Page<Permission> page = new Page<>(pageNum, pageSize);
        IPage<Permission> result = permissionService.lambdaQuery()
                .like(permissionName != null, Permission::getPermissionName, permissionName)
                .like(resource != null, Permission::getResource, resource)
                .page(page);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取权限详情")
    public Result<Permission> get(@PathVariable Long id) {
        Permission permission = permissionService.getById(id);
        if (permission == null) {
            return Result.error("权限不存在");
        }
        return Result.success(permission);
    }
    
    @PostMapping
    @Operation(summary = "创建权限")
    public Result<Boolean> create(@RequestBody Permission permission) {
        boolean success = permissionService.save(permission);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新权限")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody Permission permission) {
        permission.setId(id);
        boolean success = permissionService.updateById(permission);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = permissionService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
