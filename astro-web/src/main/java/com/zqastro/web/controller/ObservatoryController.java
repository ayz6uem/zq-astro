package com.zqastro.web.controller;

import com.zqastro.common.enums.EquipmentType;
import com.zqastro.common.result.Result;
import com.zqastro.entity.Equipment;
import com.zqastro.entity.Observatory;
import com.zqastro.entity.dto.ObservatoryCreateDTO;
import com.zqastro.service.EquipmentService;
import com.zqastro.service.ObservatoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "观测站管理", description = "观测站和设备管理接口")
@RestController
@RequestMapping("/api/observatories")
@RequiredArgsConstructor
public class ObservatoryController {

    private final ObservatoryService observatoryService;
    private final EquipmentService equipmentService;

    @Operation(summary = "创建观测站")
    @PostMapping
    public Result<Observatory> create(@Valid @RequestBody ObservatoryCreateDTO dto) {
        Observatory observatory = observatoryService.create(dto);
        return Result.success(observatory);
    }

    @Operation(summary = "获取我的观测站列表")
    @GetMapping("/mine")
    public Result<List<Observatory>> getMyObservatories() {
        List<Observatory> observatories = observatoryService.getMyObservatories();
        return Result.success(observatories);
    }

    @Operation(summary = "获取观测站详情")
    @GetMapping("/{id}")
    public Result<Observatory> getById(@PathVariable Long id) {
        Observatory observatory = observatoryService.getById(id);
        return Result.success(observatory);
    }

    @Operation(summary = "添加设备到观测站")
    @PostMapping("/{id}/equipment")
    public Result<Equipment> addEquipment(
            @PathVariable Long id,
            @Parameter(description = "设备类型") @RequestParam EquipmentType type,
            @Parameter(description = "品牌") @RequestParam(required = false) String brand,
            @Parameter(description = "型号") @RequestParam(required = false) String model,
            @Parameter(description = "规格参数JSON") @RequestParam(required = false) String specification) {
        Equipment equipment = equipmentService.addEquipment(id, type, brand, model, specification);
        return Result.success(equipment);
    }

    @Operation(summary = "获取观测站的设备列表")
    @GetMapping("/{id}/equipment")
    public Result<List<Equipment>> getEquipment(@PathVariable Long id) {
        List<Equipment> equipment = equipmentService.getByObservatoryId(id);
        return Result.success(equipment);
    }
}
