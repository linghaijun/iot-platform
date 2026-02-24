package com.iot.device.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("device_point")
public class DevicePoint implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    @TableField("device_id")
    private Long deviceId;
    
    @TableField("point_identifier")
    private String pointIdentifier;
    
    private String pointName;
    
    @TableField("data_type")
    private String dataType;

    @TableField("`precision`")
    private Integer precision;

    private String unit;
    
    @TableField("access_mode")
    private String accessMode;
    
    @TableField("aggregation_type")
    private String aggregationType;
    
    @TableField("custom_value")
    private String customValue;
    
    private String description;
    
    @TableField("show_in_house")
    private Boolean showInHouse;
    
    @TableField("display_order")
    private Integer displayOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
