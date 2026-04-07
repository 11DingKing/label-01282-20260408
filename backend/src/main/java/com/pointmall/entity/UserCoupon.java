package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("coupon")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    /** 1-积分抵扣券 2-免积分券 3-积分翻倍卡 */
    private Integer type;
    private Integer value;
    private Long productId;
    /** 0-未使用 1-已使用 2-已过期 */
    private Integer status;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
}
