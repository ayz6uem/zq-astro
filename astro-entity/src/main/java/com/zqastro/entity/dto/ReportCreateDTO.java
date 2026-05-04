package com.zqastro.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ReportCreateDTO {
    @NotNull(message = "会话ID不能为空")
    private Long sessionId;

    @NotBlank(message = "报告标题不能为空")
    private String title;

    @NotBlank(message = "报告内容不能为空")
    private String content;

    private List<Long> equipmentIds;
    private String conditions;
    private String highlights;
}
