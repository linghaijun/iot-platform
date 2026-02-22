package com.iot.simulator.dto;

import com.iot.simulator.entity.SimulatedPoint;
import lombok.Data;
import java.util.List;

@Data
public class SimulatorConfigRequest {
    
    private String name;
    
    private Integer deviceCount;
    
    private Integer dataFrequencyMs;
    
    private Long deviceTypeId;
    
    private List<PointConfig> pointConfigs;
    
    private List<Long> deviceIds;
    
    private Long configId;
    
    @Data
    public static class PointConfig {
        private String pointId;
        private String pointName;
        private String dataType;
        private String unit;
        private String pattern;
        private Object minValue;
        private Object maxValue;
        private Object constantValue;
        private Double waveFrequency;
        private Double waveAmplitude;
        private Double waveOffset;
        private Double linearStep;
    }
}
