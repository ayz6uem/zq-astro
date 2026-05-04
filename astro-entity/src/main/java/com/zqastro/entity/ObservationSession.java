package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.WeatherCondition;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("observation_session")
public class ObservationSession extends BaseEntity {
    private Long observatoryId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private WeatherCondition weatherCondition;
    private Integer seeing;
    private Integer transparency;
    private Double temperature;
    private Double humidity;
    private Double windSpeed;
    private Double moonPhase;
    private Double moonAltitude;
    private String targets;
    private String notes;
    private String images;
}
