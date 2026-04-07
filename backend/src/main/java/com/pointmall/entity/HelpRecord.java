package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("help")
public class HelpRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String helpCode;
    private Integer helpCount;
    /** 0-进行中 1-已完成 */
    private Integer status;
    private Integer rewardPoints;
    private LocalDateTime createdAt;
}
