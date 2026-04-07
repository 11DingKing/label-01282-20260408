package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalTime;

@Data
@TableName("seckill_config")
public class SeckillConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Integer seckillPoints;
    private Integer seckillStock;
    private Integer soldCount;
    private String timeSlot;
    private Integer status;
}
