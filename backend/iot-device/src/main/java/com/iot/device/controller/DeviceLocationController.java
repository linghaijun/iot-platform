package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.result.Result;
import com.iot.device.entity.DeviceLocation;
import com.iot.device.service.DeviceLocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/device-locations")
@RequiredArgsConstructor
@Tag(name = "设备位置管理", description = "设备位置 CRUD 接口")
public class DeviceLocationController {
    
    private final DeviceLocationService deviceLocationService;
    
    @GetMapping
    @Operation(summary = "分页查询设备位置")
    public Result<IPage<DeviceLocation>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "region", required = false) String region,
            @RequestParam(value = "building", required = false) String building) {
        return Result.success(deviceLocationService.pageDeviceLocation(pageNum, pageSize, region, building));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取位置详情")
    public Result<DeviceLocation> get(@PathVariable("id") Long id) {
        DeviceLocation location = deviceLocationService.getById(id);
        if (location == null) {
            return Result.error("位置不存在");
        }
        return Result.success(location);
    }
    
    @PostMapping
    @Operation(summary = "创建位置")
    public Result<Boolean> create(@RequestBody DeviceLocation deviceLocation) {
        boolean success = deviceLocationService.createDeviceLocation(deviceLocation);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping
    @Operation(summary = "更新位置")
    public Result<Boolean> update(@RequestBody DeviceLocation deviceLocation) {
        boolean success = deviceLocationService.updateDeviceLocation(deviceLocation);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除位置")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = deviceLocationService.deleteDeviceLocation(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
