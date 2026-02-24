package com.iot.device.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("device_type_point")
public class DeviceTypePoint implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("device_type_id")
    private Long deviceTypeId;

    private String pointName;

    @TableField("point_identifier")
    private String pointIdentifier;

    @TableField("data_type")
    private String dataType;

    @TableField("`precision`")
    private Integer precision;

    private String unit;

    @TableField("access_mode")
    private String accessMode;

    @TableField("default_value")
    private String defaultValue;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
