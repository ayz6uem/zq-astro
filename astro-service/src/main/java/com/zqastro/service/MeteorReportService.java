package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zqastro.common.enums.MeteorShower;
import com.zqastro.common.enums.ReportStatus;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.MeteorReportMapper;
import com.zqastro.entity.MeteorReport;
import com.zqastro.entity.dto.AstroStatsDTO;
import com.zqastro.entity.dto.MeteorReportCreateDTO;
import com.zqastro.service.security.SecurityUtils;
import com.zqastro.service.util.MeteorZhrCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MeteorReportService {

    private final MeteorReportMapper meteorReportMapper;
    private final ObservationSessionService sessionService;
    private final MeteorZhrCalculator zhrCalculator;
    private final ObjectMapper objectMapper;

    @Transactional
    public MeteorReport create(MeteorReportCreateDTO dto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        if (dto.getSessionId() != null) {
            sessionService.getById(dto.getSessionId());
        }

        MeteorReport report = new MeteorReport();
        report.setSessionId(dto.getSessionId());
        report.setReporterId(currentUserId);
        report.setMeteorShower(dto.getMeteorShower());
        report.setStartTime(dto.getStartTime());
        report.setEndTime(dto.getEndTime());
        report.setEstimatedMagnitude(dto.getEstimatedMagnitude());
        report.setColor(dto.getColor());
        report.setPersistentTrain(dto.getPersistentTrain());
        report.setDurationSeconds(dto.getDurationSeconds());
        report.setWeatherCondition(dto.getWeatherCondition());
        report.setCount(dto.getCount());
        report.setNotes(dto.getNotes());
        report.setStatus(ReportStatus.PENDING_REVIEW);

        try {
            if (dto.getLocation() != null) {
                report.setLocation(objectMapper.writeValueAsString(dto.getLocation()));
            }
            if (dto.getDirection() != null) {
                report.setDirection(objectMapper.writeValueAsString(dto.getDirection()));
            }
            if (dto.getImages() != null) {
                report.setImages(objectMapper.writeValueAsString(dto.getImages()));
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }

        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        report.setCreatedBy(currentUserId);
        report.setUpdatedBy(currentUserId);
        report.setDeleted(0);

        meteorReportMapper.insert(report);
        return report;
    }

    @Transactional
    public List<MeteorReport> batchCreate(List<MeteorReportCreateDTO> dtos) {
        List<MeteorReport> reports = new ArrayList<>();
        for (MeteorReportCreateDTO dto : dtos) {
            reports.add(create(dto));
        }
        return reports;
    }

    public Page<MeteorReport> listMyReports(int page, int size) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        return meteorReportMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<MeteorReport>()
                        .eq(MeteorReport::getReporterId, currentUserId)
                        .eq(MeteorReport::getDeleted, 0)
                        .orderByDesc(MeteorReport::getStartTime)
        );
    }

    public MeteorReport getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        MeteorReport report = meteorReportMapper.selectById(id);

        if (report == null || report.getDeleted() != 0) {
            throw new BusinessException("流星报告不存在");
        }

        if (!report.getReporterId().equals(currentUserId)) {
            throw new BusinessException("无权访问此流星报告");
        }

        return report;
    }

    public double calculateZHR(MeteorReport report, double radiantAltitudeDegrees) {
        if (report.getCount() == null || report.getStartTime() == null || report.getEndTime() == null) {
            return 0;
        }

        Duration duration = Duration.between(report.getStartTime(), report.getEndTime());
        double observationHours = duration.toHours();

        if (observationHours <= 0) {
            return 0;
        }

        return zhrCalculator.calculateZhr(report.getCount(), observationHours, radiantAltitudeDegrees);
    }

    public AstroStatsDTO.MeteorStats getShowerStats(MeteorShower showerName) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        List<MeteorReport> reports = meteorReportMapper.selectList(
                new LambdaQueryWrapper<MeteorReport>()
                        .eq(MeteorReport::getMeteorShower, showerName)
                        .eq(MeteorReport::getReporterId, currentUserId)
                        .eq(MeteorReport::getDeleted, 0)
                        .orderByAsc(MeteorReport::getStartTime)
        );

        List<AstroStatsDTO.ZHRDataPoint> zhrCurve = new ArrayList<>();
        Map<String, Integer> showerReportCount = new HashMap<>();

        for (MeteorReport report : reports) {
            String key = report.getMeteorShower().name();
            showerReportCount.put(key, showerReportCount.getOrDefault(key, 0) + 1);

            AstroStatsDTO.ZHRDataPoint point = new AstroStatsDTO.ZHRDataPoint();
            point.setTime(report.getStartTime().toString());
            point.setCount(report.getCount());
            point.setZhr(calculateZHR(report, 45.0));
            zhrCurve.add(point);
        }

        AstroStatsDTO.MeteorStats stats = new AstroStatsDTO.MeteorStats();
        stats.setShowerReportCount(showerReportCount);
        stats.setZhrCurve(zhrCurve);

        return stats;
    }

    @Transactional
    public MeteorReport updateStatus(Long id, ReportStatus status) {
        MeteorReport report = getById(id);
        report.setStatus(status);
        report.setUpdatedAt(LocalDateTime.now());
        meteorReportMapper.updateById(report);
        return report;
    }

    public List<MeteorReport> findOverlappingReports(Long currentReportId, LocalDateTime startTime, LocalDateTime endTime) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return List.of();
        }

        return meteorReportMapper.selectList(
                new LambdaQueryWrapper<MeteorReport>()
                        .ne(MeteorReport::getId, currentReportId)
                        .eq(MeteorReport::getReporterId, currentUserId)
                        .eq(MeteorReport::getDeleted, 0)
                        .and(w -> w
                                .between(MeteorReport::getStartTime, startTime, endTime)
                                .or()
                                .between(MeteorReport::getEndTime, startTime, endTime)
                        )
        );
    }
}
