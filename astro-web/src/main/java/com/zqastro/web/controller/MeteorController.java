package com.zqastro.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqastro.common.enums.MeteorShower;
import com.zqastro.common.result.Result;
import com.zqastro.entity.MeteorReport;
import com.zqastro.entity.dto.AstroStatsDTO;
import com.zqastro.entity.dto.MeteorReportCreateDTO;
import com.zqastro.service.MeteorReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "流星监测", description = "流星上报和统计接口")
@RestController
@RequestMapping("/api/meteors")
@RequiredArgsConstructor
public class MeteorController {

    private final MeteorReportService meteorReportService;

    @Operation(summary = "上报流星观测")
    @PostMapping
    public Result<MeteorReport> create(@Valid @RequestBody MeteorReportCreateDTO dto) {
        MeteorReport report = meteorReportService.create(dto);
        return Result.success(report);
    }

    @Operation(summary = "批量上报流星观测")
    @PostMapping("/batch")
    public Result<List<MeteorReport>> batchCreate(@Valid @RequestBody List<MeteorReportCreateDTO> dtos) {
        List<MeteorReport> reports = meteorReportService.batchCreate(dtos);
        return Result.success(reports);
    }

    @Operation(summary = "获取流星报告列表")
    @GetMapping
    public Result<Page<MeteorReport>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MeteorReport> reports = meteorReportService.listMyReports(page, size);
        return Result.success(reports);
    }

    @Operation(summary = "获取流星报告详情")
    @GetMapping("/{id}")
    public Result<MeteorReport> getById(@PathVariable Long id) {
        MeteorReport report = meteorReportService.getById(id);
        return Result.success(report);
    }

    @Operation(summary = "获取流星雨统计")
    @GetMapping("/shower-stats/{showerName}")
    public Result<AstroStatsDTO.MeteorStats> getShowerStats(@PathVariable MeteorShower showerName) {
        AstroStatsDTO.MeteorStats stats = meteorReportService.getShowerStats(showerName);
        return Result.success(stats);
    }
}
