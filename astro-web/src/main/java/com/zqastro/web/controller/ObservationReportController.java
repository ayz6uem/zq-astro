package com.zqastro.web.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqastro.common.enums.ReportStatus;
import com.zqastro.common.result.Result;
import com.zqastro.entity.ObservationReport;
import com.zqastro.entity.dto.ReportCreateDTO;
import com.zqastro.service.ObservationReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "观测报告", description = "观测报告管理接口")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ObservationReportController {

    private final ObservationReportService observationReportService;

    @Operation(summary = "创建观测报告（草稿）")
    @PostMapping
    public Result<ObservationReport> createDraft(@Valid @RequestBody ReportCreateDTO dto) {
        ObservationReport report = observationReportService.create(dto, false);
        return Result.success(report);
    }

    @Operation(summary = "发布观测报告")
    @PostMapping("/publish")
    public Result<ObservationReport> publish(@Valid @RequestBody ReportCreateDTO dto) {
        ObservationReport report = observationReportService.create(dto, true);
        return Result.success(report);
    }

    @Operation(summary = "获取已发布的报告列表")
    @GetMapping("/published")
    public Result<Page<ObservationReport>> listPublished(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ObservationReport> reports = observationReportService.listPublishedReports(page, size);
        return Result.success(reports);
    }

    @Operation(summary = "获取我的报告列表")
    @GetMapping("/mine")
    public Result<Page<ObservationReport>> listMyReports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ObservationReport> reports = observationReportService.listMyReports(page, size);
        return Result.success(reports);
    }

    @Operation(summary = "获取报告详情")
    @GetMapping("/{id}")
    public Result<ObservationReport> getById(@PathVariable Long id) {
        ObservationReport report = observationReportService.getById(id);
        return Result.success(report);
    }

    @Operation(summary = "发布草稿")
    @PostMapping("/{id}/publish")
    public Result<ObservationReport> publishReport(@PathVariable Long id) {
        ObservationReport report = observationReportService.publish(id);
        return Result.success(report);
    }

    @Operation(summary = "更新报告状态")
    @PutMapping("/{id}/status")
    public Result<ObservationReport> updateStatus(@PathVariable Long id, @RequestParam ReportStatus status) {
        ObservationReport report = observationReportService.updateStatus(id, status);
        return Result.success(report);
    }
}
