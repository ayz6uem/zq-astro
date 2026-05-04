package com.zqastro.entity.dto;

import com.zqastro.common.enums.WeatherCondition;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class SessionCreateDTO {
    @NotNull(message = "观测站ID不能为空")
    private Long observatoryId;

    @NotNull(message = "观测日期不能为空")
    private LocalDate date;

    @NotNull(message = "开始时间不能为空")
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
    private List<String> targetNames;
    private String notes;
    private List<ImageItem> images;

    @Data
    public static class ImageItem {
        private String url;
        private String name;
        private String description;
    }
}
