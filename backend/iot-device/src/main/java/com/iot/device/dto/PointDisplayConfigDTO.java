package com.iot.device.dto;

import lombok.Data;

@Data
public class PointDisplayConfigDTO {
    private Long pointId;
    private Boolean showInHouse;
    private Integer displayOrder;
    private Integer precision;
}
