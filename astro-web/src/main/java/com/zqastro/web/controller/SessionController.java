package com.zqastro.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqastro.common.result.Result;
import com.zqastro.entity.ObservationSession;
import com.zqastro.entity.ObservationTarget;
import com.zqastro.entity.dto.CalendarEventDTO;
import com.zqastro.entity.dto.SessionCreateDTO;
import com.zqastro.entity.dto.TargetCreateDTO;
import com.zqastro.service.ObservationSessionService;
import com.zqastro.service.ObservationTargetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Tag(name = "观测会话管理", description = "观测会话和目标管理接口")
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final ObservationSessionService sessionService;
    private final ObservationTargetService targetService;

    @Operation(summary = "创建观测会话")
    @PostMapping
    public Result<ObservationSession> create(@Valid @RequestBody SessionCreateDTO dto) {
        ObservationSession session = sessionService.create(dto);
        return Result.success(session);
    }

    @Operation(summary = "获取观测会话列表")
    @GetMapping
    public Result<Page<ObservationSession>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ObservationSession> sessions = sessionService.listMySessions(page, size);
        return Result.success(sessions);
    }

    @Operation(summary = "获取观测会话详情")
    @GetMapping("/{id}")
    public Result<ObservationSession> getById(@PathVariable Long id) {
        ObservationSession session = sessionService.getById(id);
        return Result.success(session);
    }

    @Operation(summary = "获取观测会话的所有目标")
    @GetMapping("/{id}/targets")
    public Result<List<ObservationTarget>> getTargets(@PathVariable Long id) {
        List<ObservationTarget> targets = targetService.getBySessionId(id);
        return Result.success(targets);
    }

    @Operation(summary = "添加观测目标到会话")
    @PostMapping("/{id}/targets")
    public Result<ObservationTarget> addTarget(@PathVariable Long id, @Valid @RequestBody TargetCreateDTO dto) {
        dto.setSessionId(id);
        ObservationTarget target = targetService.create(dto);
        return Result.success(target);
    }

    @Operation(summary = "获取观测日历数据")
    @GetMapping("/calendar")
    public Result<List<CalendarEventDTO>> getCalendarData(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        if (month == null) {
            month = LocalDate.now().getMonthValue();
        }

        List<ObservationSession> sessions = sessionService.getCalendarData(year, month);
        List<CalendarEventDTO> events = new ArrayList<>();

        for (ObservationSession session : sessions) {
            CalendarEventDTO event = new CalendarEventDTO();
            event.setDate(session.getDate());

            List<CalendarEventDTO.SessionCalendarEvent> sessionEvents = new ArrayList<>();
            CalendarEventDTO.SessionCalendarEvent sessionEvent = new CalendarEventDTO.SessionCalendarEvent();
            sessionEvent.setSessionId(session.getId());
            sessionEvent.setDurationHours(sessionService.calculateDurationHours(session.getStartTime(), session.getEndTime()));
            sessionEvents.add(sessionEvent);
            event.setSessions(sessionEvents);

            events.add(event);
        }

        return Result.success(events);
    }
}
