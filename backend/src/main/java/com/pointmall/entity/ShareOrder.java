package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("share_order")
public class ShareOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long productId;
    private Long orderId;
    private String content;
    private String images;
    /** 0-待审核 1-已通过 2-已拒绝 */
    private Integer status;
    private LocalDateTime createdAt;
}
