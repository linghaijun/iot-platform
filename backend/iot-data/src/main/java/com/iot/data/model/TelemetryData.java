package com.iot.data.model;

import lombok.Data;
import java.io.Serializable;
import java.time.Instant;

@Data
public class TelemetryData implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String deviceId;
    
    private String deviceCode;
    
    private String deviceType;
    
    private String pointId;
    
    private Object value;
    
    private String quality;
    
    private Long timestamp;
    
    public static TelemetryData fromMap(String deviceId, String pointId, Object value) {
        TelemetryData data = new TelemetryData();
        data.setDeviceId(deviceId);
        data.setPointId(pointId);
        data.setValue(value);
        data.setQuality("good");
        data.setTimestamp(Instant.now().toEpochMilli());
        return data;
    }
}
