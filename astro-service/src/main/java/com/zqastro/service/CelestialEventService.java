package com.zqastro.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqastro.common.enums.EventStatus;
import com.zqastro.common.enums.EventType;
import com.zqastro.common.exception.BusinessException;
import com.zqastro.dao.mapper.CelestialEventMapper;
import com.zqastro.entity.CelestialEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CelestialEventService {

    private final CelestialEventMapper celestialEventMapper;

    public Page<CelestialEvent> listEvents(int page, int size, EventType type, EventStatus status) {
        LambdaQueryWrapper<CelestialEvent> wrapper = new LambdaQueryWrapper<CelestialEvent>()
                .eq(CelestialEvent::getDeleted, 0)
                .orderByAsc(CelestialEvent::getStartTime);

        if (type != null) {
            wrapper.eq(CelestialEvent::getType, type);
        }
        if (status != null) {
            wrapper.eq(CelestialEvent::getStatus, status);
        }

        return celestialEventMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<CelestialEvent> getMonthlyEvents(int year, int month) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusNanos(1);

        return celestialEventMapper.selectList(
                new LambdaQueryWrapper<CelestialEvent>()
                        .eq(CelestialEvent::getDeleted, 0)
                        .and(w -> w
                                .between(CelestialEvent::getStartTime, start, end)
                                .or()
                                .between(CelestialEvent::getEndTime, start, end)
                                .or()
                                .lt(CelestialEvent::getStartTime, start)
                                .gt(CelestialEvent::getEndTime, end)
                        )
                        .orderByAsc(CelestialEvent::getStartTime)
        );
    }

    public CelestialEvent getById(Long id) {
        CelestialEvent event = celestialEventMapper.selectById(id);
        if (event == null || event.getDeleted() != 0) {
            throw new BusinessException("天文事件不存在");
        }
        return event;
    }

    public List<CelestialEvent> getUpcomingEvents(int limit) {
        LocalDateTime now = LocalDateTime.now();
        return celestialEventMapper.selectList(
                new LambdaQueryWrapper<CelestialEvent>()
                        .eq(CelestialEvent::getDeleted, 0)
                        .ge(CelestialEvent::getEndTime, now)
                        .orderByAsc(CelestialEvent::getStartTime)
                        .last("LIMIT " + limit)
        );
    }
}
