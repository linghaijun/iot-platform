package com.iot.alert.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("alert_record")
public class AlertRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long ruleId;
    
    private Long deviceId;
    
    private String pointIdentifier;
    
    private BigDecimal triggerValue;
    
    private BigDecimal thresholdValue;
    
    private String severity;
    
    private String status;
    
    private LocalDateTime triggerTime;
    
    private LocalDateTime acknowledgeTime;
    
    private Long acknowledgeBy;
    
    private LocalDateTime recoverTime;
    
    private LocalDateTime closeTime;
    
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
