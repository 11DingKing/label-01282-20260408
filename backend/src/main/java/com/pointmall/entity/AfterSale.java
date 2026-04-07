package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("after_sale")
public class AfterSale {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long userId;
    /** 1-退货 2-换货 */
    private Integer type;
    private String reason;
    /** 0-待审核 1-已通过 2-已拒绝 */
    private Integer status;
    private Integer refundPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
