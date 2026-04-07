package com.pointmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Long categoryId;
    private Integer pointsPrice;
    private Integer stock;
    private Integer exchangeLimit;
    private String mainImage;
    private String detailImages;
    private String description;
    private Integer sales;
    /** 0-下架 1-上架 */
    private Integer status;
    /** 0-普通 1-新品 */
    private Integer isNew;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
