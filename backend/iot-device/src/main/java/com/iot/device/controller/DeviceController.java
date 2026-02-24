package com.iot.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.common.page.PageResult;
import com.iot.common.result.Result;
import com.iot.device.dto.DeviceLocationDTO;
import com.iot.device.dto.DevicePositionDTO;
import com.iot.device.dto.DeviceStatisticsDTO;
import com.iot.device.dto.HouseViewDeviceDTO;
import com.iot.device.dto.RegionStatisticsDTO;
import com.iot.device.entity.Device;
import com.iot.device.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Tag(name = "设备管理", description = "设备 CRUD 接口")
public class DeviceController {
    
    private final DeviceService deviceService;
    
    @GetMapping
    @Operation(summary = "分页查询设备")
    public Result<PageResult<Device>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "deviceName", required = false) String deviceName,
            @RequestParam(value = "deviceCode", required = false) String deviceCode,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "groupId", required = false) Long groupId) {
        IPage<Device> iPage = deviceService.pageDevice(pageNum, pageSize, deviceName, deviceCode, status, groupId);
        PageResult<Device> pageResult = new PageResult<>(iPage.getRecords(), iPage.getTotal(), (int) iPage.getCurrent(), (int) iPage.getSize());
        return Result.success(pageResult);
    }
    
    @GetMapping("/list")
    @Operation(summary = "获取所有设备")
    public Result<List<Device>> list() {
        return Result.success(deviceService.list());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取设备详情")
    public Result<Device> get(@PathVariable("id") Long id) {
        Device device = deviceService.getById(id);
        if (device == null) {
            return Result.error("设备不存在");
        }
        return Result.success(device);
    }
    
    @GetMapping("/code/{deviceCode}")
    @Operation(summary = "根据设备编码查询")
    public Result<Device> getByCode(@PathVariable String deviceCode) {
        Device device = deviceService.getByDeviceCode(deviceCode);
        if (device == null) {
            return Result.error("设备不存在");
        }
        return Result.success(device);
    }
    
    @PostMapping
    @Operation(summary = "创建设备")
    public Result<Boolean> create(@RequestBody Device device) {
        boolean success = deviceService.createDevice(device);
        return success ? Result.success(true) : Result.error("创建失败");
    }
    
    @PutMapping
    @Operation(summary = "更新设备")
    public Result<Boolean> update(@RequestBody Device device) {
        boolean success = deviceService.updateDevice(device);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除设备")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = deviceService.deleteDevice(id);
        return success ? Result.success(true) : Result.error("删除失败");
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "更新设备状态")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam(value = "status") String status) {
        boolean success = deviceService.updateDeviceStatus(id, status);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取设备统计")
    public Result<DeviceStatisticsDTO> getStatistics() {
        return Result.success(deviceService.getDeviceStatistics());
    }
    
    @GetMapping("/locations")
    @Operation(summary = "获取设备位置列表")
    public Result<List<DeviceLocationDTO>> getLocations() {
        return Result.success(deviceService.getDeviceLocations());
    }
    
    @GetMapping("/regions")
    @Operation(summary = "获取区域统计")
    public Result<List<RegionStatisticsDTO>> getRegions() {
        return Result.success(deviceService.getRegionStatistics());
    }
    
    @PutMapping("/{id}/position")
    @Operation(summary = "更新设备位置")
    public Result<Boolean> updatePosition(@PathVariable("id") Long id, @RequestBody DevicePositionDTO position) {
        boolean success = deviceService.updateDevicePosition(id, position);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/house-display")
    @Operation(summary = "更新设备房屋展示配置")
    public Result<Boolean> updateHouseDisplay(@PathVariable("id") Long id, @RequestParam("showInHouse") Boolean showInHouse) {
        boolean success = deviceService.updateHouseDisplay(id, showInHouse);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @GetMapping("/house-view")
    @Operation(summary = "获取房屋视图中的所有设备及其测点数据")
    public Result<List<HouseViewDeviceDTO>> getHouseView() {
        return Result.success(deviceService.getHouseViewDevices());
    }
}
