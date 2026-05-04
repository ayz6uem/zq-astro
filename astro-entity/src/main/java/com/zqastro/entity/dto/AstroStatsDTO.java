package com.zqastro.entity.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AstroStatsDTO {
    private PersonalStats personalStats;
    private MeteorStats meteorStats;
    private EquipmentStats equipmentStats;

    @Data
    public static class PersonalStats {
        private Integer annualObservationCount;
        private Double totalObservationHours;
        private Map<String, Integer> targetDistribution;
        private List<MonthlyObservation> monthlyObservations;
    }

    @Data
    public static class MeteorStats {
        private Map<String, Integer> showerReportCount;
        private List<ZHRDataPoint> zhrCurve;
    }

    @Data
    public static class EquipmentStats {
        private List<EquipmentUsage> equipmentUsage;
        private Map<String, Map<String, Integer>> qualityDistribution;
    }

    @Data
    public static class MonthlyObservation {
        private String month;
        private Integer count;
        private Double hours;
    }

    @Data
    public static class ZHRDataPoint {
        private String time;
        private Double zhr;
        private Integer count;
    }

    @Data
    public static class EquipmentUsage {
        private String equipmentName;
        private Integer usageCount;
        private Double totalExposureHours;
    }
}
