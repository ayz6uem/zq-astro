package com.zqastro.entity.dto;

import com.zqastro.common.enums.MeteorColor;
import com.zqastro.common.enums.MeteorShower;
import com.zqastro.common.enums.PersistentTrain;
import com.zqastro.common.enums.WeatherCondition;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MeteorReportCreateDTO {
    private Long sessionId;

    @NotNull(message = "流星雨不能为空")
    private MeteorShower meteorShower;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private Location location;
    private Direction direction;
    private Double estimatedMagnitude;
    private MeteorColor color;
    private PersistentTrain persistentTrain;
    private Double durationSeconds;
    private WeatherCondition weatherCondition;

    @NotNull(message = "流星计数不能为空")
    private Integer count;

    private String notes;
    private List<ImageItem> images;

    @Data
    public static class Location {
        private Double longitude;
        private Double latitude;
        private Double altitude;
        private String address;
    }

    @Data
    public static class Direction {
        private String startDirection;
        private String endDirection;
        private Double azimuthStart;
        private Double elevationStart;
        private Double azimuthEnd;
        private Double elevationEnd;
    }

    @Data
    public static class ImageItem {
        private String url;
        private String name;
    }
}
