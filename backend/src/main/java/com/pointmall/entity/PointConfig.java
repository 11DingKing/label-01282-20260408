package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("point_config")
public class PointConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String configKey;
    private Integer configValue;
    private String description;
}
