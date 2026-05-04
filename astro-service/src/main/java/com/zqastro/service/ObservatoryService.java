package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zqastro.common.enums.ObservatoryStatus;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.ObservatoryMapper;
import com.zqastro.entity.Observatory;
import com.zqastro.entity.dto.ObservatoryCreateDTO;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObservatoryService {

    private final ObservatoryMapper observatoryMapper;
    private final ObjectMapper objectMapper;

    @Transactional
    public Observatory create(ObservatoryCreateDTO dto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        Observatory observatory = new Observatory();
        observatory.setName(dto.getName());
        observatory.setObserverId(currentUserId);
        observatory.setBortleClass(dto.getBortleClass());
        observatory.setStatus(dto.getStatus() != null ? dto.getStatus() : ObservatoryStatus.ACTIVE);

        try {
            if (dto.getLocation() != null) {
                observatory.setLocation(objectMapper.writeValueAsString(dto.getLocation()));
            }
            if (dto.getEquipment() != null) {
                observatory.setEquipment(objectMapper.writeValueAsString(dto.getEquipment()));
            }
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }

        observatory.setCreatedAt(LocalDateTime.now());
        observatory.setUpdatedAt(LocalDateTime.now());
        observatory.setCreatedBy(currentUserId);
        observatory.setUpdatedBy(currentUserId);
        observatory.setDeleted(0);

        observatoryMapper.insert(observatory);
        return observatory;
    }

    public List<Observatory> getMyObservatories() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        return observatoryMapper.selectList(
                new LambdaQueryWrapper<Observatory>()
                        .eq(Observatory::getObserverId, currentUserId)
                        .eq(Observatory::getDeleted, 0)
                        .orderByDesc(Observatory::getCreatedAt)
        );
    }

    public Observatory getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Observatory observatory = observatoryMapper.selectById(id);

        if (observatory == null || observatory.getDeleted() != 0) {
            throw new BusinessException("观测站不存在");
        }

        if (!observatory.getObserverId().equals(currentUserId)) {
            throw new BusinessException("无权访问此观测站");
        }

        return observatory;
    }

    public boolean validateObservatoryOwnership(Long observatoryId, Long userId) {
        Observatory observatory = observatoryMapper.selectById(observatoryId);
        if (observatory == null || observatory.getDeleted() != 0) {
            return false;
        }
        return observatory.getObserverId().equals(userId);
    }
}
