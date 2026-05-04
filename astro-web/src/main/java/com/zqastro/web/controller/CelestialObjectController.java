package com.zqastro.web.controller;

import com.zqastro.common.result.Result;
import com.zqastro.entity.CelestialObject;
import com.zqastro.service.CelestialObjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "天体搜索", description = "天体目录搜索接口")
@RestController
@RequestMapping("/api/objects")
@RequiredArgsConstructor
public class CelestialObjectController {

    private final CelestialObjectService celestialObjectService;

    @Operation(summary = "搜索天体（自动补全）")
    @GetMapping("/search")
    public Result<List<CelestialObject>> search(@RequestParam(required = false) String q) {
        List<CelestialObject> objects = celestialObjectService.search(q);
        return Result.success(objects);
    }

    @Operation(summary = "根据星表编号获取天体信息")
    @GetMapping("/catalog/{catalogId}")
    public Result<CelestialObject> getByCatalogId(@PathVariable String catalogId) {
        CelestialObject object = celestialObjectService.getByCatalogId(catalogId);
        return Result.success(object);
    }
}
