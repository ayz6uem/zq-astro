package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.ReportStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("observation_report")
public class ObservationReport extends BaseEntity {
    private Long sessionId;
    private String title;
    private String content;
    private String equipmentUsed;
    private String conditions;
    private String highlights;
    private LocalDateTime submittedAt;
    private ReportStatus status;
}
