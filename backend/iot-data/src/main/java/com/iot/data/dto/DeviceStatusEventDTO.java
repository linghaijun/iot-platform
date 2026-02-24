package com.iot.data.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStatusEventDTO {
    
    private Long timestamp;
    
    private String status;
    
    private String reason;
}
