package com.zqastro.entity.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CalendarEventDTO {
    private LocalDate date;
    private List<SessionCalendarEvent> sessions;
    private List<CelestialEventItem> celestialEvents;

    @Data
    public static class SessionCalendarEvent {
        private Long sessionId;
        private String observatoryName;
        private Double durationHours;
        private Integer targetCount;
        private String color;
    }

    @Data
    public static class CelestialEventItem {
        private Long eventId;
        private String name;
        private String type;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String status;
    }
}
