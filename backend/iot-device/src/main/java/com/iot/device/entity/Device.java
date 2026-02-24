package com.iot.device.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("device")
public class Device implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String deviceName;
    
    @TableField("device_code")
    private String deviceCode;
    
    private String serialNumber;
    
    @TableField("device_type_id")
    private Long deviceTypeId;
    
    @TableField("api_key")
    private String apiKey;
    
    @TableField("mqtt_username")
    private String mqttUsername;
    
    @TableField("mqtt_password")
    private String mqttPassword;
    
    private String status;
    
    @TableField("group_id")
    private Long groupId;
    
    @TableField("location_id")
    private Long locationId;
    
    @TableField("last_seen_time")
    private LocalDateTime lastSeenTime;
    
    private String description;
    
    @TableField("position_x")
    private Double positionX;
    
    @TableField("position_y")
    private Double positionY;
    
    @TableField("position_z")
    private Double positionZ;
    
    @TableField("show_in_house")
    private Boolean showInHouse;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
