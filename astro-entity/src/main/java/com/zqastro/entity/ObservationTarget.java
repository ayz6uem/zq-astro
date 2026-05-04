package com.zqastro.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.zqastro.common.enums.ObjectType;
import com.zqastro.common.enums.ObservationQuality;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("observation_target")
public class ObservationTarget extends BaseEntity {
    private Long sessionId;
    private String objectName;
    private ObjectType objectType;
    private String catalogId;
    private String constellation;
    private Double rightAscension;
    private Double declination;
    private Double magnitude;
    private String exposureSettings;
    private Double totalExposureTime;
    private Integer frames;
    private String resultImage;
    private String notes;
    private ObservationQuality quality;
}
