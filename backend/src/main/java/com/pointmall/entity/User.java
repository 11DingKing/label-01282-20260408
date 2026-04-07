package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer points;
    private Integer totalPoints;
    private Integer level;
    /** 0-普通用户 1-管理员 */
    private Integer role;
    private Integer signDays;
    private LocalDateTime lastSignDate;
    private String inviteCode;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
