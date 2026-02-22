package com.iot.device.controller;

import com.iot.common.result.Result;
import com.iot.device.entity.Device;
import com.iot.device.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/device-auth")
@RequiredArgsConstructor
@Tag(name = "设备认证", description = "设备 API Key 认证接口")
public class DeviceAuthController {
    
    private final DeviceService deviceService;
    
    @GetMapping("/validate")
    @Operation(summary = "验证设备 API Key")
    public Result<Boolean> validateApiKey(
            @RequestParam(value = "deviceCode") String deviceCode,
            @RequestParam(value = "apiKey") String apiKey) {
        boolean valid = deviceService.validateApiKey(deviceCode, apiKey);
        return Result.success(valid);
    }
    
    @PostMapping("/refresh-key/{deviceId}")
    @Operation(summary = "刷新设备 API Key")
    public Result<String> refreshApiKey(@PathVariable Long deviceId) {
        Device device = deviceService.getById(deviceId);
        if (device == null) {
            return Result.error("设备不存在");
        }
        String newApiKey = "iot_" + cn.hutool.core.util.IdUtil.fastSimpleUUID();
        Device updateDevice = new Device();
        updateDevice.setId(deviceId);
        updateDevice.setApiKey(newApiKey);
        deviceService.updateById(updateDevice);
        return Result.success(newApiKey);
    }
}
