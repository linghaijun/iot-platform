package com.iot.simulator.entity;

import com.iot.simulator.dto.SimulatorConfigRequest;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SimulatorConfig implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String id;
    
    private String name;
    
    private Integer deviceCount;
    
    private Integer dataFrequencyMs;
    
    private SimulatorStatus status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private Long deviceTypeId;
    
    private List<SimulatorConfigRequest.PointConfig> pointConfigs;
    
    private List<Long> deviceIds;
    
    public enum SimulatorStatus {
        IDLE, RUNNING, PAUSED, STOPPED
    }
}
