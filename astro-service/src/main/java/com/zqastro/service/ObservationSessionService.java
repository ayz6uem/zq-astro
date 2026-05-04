package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.ObservationSessionMapper;
import com.zqastro.entity.ObservationSession;
import com.zqastro.entity.dto.SessionCreateDTO;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObservationSessionService {

    private final ObservationSessionMapper sessionMapper;
    private final ObservatoryService observatoryService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ObservationSession create(SessionCreateDTO dto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        if (!observatoryService.validateObservatoryOwnership(dto.getObservatoryId(), currentUserId)) {
            throw new BusinessException("无权访问此观测站");
        }

        ObservationSession session = new ObservationSession();
        session.setObservatoryId(dto.getObservatoryId());
        session.setDate(dto.getDate());
        session.setStartTime(dto.getStartTime());
        session.setEndTime(dto.getEndTime());
        session.setWeatherCondition(dto.getWeatherCondition());
        session.setSeeing(dto.getSeeing());
        session.setTransparency(dto.getTransparency());
        session.setTemperature(dto.getTemperature());
        session.setHumidity(dto.getHumidity());
        session.setWindSpeed(dto.getWindSpeed());
        session.setMoonPhase(dto.getMoonPhase());
        session.setMoonAltitude(dto.getMoonAltitude());
        session.setNotes(dto.getNotes());

        try {
            if (dto.getTargetNames() != null) {
                session.setTargets(objectMapper.writeValueAsString(dto.getTargetNames()));
            }
            if (dto.getImages() != null) {
                session.setImages(objectMapper.writeValueAsString(dto.getImages()));
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }

        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        session.setCreatedBy(currentUserId);
        session.setUpdatedBy(currentUserId);
        session.setDeleted(0);

        sessionMapper.insert(session);
        return session;
    }

    public Page<ObservationSession> listMySessions(int page, int size) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        List<Long> myObservatoryIds = observatoryService.getMyObservatories().stream()
                .map(obs -> obs.getId())
                .toList();

        if (myObservatoryIds.isEmpty()) {
            return new Page<>(page, size);
        }

        return sessionMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<ObservationSession>()
                        .in(ObservationSession::getObservatoryId, myObservatoryIds)
                        .eq(ObservationSession::getDeleted, 0)
                        .orderByDesc(ObservationSession::getDate, ObservationSession::getStartTime)
        );
    }

    public ObservationSession getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ObservationSession session = sessionMapper.selectById(id);

        if (session == null || session.getDeleted() != 0) {
            throw new BusinessException("观测会话不存在");
        }

        if (!observatoryService.validateObservatoryOwnership(session.getObservatoryId(), currentUserId)) {
            throw new BusinessException("无权访问此观测会话");
        }

        return session;
    }

    public List<ObservationSession> getCalendarData(int year, int month) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        List<Long> myObservatoryIds = observatoryService.getMyObservatories().stream()
                .map(obs -> obs.getId())
                .toList();

        if (myObservatoryIds.isEmpty()) {
            return List.of();
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        return sessionMapper.selectList(
                new LambdaQueryWrapper<ObservationSession>()
                        .in(ObservationSession::getObservatoryId, myObservatoryIds)
                        .between(ObservationSession::getDate, startDate, endDate)
                        .eq(ObservationSession::getDeleted, 0)
                        .orderByAsc(ObservationSession::getDate, ObservationSession::getStartTime)
        );
    }

    public double calculateDurationHours(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return 0;
        }
        long minutes = ChronoUnit.MINUTES.between(startTime, endTime);
        return minutes / 60.0;
    }
}
