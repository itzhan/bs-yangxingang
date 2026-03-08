package com.secondhand.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("trade_history")
public class TradeHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long itemId;
    private Long orderId;
    private Long fromUserId;
    private Long toUserId;
    private BigDecimal price;
    private LocalDateTime tradeTime;
    private Integer tradeRound;
}
