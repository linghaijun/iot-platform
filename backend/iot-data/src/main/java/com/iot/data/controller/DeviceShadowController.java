package com.iot.data.controller;

import com.iot.common.result.Result;
import com.iot.data.service.DeviceShadowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/device-shadow")
@RequiredArgsConstructor
@Tag(name = "设备影子", description = "设备影子管理接口")
public class DeviceShadowController {
    
    private final DeviceShadowService deviceShadowService;
    
    @GetMapping("/{deviceId}")
    @Operation(summary = "获取设备影子")
    public Result<Map<String, Object>> getShadow(@PathVariable("deviceId") Long deviceId) {
        Map<String, Object> shadow = deviceShadowService.getDeviceShadow(deviceId);
        return Result.success(shadow);
    }
    
    @PostMapping("/batch")
    @Operation(summary = "批量获取设备影子")
    public Result<Map<Long, Map<String, Object>>> getShadowBatch(@RequestBody Map<String, List<Long>> request) {
        List<Long> deviceIds = request.get("deviceIds");
        Map<Long, Map<String, Object>> shadows = deviceShadowService.getDeviceShadowBatch(deviceIds);
        return Result.success(shadows);
    }
    
    @PutMapping("/{deviceId}")
    @Operation(summary = "更新设备影子")
    public Result<Boolean> updateShadow(@PathVariable("deviceId") Long deviceId, @RequestBody Map<String, Object> shadowData) {
        boolean success = deviceShadowService.updateDeviceShadow(deviceId, shadowData);
        return success ? Result.success(true) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{deviceId}")
    @Operation(summary = "清除设备影子")
    public Result<Boolean> clearShadow(@PathVariable("deviceId") Long deviceId) {
        boolean success = deviceShadowService.clearDeviceShadow(deviceId);
        return success ? Result.success(true) : Result.error("清除失败");
    }
}
