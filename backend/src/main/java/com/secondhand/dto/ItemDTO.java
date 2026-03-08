package com.secondhand.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ItemDTO {
    @NotBlank(message = "物品标题不能为空")
    @Size(max = 100, message = "标题最长100个字符")
    private String title;

    private String description;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private BigDecimal price;

    private BigDecimal originalPrice;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @Min(value = 1, message = "成色为1-10")
    @Max(value = 10, message = "成色为1-10")
    private Integer quality;

    private String campusArea;

    private List<String> imageUrls;
}
