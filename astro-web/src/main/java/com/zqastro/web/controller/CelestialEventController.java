package com.zqastro.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqastro.common.enums.EventStatus;
import com.zqastro.common.enums.EventType;
import com.zqastro.common.result.Result;
import com.zqastro.entity.CelestialEvent;
import com.zqastro.service.CelestialEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "天文事件", description = "天文事件日历接口")
@RestController
@RequestMapping("/api/celestial-events")
@RequiredArgsConstructor
public class CelestialEventController {

    private final CelestialEventService celestialEventService;

    @Operation(summary = "获取天文事件列表")
    @GetMapping
    public Result<Page<CelestialEvent>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) EventType type,
            @RequestParam(required = false) EventStatus status) {
        Page<CelestialEvent> events = celestialEventService.listEvents(page, size, type, status);
        return Result.success(events);
    }

    @Operation(summary = "获取月度天文事件")
    @GetMapping("/monthly")
    public Result<List<CelestialEvent>> getMonthlyEvents(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        if (month == null) {
            month = LocalDate.now().getMonthValue();
        }
        List<CelestialEvent> events = celestialEventService.getMonthlyEvents(year, month);
        return Result.success(events);
    }

    @Operation(summary = "获取即将到来的事件")
    @GetMapping("/upcoming")
    public Result<List<CelestialEvent>> getUpcomingEvents(@RequestParam(defaultValue = "10") int limit) {
        List<CelestialEvent> events = celestialEventService.getUpcomingEvents(limit);
        return Result.success(events);
    }

    @Operation(summary = "获取天文事件详情")
    @GetMapping("/{id}")
    public Result<CelestialEvent> getById(@PathVariable Long id) {
        CelestialEvent event = celestialEventService.getById(id);
        return Result.success(event);
    }
}
