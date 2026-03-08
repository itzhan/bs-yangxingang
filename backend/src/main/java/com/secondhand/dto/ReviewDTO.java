package com.secondhand.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewDTO {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分为1-5")
    @Max(value = 5, message = "评分为1-5")
    private Integer rating;

    private String content;
}
