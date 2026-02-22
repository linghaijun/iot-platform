package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.result.Result;
import com.iot.device.entity.DeviceGroup;
import com.iot.device.service.DeviceGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/device-groups")
@RequiredArgsConstructor
@Tag(name = "设备分组管理", description = "设备分组 CRUD 接口")
public class DeviceGroupController {
    
    private final DeviceGroupService deviceGroupService;
    
    @GetMapping
    @Operation(summary = "分页查询设备分组")
    public Result<IPage<DeviceGroup>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "groupName", required = false) String groupName) {
        return Result.success(deviceGroupService.pageDeviceGroup(pageNum, pageSize, groupName));
    }
    
    @GetMapping("/tree")
    @Operation(summary = "获取分组树")
    public Result<List<DeviceGroup>> tree() {
        return Result.success(deviceGroupService.tree());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取分组详情")
    public Result<DeviceGroup> get(@PathVariable Long id) {
        DeviceGroup group = deviceGroupService.getById(id);
        if (group == null) {
            return Result.error("分组不存在");
        }
        return Result.success(group);
    }
    
    @PostMapping
    @Operation(summary = "创建分组")
    public Result<Boolean> create(@RequestBody DeviceGroup deviceGroup) {
        boolean success = deviceGroupService.createDeviceGroup(deviceGroup);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping
    @Operation(summary = "更新分组")
    public Result<Boolean> update(@RequestBody DeviceGroup deviceGroup) {
        boolean success = deviceGroupService.updateDeviceGroup(deviceGroup);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分组")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = deviceGroupService.deleteDeviceGroup(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
