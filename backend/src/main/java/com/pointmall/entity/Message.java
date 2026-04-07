package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    /** 1-积分 2-订单 3-系统 4-中奖 5-升级 */
    private Integer type;
    private Integer isRead;
    private LocalDateTime createdAt;
}
