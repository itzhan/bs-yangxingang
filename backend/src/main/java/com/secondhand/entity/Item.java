package com.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Long categoryId;
    private Long sellerId;
    private Integer quality;        // 成色 1-10
    private Integer status;         // 0=待审核, 1=在售, 2=已售出, 3=已下架, 4=审核不通过
    private String rejectReason;
    private Integer viewCount;
    private Integer tradeCount;     // 转手次数
    private String campusArea;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
