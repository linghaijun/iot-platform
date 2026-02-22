package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.result.Result;
import com.iot.device.entity.DeviceType;
import com.iot.device.service.DeviceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/device-types")
@RequiredArgsConstructor
@Tag(name = "设备类型管理", description = "设备类型 CRUD 接口")
public class DeviceTypeController {
    
    private final DeviceTypeService deviceTypeService;
    
    @GetMapping
    @Operation(summary = "分页查询设备类型")
    public Result<IPage<DeviceType>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "typeName", required = false) String typeName,
            @RequestParam(value = "typeCode", required = false) String typeCode) {
        return Result.success(deviceTypeService.pageDeviceType(pageNum, pageSize, typeName, typeCode));
    }
    
    @GetMapping("/list")
    @Operation(summary = "获取所有设备类型")
    public Result<List<DeviceType>> list() {
        return Result.success(deviceTypeService.list());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取设备类型详情")
    public Result<DeviceType> get(@PathVariable Long id) {
        DeviceType deviceType = deviceTypeService.getById(id);
        if (deviceType == null) {
            return Result.error("设备类型不存在");
        }
        return Result.success(deviceType);
    }
    
    @PostMapping
    @Operation(summary = "创建设备类型")
    public Result<Boolean> create(@RequestBody DeviceType deviceType) {
        boolean success = deviceTypeService.createDeviceType(deviceType);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping
    @Operation(summary = "更新设备类型")
    public Result<Boolean> update(@RequestBody DeviceType deviceType) {
        boolean success = deviceTypeService.updateDeviceType(deviceType);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除设备类型")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = deviceTypeService.deleteDeviceType(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
