package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("user_level")
public class UserLevel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer level;
    private String name;
    private Integer minPoints;
    private Integer discount;
    private Integer signMultiplier;
    private Integer wheelExtraTimes;
    private Integer newProductPriority;
    private Integer afterSaleAutoApprove;
    private Integer pointExpireWarnDays;
    private Integer monthlySubsidy;
    private Integer dedicatedService;
    private Integer freeShipping;
    private String description;
}
