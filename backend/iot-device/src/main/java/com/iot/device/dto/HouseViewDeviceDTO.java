package com.iot.device.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class HouseViewDeviceDTO {
    private Long id;
    private String deviceName;
    private String deviceCode;
    private String status;
    private Long deviceTypeId;
    private String typeCode;
    private Double positionX;
    private Double positionY;
    private Double positionZ;
    private Boolean showInHouse;
    private List<PointWithDataDTO> points;
    
    @Data
    public static class PointWithDataDTO {
        private Long id;
        private String pointIdentifier;
        private String pointName;
        private String dataType;
        private Integer precision;
        private String unit;
        private Boolean showInHouse;
        private Integer displayOrder;
        private Object latestValue;
        private String updateTime;
    }
}
