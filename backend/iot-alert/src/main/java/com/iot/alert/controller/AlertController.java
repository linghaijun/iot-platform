package com.iot.alert.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.iot.alert.dto.AlertStatisticsDTO;
import com.iot.alert.entity.AlertRecord;
import com.iot.alert.service.AlertRecordService;
import com.iot.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Tag(name = "告警管理", description = "告警记录管理接口")
public class AlertController {
    
    private final AlertRecordService alertRecordService;
    
    @GetMapping
    @Operation(summary = "分页查询告警")
    public Result<IPage<AlertRecord>> page(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "severity", required = false) String severity,
            @RequestParam(value = "deviceId", required = false) Long deviceId) {
        return Result.success(alertRecordService.pageAlertRecord(pageNum, pageSize, status, severity, deviceId));
    }
    
    @GetMapping("/recent")
    @Operation(summary = "获取最近告警")
    public Result<List<AlertRecord>> getRecentAlerts(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return Result.success(alertRecordService.getRecentAlerts(limit));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取告警详情")
    public Result<AlertRecord> getById(@PathVariable Long id) {
        AlertRecord record = alertRecordService.getById(id);
        if (record == null) {
            return Result.error("告警记录不存在");
        }
        return Result.success(record);
    }
    
    @PutMapping("/{id}/acknowledge")
    @Operation(summary = "确认告警")
    public Result<Boolean> acknowledge(@PathVariable Long id, @RequestParam(value = "userId") Long userId) {
        boolean success = alertRecordService.acknowledgeAlert(id, userId);
        return success ? Result.success(true) : Result.error("确认失败");
    }
    
    @PutMapping("/{id}/close")
    @Operation(summary = "关闭告警")
    public Result<Boolean> close(@PathVariable Long id) {
        boolean success = alertRecordService.closeAlert(id);
        return success ? Result.success(true) : Result.error("关闭失败");
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取告警统计")
    public Result<AlertStatisticsDTO> getStatistics() {
        return Result.success(alertRecordService.getAlertStatistics());
    }
}
