package com.iot.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceOnlineStatusDTO {
    
    private Long deviceId;
    
    private String status;
    
    private Long onlineTime;
    
    private Long offlineTime;
    
    private Long lastHeartbeat;
    
    private Long onlineDuration;
    
    private Long currentSessionDuration;
    
    public long calculateTotalOnlineDuration() {
        long total = onlineDuration != null ? onlineDuration : 0;
        if ("online".equals(status) && onlineTime != null) {
            total += System.currentTimeMillis() - onlineTime;
        }
        return total / 1000;
    }
}
