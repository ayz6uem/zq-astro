package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqastro.common.enums.MeteorShower;
import com.zqastro.common.enums.ObjectType;
import com.zqastro.dao.mapper.*;
import com.zqastro.entity.*;
import com.zqastro.entity.dto.AstroStatsDTO;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final ObservatoryMapper observatoryMapper;
    private final ObservationSessionMapper sessionMapper;
    private final ObservationTargetMapper targetMapper;
    private final MeteorReportMapper meteorReportMapper;
    private final EquipmentMapper equipmentMapper;
    private final ObservatoryService observatoryService;

    public AstroStatsDTO getPersonalStats() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new RuntimeException("用户未登录");
        }

        int currentYear = LocalDate.now().getYear();

        AstroStatsDTO stats = new AstroStatsDTO();
        stats.setPersonalStats(calculatePersonalStats(currentUserId, currentYear));
        stats.setMeteorStats(calculateMeteorStats(currentUserId));
        stats.setEquipmentStats(calculateEquipmentStats(currentUserId));

        return stats;
    }

    private AstroStatsDTO.PersonalStats calculatePersonalStats(Long userId, int year) {
        List<Observatory> observatories = observatoryMapper.selectList(
                new LambdaQueryWrapper<Observatory>()
                        .eq(Observatory::getObserverId, userId)
                        .eq(Observatory::getDeleted, 0)
        );

        List<Long> observatoryIds = observatories.stream()
                .map(Observatory::getId)
                .toList();

        if (observatoryIds.isEmpty()) {
            AstroStatsDTO.PersonalStats stats = new AstroStatsDTO.PersonalStats();
            stats.setAnnualObservationCount(0);
            stats.setTotalObservationHours(0.0);
            stats.setTargetDistribution(new HashMap<>());
            stats.setMonthlyObservations(new ArrayList<>());
            return stats;
        }

        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);

        List<ObservationSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<ObservationSession>()
                        .in(ObservationSession::getObservatoryId, observatoryIds)
                        .between(ObservationSession::getDate, yearStart, yearEnd)
                        .eq(ObservationSession::getDeleted, 0)
        );

        int annualCount = sessions.size();
        double totalHours = sessions.stream()
                .filter(s -> s.getStartTime() != null && s.getEndTime() != null)
                .mapToDouble(s -> {
                    long minutes = java.time.temporal.ChronoUnit.MINUTES.between(s.getStartTime(), s.getEndTime());
                    return minutes / 60.0;
                })
                .sum();

        List<ObservationTarget> allTargets = new ArrayList<>();
        for (ObservationSession session : sessions) {
            List<ObservationTarget> targets = targetMapper.selectList(
                    new LambdaQueryWrapper<ObservationTarget>()
                            .eq(ObservationTarget::getSessionId, session.getId())
                            .eq(ObservationTarget::getDeleted, 0)
            );
            allTargets.addAll(targets);
        }

        Map<String, Integer> targetDistribution = new HashMap<>();
        for (ObservationTarget target : allTargets) {
            ObjectType type = target.getObjectType();
            String key = type != null ? type.name() : "UNKNOWN";
            targetDistribution.put(key, targetDistribution.getOrDefault(key, 0) + 1);
        }

        List<AstroStatsDTO.MonthlyObservation> monthlyObservations = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            YearMonth ym = YearMonth.of(year, month);
            LocalDate monthStart = ym.atDay(1);
            LocalDate monthEnd = ym.atEndOfMonth();

            long monthCount = sessions.stream()
                    .filter(s -> !s.getDate().isBefore(monthStart) && !s.getDate().isAfter(monthEnd))
                    .count();

            double monthHours = sessions.stream()
                    .filter(s -> !s.getDate().isBefore(monthStart) && !s.getDate().isAfter(monthEnd))
                    .filter(s -> s.getStartTime() != null && s.getEndTime() != null)
                    .mapToDouble(s -> {
                        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(s.getStartTime(), s.getEndTime());
                        return minutes / 60.0;
                    })
                    .sum();

            AstroStatsDTO.MonthlyObservation mo = new AstroStatsDTO.MonthlyObservation();
            mo.setMonth(Month.of(month).name());
            mo.setCount((int) monthCount);
            mo.setHours(monthHours);
            monthlyObservations.add(mo);
        }

        AstroStatsDTO.PersonalStats stats = new AstroStatsDTO.PersonalStats();
        stats.setAnnualObservationCount(annualCount);
        stats.setTotalObservationHours(totalHours);
        stats.setTargetDistribution(targetDistribution);
        stats.setMonthlyObservations(monthlyObservations);

        return stats;
    }

    private AstroStatsDTO.MeteorStats calculateMeteorStats(Long userId) {
        List<MeteorReport> reports = meteorReportMapper.selectList(
                new LambdaQueryWrapper<MeteorReport>()
                        .eq(MeteorReport::getReporterId, userId)
                        .eq(MeteorReport::getDeleted, 0)
                        .orderByAsc(MeteorReport::getStartTime)
        );

        Map<String, Integer> showerReportCount = new HashMap<>();
        List<AstroStatsDTO.ZHRDataPoint> zhrCurve = new ArrayList<>();

        for (MeteorReport report : reports) {
            MeteorShower shower = report.getMeteorShower();
            String key = shower != null ? shower.name() : "UNKNOWN";
            showerReportCount.put(key, showerReportCount.getOrDefault(key, 0) + 1);
        }

        AstroStatsDTO.MeteorStats stats = new AstroStatsDTO.MeteorStats();
        stats.setShowerReportCount(showerReportCount);
        stats.setZhrCurve(zhrCurve);

        return stats;
    }

    private AstroStatsDTO.EquipmentStats calculateEquipmentStats(Long userId) {
        List<Observatory> observatories = observatoryMapper.selectList(
                new LambdaQueryWrapper<Observatory>()
                        .eq(Observatory::getObserverId, userId)
                        .eq(Observatory::getDeleted, 0)
        );

        List<Long> observatoryIds = observatories.stream()
                .map(Observatory::getId)
                .toList();

        if (observatoryIds.isEmpty()) {
            AstroStatsDTO.EquipmentStats stats = new AstroStatsDTO.EquipmentStats();
            stats.setEquipmentUsage(new ArrayList<>());
            stats.setQualityDistribution(new HashMap<>());
            return stats;
        }

        List<Equipment> equipmentList = equipmentMapper.selectList(
                new LambdaQueryWrapper<Equipment>()
                        .in(Equipment::getObservatoryId, observatoryIds)
                        .eq(Equipment::getDeleted, 0)
        );

        List<AstroStatsDTO.EquipmentUsage> equipmentUsageList = new ArrayList<>();
        for (Equipment equipment : equipmentList) {
            AstroStatsDTO.EquipmentUsage usage = new AstroStatsDTO.EquipmentUsage();
            usage.setEquipmentName(equipment.getBrand() + " " + equipment.getModel());
            usage.setUsageCount(0);
            usage.setTotalExposureHours(0.0);
            equipmentUsageList.add(usage);
        }

        AstroStatsDTO.EquipmentStats stats = new AstroStatsDTO.EquipmentStats();
        stats.setEquipmentUsage(equipmentUsageList);
        stats.setQualityDistribution(new HashMap<>());

        return stats;
    }
}
