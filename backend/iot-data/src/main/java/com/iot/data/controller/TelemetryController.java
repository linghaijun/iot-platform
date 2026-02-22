package com.iot.data.controller;

import com.iot.common.result.Result;
import com.iot.data.dto.TelemetryAggregateBatchRequest;
import com.iot.data.dto.TelemetryAggregateBatchResponse;
import com.iot.data.model.TelemetryData;
import com.iot.data.service.InfluxDBService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/telemetry")
@RequiredArgsConstructor
@Tag(name = "时序数据", description = "遥测数据写入和查询接口")
public class TelemetryController {
    
    private final InfluxDBService influxDBService;
    
    @PostMapping
    @Operation(summary = "写入单条遥测数据")
    public Result<Boolean> write(@RequestBody TelemetryData data) {
        influxDBService.writePoint(data);
        return Result.success(true);
    }
    
    @PostMapping("/batch")
    @Operation(summary = "批量写入遥测数据")
    public Result<Boolean> writeBatch(@RequestBody List<TelemetryData> dataList) {
        influxDBService.writePoints(dataList);
        return Result.success(true);
    }
    
    @GetMapping("/latest")
    @Operation(summary = "查询最新值")
    public Result<Map<String, Object>> queryLatest(
            @RequestParam(value = "measurement") String measurement,
            @RequestParam(value = "deviceId") String deviceId,
            @RequestParam(value = "pointId") String pointId) {
        Map<String, Object> result = influxDBService.queryLatestValue(measurement, deviceId, pointId);
        return Result.success(result);
    }
    
    @GetMapping("/history")
    @Operation(summary = "查询历史数据")
    public Result<List<Map<String, Object>>> queryHistory(
            @RequestParam(value = "measurement") String measurement,
            @RequestParam(value = "deviceId") String deviceId,
            @RequestParam(value = "startTime") long startTime,
            @RequestParam(value = "endTime") long endTime) {
        List<Map<String, Object>> results = influxDBService.queryHistoricalData(measurement, deviceId, startTime, endTime);
        return Result.success(results);
    }
    
    @GetMapping("/aggregate")
    @Operation(summary = "查询聚合数据")
    public Result<List<Map<String, Object>>> queryAggregate(
            @RequestParam(value = "measurement") String measurement,
            @RequestParam(value = "deviceId") String deviceId,
            @RequestParam(value = "aggregation", defaultValue = "mean") String aggregation,
            @RequestParam(value = "interval", defaultValue = "3600000") long interval,
            @RequestParam(value = "startTime") long startTime,
            @RequestParam(value = "endTime") long endTime) {
        List<Map<String, Object>> results = influxDBService.queryAggregatedData(measurement, deviceId, aggregation, interval, startTime, endTime);
        return Result.success(results);
    }
    
    @PostMapping("/aggregate-batch")
    @Operation(summary = "批量查询聚合数据（支持每个测点不同聚合方式）")
    public Result<List<TelemetryAggregateBatchResponse>> queryAggregateBatch(
            @RequestBody TelemetryAggregateBatchRequest request) {
        List<TelemetryAggregateBatchResponse> results = influxDBService.queryAggregatedDataBatch(request);
        return Result.success(results);
    }
}
