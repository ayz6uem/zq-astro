package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.ObjectType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("celestial_object")
public class CelestialObject extends BaseEntity {
    private String name;
    private String commonName;
    private ObjectType type;
    private String catalogId;
    private String constellation;
    private Double rightAscension;
    private Double declination;
    private Double magnitude;
    private String description;
}
