package com.iot.data.service.impl;

import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import com.iot.common.constant.IotConstant;
import com.iot.data.config.InfluxDBConfig;
import com.iot.data.dto.TelemetryAggregateBatchRequest;
import com.iot.data.dto.TelemetryAggregateBatchResponse;
import com.iot.data.model.TelemetryData;
import com.iot.data.service.InfluxDBService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class InfluxDBServiceImpl implements InfluxDBService {
    
    private final WriteApi writeApi;
    private final QueryApi queryApi;
    private final InfluxDBConfig influxDBConfig;
    
    @Override
    public void writePoint(TelemetryData data) {
        writePoints(Collections.singletonList(data));
    }
    
    @Override
    public void writePoints(List<TelemetryData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return;
        }
        
        List<com.influxdb.client.write.Point> points = new ArrayList<>();
        
        for (TelemetryData data : dataList) {
            String measurement = determineMeasurement(data.getPointId());
            
            com.influxdb.client.write.Point point = com.influxdb.client.write.Point
                    .measurement(measurement)
                    .addTag("device_id", data.getDeviceId())
                    .addTag("device_code", data.getDeviceCode())
                    .addTag("device_type", StringUtils.hasText(data.getDeviceType()) ? data.getDeviceType() : "unknown")
                    .addTag("point_id", data.getPointId())
                    .addTag("quality", StringUtils.hasText(data.getQuality()) ? data.getQuality() : IotConstant.Point.QUALITY_GOOD)
                    .time(Instant.ofEpochMilli(data.getTimestamp() != null ? data.getTimestamp() : System.currentTimeMillis()), WritePrecision.MS);
            
            addValueField(point, data.getValue());
            
            points.add(point);
        }
        
        try {
            writeApi.writePoints(points);
            log.debug("Successfully wrote {} points to InfluxDB", points.size());
        } catch (Exception e) {
            log.error("Failed to write points to InfluxDB", e);
            throw new RuntimeException("Failed to write points to InfluxDB", e);
        }
    }
    
    @Override
    public Map<String, Object> queryLatestValue(String measurement, String deviceId, String pointId) {
        String flux = String.format(
            "from(bucket: \"%s\") |> range(start: -24h) |> filter(fn: (r) => r._measurement == \"%s\") |> filter(fn: (r) => r.device_id == \"%s\") |> filter(fn: (r) => r.point_id == \"%s\") |> last()",
            influxDBConfig.getBucket(), measurement, deviceId, pointId
        );
        
        List<Map<String, Object>> results = executeQuery(flux);
        return results.isEmpty() ? null : results.get(0);
    }
    
    @Override
    public List<Map<String, Object>> queryHistoricalData(String measurement, String deviceId, long startTime, long endTime) {
        String flux = String.format(
            "from(bucket: \"%s\") |> range(start: %s, stop: %s) |> filter(fn: (r) => r._measurement == \"%s\") |> filter(fn: (r) => r.device_id == \"%s\") |> sort(columns: [\"_time\"], desc: false)",
            influxDBConfig.getBucket(), 
            formatTime(startTime), 
            formatTime(endTime), 
            measurement, deviceId
        );
        
        return executeQuery(flux);
    }
    
    @Override
    public List<Map<String, Object>> queryAggregatedData(String measurement, String deviceId, String aggregation, long interval, long startTime, long endTime) {
        String aggFunc = getAggregationFunction(aggregation);
        
        String flux = String.format(
            "from(bucket: \"%s\") |> range(start: %s, stop: %s) |> filter(fn: (r) => r._measurement == \"%s\") |> filter(fn: (r) => r.device_id == \"%s\") |> filter(fn: (r) => r._field == \"value\") |> aggregateWindow(every: %dms, fn: %s, createEmpty: false) |> sort(columns: [\"_time\"], desc: false)",
            influxDBConfig.getBucket(), 
            formatTime(startTime), 
            formatTime(endTime), 
            measurement, deviceId, interval, aggFunc
        );
        
        return executeQueryGroupedByPoint(flux);
    }
    
    private String formatTime(long timestampMs) {
        return Instant.ofEpochMilli(timestampMs).toString();
    }
    
    private List<Map<String, Object>> executeQueryGroupedByPoint(String flux) {
        List<FluxTable> tables = queryApi.query(flux);
        Map<String, Map<String, Object>> seriesMap = new LinkedHashMap<>();
        
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                String pointId = record.getValueByKey("point_id") != null 
                    ? record.getValueByKey("point_id").toString() 
                    : "unknown";
                
                Map<String, Object> series = seriesMap.computeIfAbsent(pointId, k -> {
                    Map<String, Object> s = new HashMap<>();
                    s.put("pointId", pointId);
                    s.put("name", pointId);
                    s.put("unit", record.getValueByKey("unit") != null 
                        ? record.getValueByKey("unit").toString() 
                        : "");
                    s.put("data", new ArrayList<Map<String, Object>>());
                    return s;
                });
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> dataList = (List<Map<String, Object>>) series.get("data");
                Map<String, Object> dataPoint = new HashMap<>();
                dataPoint.put("time", record.getTime() != null ? record.getTime().toString() : null);
                dataPoint.put("value", record.getValue());
                dataList.add(dataPoint);
            }
        }
        
        return new ArrayList<>(seriesMap.values());
    }
    
    private List<Map<String, Object>> executeQuery(String flux) {
        List<FluxTable> tables = queryApi.query(flux);
        List<Map<String, Object>> results = new ArrayList<>();
        
        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                Map<String, Object> map = new HashMap<>();
                map.put("time", record.getTime());
                map.put("_measurement", record.getMeasurement());
                record.getValues().forEach((k, v) -> {
                    if (!k.equals("_time") && !k.equals("_measurement")) {
                        map.put(k, v);
                    }
                });
                if (record.getValue() != null) {
                    map.put("_value", record.getValue());
                }
                results.add(map);
            }
        }
        
        return results;
    }
    
    private String determineMeasurement(String pointId) {
        return "telemetry";
    }
    
    private double parseValue(Object value) {
        if (value == null) {
            return 0.0;
        }
        
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        
        try {
            if (value instanceof String) {
                String strVal = (String) value;
                if (strVal.contains(".")) {
                    return Double.parseDouble(strVal);
                } else {
                    return Integer.parseInt(strVal);
                }
            }
        } catch (NumberFormatException e) {
            log.warn("Failed to parse value: {}", value);
        }
        
        return 0.0;
    }
    
    private void addValueField(com.influxdb.client.write.Point point, Object value) {
        if (value == null) {
            point.addField("value", 0.0);
            return;
        }
        
        // 统一将 value 字段存储为 float 类型，避免 InfluxDB 字段类型冲突
        // boolean 值转换为 1.0/0.0，字符串值存储到 value_string 字段
        if (value instanceof Number) {
            point.addField("value", ((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            // boolean 转换为 float: true -> 1.0, false -> 0.0
            point.addField("value", ((Boolean) value) ? 1.0 : 0.0);
            // 同时保留原始类型标记
            point.addField("value_type", "boolean");
        } else if (value instanceof String) {
            String strVal = (String) value;
            try {
                if (strVal.equalsIgnoreCase("true") || strVal.equalsIgnoreCase("false")) {
                    // boolean 字符串转换为 float
                    point.addField("value", Boolean.parseBoolean(strVal) ? 1.0 : 0.0);
                    point.addField("value_type", "boolean");
                } else if (strVal.contains(".")) {
                    point.addField("value", Double.parseDouble(strVal));
                } else {
                    try {
                        point.addField("value", Double.parseDouble(strVal));
                    } catch (NumberFormatException e) {
                        // 无法解析为数字的字符串，存储到 value_string 字段
                        point.addField("value_string", strVal);
                        point.addField("value_type", "string");
                    }
                }
            } catch (NumberFormatException e) {
                point.addField("value_string", strVal);
                point.addField("value_type", "string");
            }
        } else {
            // 其他类型转为字符串存储
            point.addField("value_string", value.toString());
            point.addField("value_type", "string");
        }
    }
    
    private String getAggregationFunction(String aggregation) {
        switch (aggregation.toLowerCase()) {
            case "mean":
            case "avg":
                return "mean";
            case "sum":
                return "sum";
            case "count":
                return "count";
            case "max":
                return "max";
            case "min":
                return "min";
            default:
                return "mean";
        }
    }
    
    @Override
    public List<TelemetryAggregateBatchResponse> queryAggregatedDataBatch(TelemetryAggregateBatchRequest request) {
        List<TelemetryAggregateBatchResponse> responses = new ArrayList<>();
        
        if (request.getPoints() == null || request.getPoints().isEmpty()) {
            return responses;
        }
        
        Map<String, List<TelemetryAggregateBatchResponse.DataPoint>> pointDataMap = new LinkedHashMap<>();
        
        for (TelemetryAggregateBatchRequest.PointAggregation pointAgg : request.getPoints()) {
            String pointId = pointAgg.getPointId();
            String aggregation = pointAgg.getAggregation() != null ? pointAgg.getAggregation() : "mean";
            String aggFunc = getAggregationFunction(aggregation);
            
            String flux = String.format(
                "from(bucket: \"%s\") |> range(start: %s, stop: %s) |> filter(fn: (r) => r._measurement == \"%s\") |> filter(fn: (r) => r.device_id == \"%s\") |> filter(fn: (r) => r.point_id == \"%s\") |> filter(fn: (r) => r._field == \"value\") |> aggregateWindow(every: %dms, fn: %s, createEmpty: false) |> sort(columns: [\"_time\"], desc: false)",
                influxDBConfig.getBucket(),
                formatTime(request.getStartTime()),
                formatTime(request.getEndTime()),
                request.getMeasurement(),
                request.getDeviceId(),
                pointId,
                request.getInterval() != null ? request.getInterval() : 300000,
                aggFunc
            );
            
            List<FluxTable> tables = queryApi.query(flux);
            
            for (FluxTable table : tables) {
                for (FluxRecord record : table.getRecords()) {
                    String currentPointId = record.getValueByKey("point_id") != null
                        ? record.getValueByKey("point_id").toString()
                        : pointId;
                    
                    pointDataMap.computeIfAbsent(currentPointId, k -> new ArrayList<>());
                    
                    TelemetryAggregateBatchResponse.DataPoint dataPoint = new TelemetryAggregateBatchResponse.DataPoint();
                    dataPoint.setTime(record.getTime() != null ? record.getTime().toString() : null);
                    dataPoint.setValue(record.getValue());
                    pointDataMap.get(currentPointId).add(dataPoint);
                }
            }
        }
        
        for (Map.Entry<String, List<TelemetryAggregateBatchResponse.DataPoint>> entry : pointDataMap.entrySet()) {
            TelemetryAggregateBatchResponse response = new TelemetryAggregateBatchResponse();
            response.setPointId(entry.getKey());
            response.setName(entry.getKey());
            response.setData(entry.getValue());
            responses.add(response);
        }
        
        return responses;
    }
}
