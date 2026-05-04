package com.zqastro.common.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumTest {

    @Test
    @DisplayName("测试观测站状态枚举")
    void testObservatoryStatusEnum() {
        assertEquals("ACTIVE", ObservatoryStatus.ACTIVE.name());
        assertEquals("INACTIVE", ObservatoryStatus.INACTIVE.name());
        assertEquals(2, ObservatoryStatus.values().length);
    }

    @Test
    @DisplayName("测试设备类型枚举")
    void testEquipmentTypeEnum() {
        EquipmentType[] types = EquipmentType.values();
        assertEquals(6, types.length);
        
        assertTrue(containsEnum(types, "TELESCOPE"));
        assertTrue(containsEnum(types, "CAMERA"));
        assertTrue(containsEnum(types, "MOUNT"));
        assertTrue(containsEnum(types, "FILTER"));
        assertTrue(containsEnum(types, "GUIDER"));
        assertTrue(containsEnum(types, "OTHER"));
    }

    @Test
    @DisplayName("测试天气状况枚举")
    void testWeatherConditionEnum() {
        WeatherCondition[] conditions = WeatherCondition.values();
        assertEquals(3, conditions.length);
        
        assertTrue(containsEnum(conditions, "CLEAR"));
        assertTrue(containsEnum(conditions, "PARTLY_CLOUDY"));
        assertTrue(containsEnum(conditions, "HAZY"));
    }

    @Test
    @DisplayName("测试天体类型枚举")
    void testObjectTypeEnum() {
        ObjectType[] types = ObjectType.values();
        assertEquals(10, types.length);
        
        assertTrue(containsEnum(types, "STAR"));
        assertTrue(containsEnum(types, "NEBULA"));
        assertTrue(containsEnum(types, "GALAXY"));
        assertTrue(containsEnum(types, "PLANET"));
        assertTrue(containsEnum(types, "MOON"));
        assertTrue(containsEnum(types, "COMET"));
        assertTrue(containsEnum(types, "ASTEROID"));
        assertTrue(containsEnum(types, "METEOR_SHOWER"));
        assertTrue(containsEnum(types, "DOUBLE_STAR"));
        assertTrue(containsEnum(types, "CLUSTER"));
    }

    @Test
    @DisplayName("测试观测质量枚举")
    void testObservationQualityEnum() {
        ObservationQuality[] qualities = ObservationQuality.values();
        assertEquals(4, qualities.length);
        
        assertTrue(containsEnum(qualities, "EXCELLENT"));
        assertTrue(containsEnum(qualities, "GOOD"));
        assertTrue(containsEnum(qualities, "FAIR"));
        assertTrue(containsEnum(qualities, "POOR"));
    }

    @Test
    @DisplayName("测试流星雨名称枚举")
    void testMeteorShowerEnum() {
        MeteorShower[] showers = MeteorShower.values();
        assertEquals(7, showers.length);
        
        assertTrue(containsEnum(showers, "PERSEIDS"));
        assertTrue(containsEnum(showers, "LEONIDS"));
        assertTrue(containsEnum(showers, "GEMINIDS"));
        assertTrue(containsEnum(showers, "QUADRANTIDS"));
        assertTrue(containsEnum(showers, "ETA_AQUARIIDS"));
        assertTrue(containsEnum(showers, "SPORADIC"));
        assertTrue(containsEnum(showers, "OTHER"));
    }

    @Test
    @DisplayName("测试流星颜色枚举")
    void testMeteorColorEnum() {
        MeteorColor[] colors = MeteorColor.values();
        assertEquals(7, colors.length);
        
        assertTrue(containsEnum(colors, "WHITE"));
        assertTrue(containsEnum(colors, "YELLOW"));
        assertTrue(containsEnum(colors, "GREEN"));
        assertTrue(containsEnum(colors, "BLUE"));
        assertTrue(containsEnum(colors, "RED"));
        assertTrue(containsEnum(colors, "ORANGE"));
        assertTrue(containsEnum(colors, "MULTI"));
    }

    @Test
    @DisplayName("测试报告状态枚举")
    void testReportStatusEnum() {
        ReportStatus[] statuses = ReportStatus.values();
        assertEquals(5, statuses.length);
        
        assertTrue(containsEnum(statuses, "PENDING_REVIEW"));
        assertTrue(containsEnum(statuses, "VERIFIED"));
        assertTrue(containsEnum(statuses, "REJECTED"));
        assertTrue(containsEnum(statuses, "DRAFT"));
        assertTrue(containsEnum(statuses, "PUBLISHED"));
    }

    @Test
    @DisplayName("测试事件类型枚举")
    void testEventTypeEnum() {
        EventType[] types = EventType.values();
        assertEquals(6, types.length);
        
        assertTrue(containsEnum(types, "ECLIPSE"));
        assertTrue(containsEnum(types, "COMET_APPARITION"));
        assertTrue(containsEnum(types, "METEOR_SHOWER"));
        assertTrue(containsEnum(types, "PLANETARY_ALIGNMENT"));
        assertTrue(containsEnum(types, "LUNAR_OCCULTATION"));
        assertTrue(containsEnum(types, "NOVA"));
    }

    @Test
    @DisplayName("测试事件状态枚举")
    void testEventStatusEnum() {
        EventStatus[] statuses = EventStatus.values();
        assertEquals(3, statuses.length);
        
        assertTrue(containsEnum(statuses, "UPCOMING"));
        assertTrue(containsEnum(statuses, "ONGOING"));
        assertTrue(containsEnum(statuses, "COMPLETED"));
    }

    private <E extends Enum<E>> boolean containsEnum(E[] enumValues, String name) {
        for (E value : enumValues) {
            if (value.name().equals(name)) {
                return true;
            }
        }
        return false;
    }
}
