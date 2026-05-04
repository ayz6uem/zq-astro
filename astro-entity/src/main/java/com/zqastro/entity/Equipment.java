package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.EquipmentType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("equipment")
public class Equipment extends BaseEntity {
    private Long observatoryId;
    private EquipmentType type;
    private String brand;
    private String model;
    private String specification;
    private LocalDate purchaseDate;
    private String status;
}
