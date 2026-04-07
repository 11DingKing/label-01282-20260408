package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("logistics_node")
public class LogisticsNode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String content;
    private LocalDateTime nodeTime;
}
