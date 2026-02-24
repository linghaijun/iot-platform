package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.result.Result;
import com.iot.device.dto.PointChartConfigDTO;
import com.iot.device.dto.PointDisplayConfigDTO;
import com.iot.device.entity.DevicePoint;
import com.iot.device.service.DevicePointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/device-points")
@RequiredArgsConstructor
@Tag(name = "设备测点管理", description = "设备测点实例 CRUD 接口")
public class DevicePointController {
    
    private final DevicePointService devicePointService;
    
    @GetMapping
    @Operation(summary = "分页查询设备测点")
    public Result<IPage<DevicePoint>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "deviceId", required = false) Long deviceId,
            @RequestParam(value = "pointIdentifier", required = false) String pointIdentifier) {
        return Result.success(devicePointService.pageDevicePoint(pageNum, pageSize, deviceId, pointIdentifier));
    }
    
    @GetMapping("/device/{deviceId}")
    @Operation(summary = "根据设备获取测点列表")
    public Result<List<DevicePoint>> listByDevice(@PathVariable("deviceId") Long deviceId) {
        return Result.success(devicePointService.listByDeviceId(deviceId));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取测点详情")
    public Result<DevicePoint> get(@PathVariable("id") Long id) {
        DevicePoint point = devicePointService.getById(id);
        if (point == null) {
            return Result.error("测点不存在");
        }
        return Result.success(point);
    }
    
    @PostMapping
    @Operation(summary = "创建设备测点")
    public Result<Boolean> create(@RequestBody DevicePoint devicePoint) {
        boolean success = devicePointService.createDevicePoint(devicePoint);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping
    @Operation(summary = "更新设备测点")
    public Result<Boolean> update(@RequestBody DevicePoint devicePoint) {
        boolean success = devicePointService.updateDevicePoint(devicePoint);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除设备测点")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = devicePointService.deleteDevicePoint(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
    
    @GetMapping("/chart-config/{deviceId}")
    @Operation(summary = "获取设备测点图表配置")
    public Result<List<PointChartConfigDTO>> getChartConfig(@PathVariable("deviceId") Long deviceId) {
        return Result.success(devicePointService.getChartConfig(deviceId));
    }
    
    @PutMapping("/chart-config/{pointId}")
    @Operation(summary = "更新测点聚合配置")
    public Result<Boolean> updateChartConfig(
            @PathVariable("pointId") Long pointId,
            @RequestParam("aggregationType") String aggregationType) {
        boolean success = devicePointService.updateAggregationType(pointId, aggregationType);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/house-display")
    @Operation(summary = "更新测点房屋展示配置")
    public Result<Boolean> updateHouseDisplay(@PathVariable("id") Long id, @RequestBody PointDisplayConfigDTO config) {
        boolean success = devicePointService.updateHouseDisplay(id, config);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @PutMapping("/house-display/batch")
    @Operation(summary = "批量更新测点房屋展示配置")
    public Result<Boolean> batchUpdateHouseDisplay(@RequestBody List<PointDisplayConfigDTO> configs) {
        boolean success = devicePointService.batchUpdateHouseDisplay(configs);
        return success ? Result.success(true) : Result.error("更新失败");
    }
}
