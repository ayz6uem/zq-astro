package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zqastro.common.enums.ReportStatus;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.ObservationReportMapper;
import com.zqastro.entity.ObservationReport;
import com.zqastro.entity.dto.ReportCreateDTO;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ObservationReportService {

    private final ObservationReportMapper observationReportMapper;
    private final ObservationSessionService sessionService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ObservationReport create(ReportCreateDTO dto, boolean publish) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        sessionService.getById(dto.getSessionId());

        ObservationReport report = new ObservationReport();
        report.setSessionId(dto.getSessionId());
        report.setTitle(dto.getTitle());
        report.setContent(dto.getContent());
        report.setConditions(dto.getConditions());
        report.setHighlights(dto.getHighlights());
        report.setSubmittedAt(LocalDateTime.now());
        report.setStatus(publish ? ReportStatus.PUBLISHED : ReportStatus.DRAFT);

        try {
            if (dto.getEquipmentIds() != null) {
                report.setEquipmentUsed(objectMapper.writeValueAsString(dto.getEquipmentIds()));
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }

        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        report.setCreatedBy(currentUserId);
        report.setUpdatedBy(currentUserId);
        report.setDeleted(0);

        observationReportMapper.insert(report);
        return report;
    }

    public Page<ObservationReport> listPublishedReports(int page, int size) {
        return observationReportMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ObservationReport>()
                        .eq(ObservationReport::getStatus, ReportStatus.PUBLISHED)
                        .eq(ObservationReport::getDeleted, 0)
                        .orderByDesc(ObservationReport::getSubmittedAt)
        );
    }

    public Page<ObservationReport> listMyReports(int page, int size) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        return observationReportMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ObservationReport>()
                        .eq(ObservationReport::getCreatedBy, currentUserId)
                        .eq(ObservationReport::getDeleted, 0)
                        .orderByDesc(ObservationReport::getCreatedAt)
        );
    }

    public ObservationReport getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ObservationReport report = observationReportMapper.selectById(id);

        if (report == null || report.getDeleted() != 0) {
            throw new BusinessException("观测报告不存在");
        }

        if (report.getStatus() != ReportStatus.PUBLISHED && 
            !report.getCreatedBy().equals(currentUserId)) {
            throw new BusinessException("无权访问此观测报告");
        }

        return report;
    }

    @Transactional
    public ObservationReport publish(Long id) {
        ObservationReport report = getById(id);
        if (report.getStatus() == ReportStatus.PUBLISHED) {
            return report;
        }
        report.setStatus(ReportStatus.PUBLISHED);
        report.setSubmittedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        observationReportMapper.updateById(report);
        return report;
    }

    @Transactional
    public ObservationReport updateStatus(Long id, ReportStatus status) {
        ObservationReport report = getById(id);
        report.setStatus(status);
        report.setUpdatedAt(LocalDateTime.now());
        observationReportMapper.updateById(report);
        return report;
    }
}
