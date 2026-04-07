package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("help_assist")
public class HelpAssist {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long helpId;
    private Long assistUserId;
    private Integer assistPoints;
    private LocalDateTime createdAt;
}
