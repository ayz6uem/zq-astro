package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zqastro.common.enums.ObservationQuality;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.ObservationTargetMapper;
import com.zqastro.entity.ObservationTarget;
import com.zqastro.entity.dto.TargetCreateDTO;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObservationTargetService {

    private final ObservationTargetMapper targetMapper;
    private final ObservationSessionService sessionService;
    private final CelestialObjectService celestialObjectService;
    private final ObjectMapper objectMapper;

    @Transactional
    public ObservationTarget create(TargetCreateDTO dto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        sessionService.getById(dto.getSessionId());

        ObservationTarget target = new ObservationTarget();
        target.setSessionId(dto.getSessionId());
        target.setObjectName(dto.getObjectName());
        target.setCatalogId(dto.getCatalogId());
        target.setRightAscension(dto.getRightAscension());
        target.setDeclination(dto.getDeclination());
        target.setMagnitude(dto.getMagnitude());
        target.setTotalExposureTime(dto.getTotalExposureTime());
        target.setFrames(dto.getFrames());
        target.setResultImage(dto.getResultImage());
        target.setNotes(dto.getNotes());
        target.setQuality(dto.getQuality());

        try {
            if (dto.getExposureSettings() != null) {
                target.setExposureSettings(objectMapper.writeValueAsString(dto.getExposureSettings()));
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }

        target.setCreatedAt(LocalDateTime.now());
        target.setUpdatedAt(LocalDateTime.now());
        target.setCreatedBy(currentUserId);
        target.setUpdatedBy(currentUserId);
        target.setDeleted(0);

        targetMapper.insert(target);
        return target;
    }

    public List<ObservationTarget> getBySessionId(Long sessionId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        sessionService.getById(sessionId);

        return targetMapper.selectList(
                new LambdaQueryWrapper<ObservationTarget>()
                        .eq(ObservationTarget::getSessionId, sessionId)
                        .eq(ObservationTarget::getDeleted, 0)
                        .orderByAsc(ObservationTarget::getCreatedAt)
        );
    }

    public ObservationTarget getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        ObservationTarget target = targetMapper.selectById(id);

        if (target == null || target.getDeleted() != 0) {
            throw new BusinessException("观测目标不存在");
        }

        sessionService.getById(target.getSessionId());

        return target;
    }

    @Transactional
    public ObservationTarget updateQuality(Long id, ObservationQuality quality) {
        ObservationTarget target = getById(id);
        target.setQuality(quality);
        target.setUpdatedAt(LocalDateTime.now());
        targetMapper.updateById(target);
        return target;
    }
}
