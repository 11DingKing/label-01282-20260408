package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("task")
public class Task {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    /** 1-每日 2-每周 */
    private Integer type;
    private Integer rewardPoints;
    private Integer targetCount;
    /** 任务动作: sign/browse/share/game/invite/exchange/daily_complete */
    private String action;
    private Integer status;
}
