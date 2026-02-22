package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.result.Result;
import com.iot.device.entity.DeviceTypePoint;
import com.iot.device.service.DeviceTypePointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/device-type-points")
@RequiredArgsConstructor
@Tag(name = "设备类型测点配置", description = "设备类型测点 CRUD 接口")
public class DeviceTypePointController {

    private final DeviceTypePointService deviceTypePointService;

    @GetMapping
    @Operation(summary = "分页查询测点配置")
    public Result<IPage<DeviceTypePoint>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "deviceTypeId", required = false) Long deviceTypeId,
            @RequestParam(value = "pointName", required = false) String pointName) {
        return Result.success(deviceTypePointService.pageDeviceTypePoint(pageNum, pageSize, deviceTypeId, pointName));
    }

    @GetMapping("/device-type/{deviceTypeId}")
    @Operation(summary = "根据设备类型获取测点列表")
    public Result<List<DeviceTypePoint>> listByDeviceType(@PathVariable("deviceTypeId") Long deviceTypeId) {
        return Result.success(deviceTypePointService.listByDeviceTypeId(deviceTypeId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取测点详情")
    public Result<DeviceTypePoint> get(@PathVariable("id") Long id) {
        DeviceTypePoint point = deviceTypePointService.getById(id);
        if (point == null) {
            return Result.error("测点配置不存在");
        }
        return Result.success(point);
    }

    @PostMapping
    @Operation(summary = "创建测点配置")
    public Result<Boolean> create(@RequestBody DeviceTypePoint deviceTypePoint) {
        boolean success = deviceTypePointService.createDeviceTypePoint(deviceTypePoint);
        return success ? Result.success(true) : Result.error("创建失败");
    }

    @PutMapping
    @Operation(summary = "更新测点配置")
    public Result<Boolean> update(@RequestBody DeviceTypePoint deviceTypePoint) {
        boolean success = deviceTypePointService.updateDeviceTypePoint(deviceTypePoint);
        return success ? Result.success(true) : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除测点配置")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = deviceTypePointService.deleteDeviceTypePoint(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
}
