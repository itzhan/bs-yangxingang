package com.secondhand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AnnouncementDTO {
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 100, message = "标题最长100个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;

    private Integer type;
    private Integer isTop;
    private Integer status;
}
