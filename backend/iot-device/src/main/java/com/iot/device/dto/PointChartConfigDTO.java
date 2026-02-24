package com.iot.device.dto;

import lombok.Data;

@Data
public class PointChartConfigDTO {
    private Long id;
    private Long deviceId;
    private String pointIdentifier;
    private String pointName;
    private String dataType;
    private Integer precision;
    private String unit;
    private String aggregationType;
}
