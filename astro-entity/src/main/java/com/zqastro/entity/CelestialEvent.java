package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.EventStatus;
import com.zqastro.common.enums.EventType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("celestial_event")
public class CelestialEvent extends BaseEntity {
    private String name;
    private EventType type;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private String visibility;
    private String recommendedEquipment;
    private EventStatus status;
}
