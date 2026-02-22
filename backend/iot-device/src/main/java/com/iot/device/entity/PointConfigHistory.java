package com.iot.device.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("point_config_history")
public class PointConfigHistory implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long deviceId;
    
    private Long deviceTypeId;
    
    @TableField("point_identifier")
    private String pointIdentifier;
    
    @TableField("change_type")
    private String changeType;
    
    @TableField("old_value")
    private String oldValue;
    
    @TableField("new_value")
    private String newValue;
    
    @TableField("operator_id")
    private Long operatorId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
