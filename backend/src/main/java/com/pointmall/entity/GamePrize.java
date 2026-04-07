package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("game_prize")
public class GamePrize {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 1-大转盘 2-刮刮乐 */
    private Integer gameType;
    private String name;
    private Integer points;
    /** 中奖概率百分比 */
    private Integer probability;
    private String icon;
    private Integer sortOrder;
    private Integer status;
}
