package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("point_record")
public class PointRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer points;
    /** 1-签到 2-邀请 3-任务 4-游戏 5-兑换消耗 6-退还 7-系统调整 8-完善资料 9-晒单 10-助力 */
    private Integer type;
    private String description;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
}
