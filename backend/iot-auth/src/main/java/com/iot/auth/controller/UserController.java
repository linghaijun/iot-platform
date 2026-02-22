package com.iot.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.iot.auth.dto.ChangePasswordRequest;
import com.iot.auth.dto.UserCreateRequest;
import com.iot.auth.dto.UserInfoResponse;
import com.iot.auth.dto.UserUpdateRequest;
import com.iot.auth.entity.User;
import com.iot.auth.service.UserService;
import com.iot.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户 CRUD 接口")
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    @Operation(summary = "分页查询用户")
    public Result<IPage<User>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "nickname", required = false) String nickname,
            @RequestParam(value = "status", required = false) Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        IPage<User> result = userService.lambdaQuery()
                .like(username != null, User::getUsername, username)
                .like(nickname != null, User::getNickname, nickname)
                .eq(status != null, User::getStatus, status)
                .page(page);
        result.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public Result<UserInfoResponse> get(@PathVariable Long id) {
        UserInfoResponse userInfo = userService.getUserInfo(id);
        if (userInfo == null) {
            return Result.error("用户不存在");
        }
        return Result.success(userInfo);
    }
    
    @PostMapping
    @Operation(summary = "创建用户")
    public Result<Boolean> create(@Valid @RequestBody UserCreateRequest request) {
        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(request.getPassword());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setNickname(request.getNickname());
            user.setRoleId(request.getRoleId());
            boolean success = userService.createUser(user);
            return success ? Result.success(true) : Result.error("创建失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新用户")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        try {
            User user = new User();
            user.setId(id);
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setNickname(request.getNickname());
            user.setAvatar(request.getAvatar());
            user.setRoleId(request.getRoleId());
            user.setStatus(request.getStatus());
            boolean success = userService.updateUser(user);
            return success ? Result.success(true) : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = userService.removeById(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "更新用户状态")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam(value = "status") Integer status) {
        try {
            boolean success = userService.updateStatus(id, status);
            return success ? Result.success(true) : Result.error("更新失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/{id}/password")
    @Operation(summary = "修改密码")
    public Result<Boolean> changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        try {
            boolean success = userService.changePassword(id, request.getOldPassword(), request.getNewPassword());
            return success ? Result.success(true) : Result.error("修改失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
