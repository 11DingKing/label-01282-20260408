package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("game_record")
public class GameRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1-大转盘 2-刮刮乐 */
    private Integer gameType;
    private String prizeName;
    private Integer prizePoints;
    private LocalDateTime createdAt;
}
