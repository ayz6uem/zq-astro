package com.zqastro.entity.dto;

import com.zqastro.common.enums.ObservationQuality;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TargetCreateDTO {
    @NotNull(message = "会话ID不能为空")
    private Long sessionId;

    @NotBlank(message = "天体名称不能为空")
    private String objectName;

    private String catalogId;
    private Double rightAscension;
    private Double declination;
    private Double magnitude;
    private ExposureSettings exposureSettings;
    private Double totalExposureTime;
    private Integer frames;
    private String resultImage;
    private String notes;
    private ObservationQuality quality;

    @Data
    public static class ExposureSettings {
        private Double exposurePerFrame;
        private Integer iso;
        private Double aperture;
        private Integer binning;
        private String filter;
        private Integer gain;
        private String camera;
        private String telescope;
    }
}
