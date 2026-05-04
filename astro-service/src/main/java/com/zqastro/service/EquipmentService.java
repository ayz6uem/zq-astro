package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqastro.common.enums.EquipmentType;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.EquipmentMapper;
import com.zqastro.entity.Equipment;
import com.zqastro.service.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;
    private final ObservatoryService observatoryService;

    @Transactional
    public Equipment addEquipment(Long observatoryId, EquipmentType type, 
                                    String brand, String model, String specification) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        if (!observatoryService.validateObservatoryOwnership(observatoryId, currentUserId)) {
            throw new BusinessException("无权向此观测站添加设备");
        }

        Equipment equipment = new Equipment();
        equipment.setObservatoryId(observatoryId);
        equipment.setType(type);
        equipment.setBrand(brand);
        equipment.setModel(model);
        equipment.setSpecification(specification);
        equipment.setStatus("ACTIVE");
        equipment.setCreatedAt(LocalDateTime.now());
        equipment.setUpdatedAt(LocalDateTime.now());
        equipment.setCreatedBy(currentUserId);
        equipment.setUpdatedBy(currentUserId);
        equipment.setDeleted(0);

        equipmentMapper.insert(equipment);
        return equipment;
    }

    public List<Equipment> getByObservatoryId(Long observatoryId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            throw new BusinessException("用户未登录");
        }

        if (!observatoryService.validateObservatoryOwnership(observatoryId, currentUserId)) {
            throw new BusinessException("无权访问此观测站的设备");
        }

        return equipmentMapper.selectList(
                new LambdaQueryWrapper<Equipment>()
                        .eq(Equipment::getObservatoryId, observatoryId)
                        .eq(Equipment::getDeleted, 0)
                        .orderByAsc(Equipment::getType)
        );
    }

    public Equipment getById(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Equipment equipment = equipmentMapper.selectById(id);

        if (equipment == null || equipment.getDeleted() != 0) {
            throw new BusinessException("设备不存在");
        }

        if (!observatoryService.validateObservatoryOwnership(equipment.getObservatoryId(), currentUserId)) {
            throw new BusinessException("无权访问此设备");
        }

        return equipment;
    }
}
