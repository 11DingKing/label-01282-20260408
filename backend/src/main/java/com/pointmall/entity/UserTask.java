package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("user_task")
public class UserTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long taskId;
    private Integer progress;
    /** 0-进行中 1-待领取 2-已领取 */
    private Integer status;
    private LocalDate taskDate;
}
