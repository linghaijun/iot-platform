package com.iot.data.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class TelemetryAggregateBatchResponse {
    private String pointId;
    private String name;
    private String unit;
    private List<DataPoint> data;
    
    @Data
    public static class DataPoint {
        private String time;
        private Object value;
    }
}
