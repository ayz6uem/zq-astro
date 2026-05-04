package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.ObservatoryStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("observatory")
public class Observatory extends BaseEntity {
    private String name;
    private Long observerId;
    private String location;
    private Integer bortleClass;
    private String equipment;
    private ObservatoryStatus status;
}
