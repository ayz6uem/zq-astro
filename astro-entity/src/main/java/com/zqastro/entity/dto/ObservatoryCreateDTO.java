package com.zqastro.entity.dto;

import com.zqastro.common.enums.ObservatoryStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ObservatoryCreateDTO {
    @NotBlank(message = "观测站名称不能为空")
    private String name;

    @NotNull(message = "位置信息不能为空")
    private Location location;

    private Integer bortleClass;
    private List<EquipmentItem> equipment;
    private ObservatoryStatus status;

    @Data
    public static class Location {
        private Double longitude;
        private Double latitude;
        private Double altitude;
        private String address;
    }

    @Data
    public static class EquipmentItem {
        private String type;
        private String brand;
        private String model;
        private String specification;
    }
}
