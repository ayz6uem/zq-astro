package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.MeteorColor;
import com.zqastro.common.enums.MeteorShower;
import com.zqastro.common.enums.PersistentTrain;
import com.zqastro.common.enums.ReportStatus;
import com.zqastro.common.enums.WeatherCondition;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meteor_report")
public class MeteorReport extends BaseEntity {
    private Long sessionId;
    private Long reporterId;
    private MeteorShower meteorShower;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private String direction;
    private Double estimatedMagnitude;
    private MeteorColor color;
    private PersistentTrain persistentTrain;
    private Double durationSeconds;
    private WeatherCondition weatherCondition;
    private Integer count;
    private String notes;
    private String images;
    private ReportStatus status;
}
