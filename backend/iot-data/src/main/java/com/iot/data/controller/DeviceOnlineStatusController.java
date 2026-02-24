package com.iot.data.controller;

import com.iot.common.result.Result;
import com.iot.data.dto.DeviceOnlineStatusDTO;
import com.iot.data.dto.DeviceStatusEventDTO;
import com.iot.data.service.DeviceOnlineStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Tag(name = "设备在线状态", description = "设备在线状态管理接口")
public class DeviceOnlineStatusController {

    private final DeviceOnlineStatusService deviceOnlineStatusService;

    @GetMapping("/{deviceId}/online-status")
    @Operation(summary = "获取设备在线状态")
    public Result<DeviceOnlineStatusDTO> getOnlineStatus(@PathVariable Long deviceId) {
        DeviceOnlineStatusDTO status = deviceOnlineStatusService.getOnlineStatus(deviceId);
        if (status == null) {
            return Result.error("设备在线状态不存在");
        }
        return Result.success(status);
    }

    @GetMapping("/{deviceId}/online-duration")
    @Operation(summary = "获取设备在线时长")
    public Result<Long> getOnlineDuration(@PathVariable Long deviceId) {
        long duration = deviceOnlineStatusService.getOnlineDuration(deviceId);
        return Result.success(duration);
    }

    @GetMapping("/{deviceId}/status-history")
    @Operation(summary = "获取设备状态变更历史")
    public Result<List<DeviceStatusEventDTO>> getStatusHistory(
            @PathVariable Long deviceId,
            @RequestParam(value = "limit", defaultValue = "20") int limit) {
        List<DeviceStatusEventDTO> history = deviceOnlineStatusService.getStatusHistory(deviceId, limit);
        return Result.success(history);
    }

    @GetMapping("/online")
    @Operation(summary = "获取所有在线设备ID")
    public Result<List<Long>> getAllOnlineDevices() {
        List<Long> onlineDevices = deviceOnlineStatusService.getOnlineDeviceIds();
        return Result.success(onlineDevices);
    }
}
