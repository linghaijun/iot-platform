package com.iot.data.service;

import com.iot.data.dto.TelemetryAggregateBatchRequest;
import com.iot.data.dto.TelemetryAggregateBatchResponse;
import com.iot.data.model.TelemetryData;

import java.util.List;
import java.util.Map;

public interface InfluxDBService {
    
    void writePoint(TelemetryData data);
    
    void writePoints(List<TelemetryData> dataList);
    
    Map<String, Object> queryLatestValue(String measurement, String deviceId, String pointId);
    
    List<Map<String, Object>> queryHistoricalData(String measurement, String deviceId, long startTime, long endTime);
    
    List<Map<String, Object>> queryAggregatedData(String measurement, String deviceId, String aggregation, long interval, long startTime, long endTime);
    
    List<TelemetryAggregateBatchResponse> queryAggregatedDataBatch(TelemetryAggregateBatchRequest request);
}
