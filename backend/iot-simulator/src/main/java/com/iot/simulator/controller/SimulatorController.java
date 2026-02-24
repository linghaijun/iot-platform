package com.iot.simulator.controller;

import com.iot.common.result.Result;
import com.iot.simulator.client.DeviceServiceClient;
import com.iot.simulator.dto.DeviceControlRequest;
import com.iot.simulator.dto.RealDeviceDTO;
import com.iot.simulator.dto.SimulatorConfigRequest;
import com.iot.simulator.dto.SimulatorStatusResponse;
import com.iot.simulator.entity.SimulatorConfigEntity;
import com.iot.simulator.entity.SimulatorInstance;
import com.iot.simulator.service.SimulatorControlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/simulator")
@Tag(name = "模拟器管理", description = "模拟器控制接口")
public class SimulatorController {
    
    @Autowired
    private SimulatorControlService simulatorControlService;
    
    @Autowired
    private DeviceServiceClient deviceServiceClient;
    
    @PostMapping("/configure")
    @Operation(summary = "配置模拟器")
    public Result<SimulatorInstance> configure(
            @RequestParam(required = false) Long configId,
            @RequestBody SimulatorConfigRequest request) {
        try {
            // 如果没有 configId，先保存配置获取 ID
            if (configId == null) {
                String name = request.getName() != null ? request.getName() : "Default Simulator";
                configId = simulatorControlService.saveConfig(name, request);
            }
            SimulatorInstance instance = simulatorControlService.configure(configId, request);
            return Result.success(instance);
        } catch (Exception e) {
            return Result.error("Configuration failed: " + e.getMessage());
        }
    }
    
    @PostMapping("/save-config")
    @Operation(summary = "保存模拟器配置")
    public Result<Long> saveConfig(@RequestBody SimulatorConfigRequest request) {
        try {
            String name = request.getName() != null ? request.getName() : "Default Simulator";
            Long configId;
            if (request.getConfigId() != null) {
                configId = simulatorControlService.updateConfig(request.getConfigId(), request);
            } else {
                configId = simulatorControlService.saveConfig(name, request);
            }
            return Result.success(configId);
        } catch (Exception e) {
            return Result.error("Save config failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/configs")
    @Operation(summary = "获取所有模拟器配置")
    public Result<List<SimulatorConfigEntity>> listConfigs() {
        return Result.success(simulatorControlService.listConfigs());
    }
    
    @PostMapping("/load-config/{configId}")
    @Operation(summary = "加载模拟器配置")
    public Result<SimulatorInstance> loadConfig(@PathVariable("configId") Long configId) {
        try {
            SimulatorInstance instance = simulatorControlService.loadConfig(configId);
            return Result.success(instance);
        } catch (Exception e) {
            return Result.error("Load config failed: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/configs/{configId}")
    @Operation(summary = "删除模拟器配置")
    public Result<Boolean> deleteConfig(@PathVariable("configId") Long configId) {
        try {
            boolean success = simulatorControlService.deleteConfig(configId);
            return success ? Result.success(true) : Result.error("Delete failed");
        } catch (Exception e) {
            return Result.error("Delete config failed: " + e.getMessage());
        }
    }
    
    @GetMapping("/devices")
    @Operation(summary = "获取所有真实设备")
    public Result<List<RealDeviceDTO>> getAllDevices() {
        return Result.success(deviceServiceClient.getAllDevices());
    }
    
    @PostMapping("/start")
    @Operation(summary = "启动模拟器")
    public Result<String> start(@RequestParam("configId") Long configId) {
        try {
            simulatorControlService.start(configId);
            return Result.success("Simulator started successfully");
        } catch (Exception e) {
            return Result.error("Failed to start simulator: " + e.getMessage());
        }
    }
    
    @PostMapping("/stop")
    @Operation(summary = "停止模拟器")
    public Result<String> stop(@RequestParam("configId") Long configId) {
        try {
            simulatorControlService.stop(configId);
            return Result.success("Simulator stopped successfully");
        } catch (Exception e) {
            return Result.error("Failed to stop simulator: " + e.getMessage());
        }
    }
    
    @PostMapping("/pause")
    @Operation(summary = "暂停模拟器")
    public Result<String> pause(@RequestParam("configId") Long configId) {
        try {
            simulatorControlService.pause(configId);
            return Result.success("Simulator paused successfully");
        } catch (Exception e) {
            return Result.error("Failed to pause simulator: " + e.getMessage());
        }
    }
    
    @PostMapping("/resume")
    @Operation(summary = "恢复模拟器")
    public Result<String> resume(@RequestParam("configId") Long configId) {
        try {
            simulatorControlService.resume(configId);
            return Result.success("Simulator resumed successfully");
        } catch (Exception e) {
            return Result.error("Failed to resume simulator: " + e.getMessage());
        }
    }
    
    @GetMapping("/status")
    @Operation(summary = "获取模拟器状态")
    public Result<?> getStatus(@RequestParam(required = false,value = "configId") Long configId) {
        if (configId != null) {
            return Result.success(simulatorControlService.getStatus(configId));
        } else {
            return Result.success(simulatorControlService.getAllStatus());
        }
    }
    
    @PostMapping("/device/offline")
    @Operation(summary = "触发设备离线")
    public Result<String> triggerDeviceOffline(
            @RequestParam("configId") Long configId,
            @RequestBody DeviceControlRequest request) {
        try {
            simulatorControlService.triggerDeviceOffline(configId, request.getDeviceId());
            return Result.success("Device offline event triggered");
        } catch (Exception e) {
            return Result.error("Failed to trigger offline event: " + e.getMessage());
        }
    }
    
    @PostMapping("/device/online")
    @Operation(summary = "触发设备上线")
    public Result<String> triggerDeviceOnline(
            @RequestParam Long configId,
            @RequestBody DeviceControlRequest request) {
        try {
            simulatorControlService.triggerDeviceOnline(configId, request.getDeviceId());
            return Result.success("Device online event triggered");
        } catch (Exception e) {
            return Result.error("Failed to trigger online event: " + e.getMessage());
        }
    }
    
    @PostMapping("/device/alert")
    @Operation(summary = "触发设备告警")
    public Result<String> triggerAlert(
            @RequestParam Long configId,
            @RequestBody DeviceControlRequest request) {
        try {
            String alertType = request.getParameters() != null 
                ? (String) request.getParameters().getOrDefault("alertType", "threshold") 
                : "threshold";
            String message = request.getParameters() != null 
                ? (String) request.getParameters().getOrDefault("message", "Alert triggered") 
                : "Alert triggered";
            simulatorControlService.triggerAlert(configId, request.getDeviceId(), alertType, message);
            return Result.success("Alert triggered successfully");
        } catch (Exception e) {
            return Result.error("Failed to trigger alert: " + e.getMessage());
        }
    }
}
