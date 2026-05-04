package com.zqastro.web.controller;

import com.zqastro.common.result.Result;
import com.zqastro.entity.dto.AstroStatsDTO;
import com.zqastro.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "数据统计", description = "数据统计接口")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取个人观测统计")
    @GetMapping("/personal")
    public Result<AstroStatsDTO> getPersonalStats() {
        AstroStatsDTO stats = statisticsService.getPersonalStats();
        return Result.success(stats);
    }
}
