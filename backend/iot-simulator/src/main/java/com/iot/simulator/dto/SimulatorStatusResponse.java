package com.iot.simulator.dto;

import com.iot.simulator.entity.SimulatorConfig;
import com.iot.simulator.entity.SimulatedDevice;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SimulatorStatusResponse {
    
    private String id;
    
    private String name;
    
    private SimulatorConfig.SimulatorStatus status;
    
    private Integer deviceCount;
    
    private Integer dataFrequencyMs;
    
    private Integer activeDeviceCount;
    
    private Long totalDataPointsGenerated;
    
    private LocalDateTime startTime;
    
    private LocalDateTime lastDataTime;
    
    private List<SimulatedDevice> devices;
    
    private Long configId;
    
    private Long deviceTypeId;
    
    private List<SimulatorConfigRequest.PointConfig> pointConfigs;
    
    private List<Long> deviceIds;
}
