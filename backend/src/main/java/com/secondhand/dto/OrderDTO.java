package com.secondhand.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderDTO {
    @NotNull(message = "物品ID不能为空")
    private Long itemId;
    private String remark;
    private String address;
}
