package com.iot.data.dto;

import lombok.Data;

import java.util.List;

@Data
public class TelemetryAggregateBatchRequest {
    private String measurement;
    private String deviceId;
    private List<PointAggregation> points;
    private Long startTime;
    private Long endTime;
    private Long interval;
    
    @Data
    public static class PointAggregation {
        private String pointId;
        private String aggregation;
    }
}
