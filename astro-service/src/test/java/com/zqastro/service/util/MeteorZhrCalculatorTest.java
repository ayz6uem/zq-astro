package com.zqastro.service.util;

import com.zqastro.common.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MeteorZhrCalculatorTest {

    private MeteorZhrCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new MeteorZhrCalculator();
    }

    @Test
    @DisplayName("测试基础ZHR计算")
    void testBasicZhrCalculation() {
        int count = 20;
        double observationHours = 1.0;
        double radiantAltitude = 45.0;

        double zhr = calculator.calculateZhr(count, observationHours, radiantAltitude);

        double sinH = Math.sin(Math.toRadians(45.0));
        double expected = (20.0 / 1.0) * (1.0 / sinH);

        assertEquals(expected, zhr, 0.01);
    }

    @Test
    @DisplayName("测试ZHR计算 - 带极限星等和星族指数")
    void testZhrWithMagnitudeCorrection() {
        int count = 20;
        double observationHours = 1.0;
        double radiantAltitude = 45.0;
        double limitingMagnitude = 6.0;
        double populationIndex = 2.0;

        double zhr = calculator.calculateZhr(count, observationHours, radiantAltitude, limitingMagnitude, populationIndex);

        double sinH = Math.sin(Math.toRadians(45.0));
        double altitudeCorrection = 1.0 / sinH;
        double magnitudeCorrection = Math.pow(2.0, 6.5 - 6.0);
        double expected = (20.0 / 1.0) * altitudeCorrection * magnitudeCorrection;

        assertEquals(expected, zhr, 0.01);
    }

    @Test
    @DisplayName("测试ZHR计算 - 辐射点在地平线以下")
    void testZhrWithLowRadiant() {
        int count = 20;
        double observationHours = 1.0;
        double radiantAltitude = 0.0;

        double zhr = calculator.calculateZhr(count, observationHours, radiantAltitude);

        assertEquals(0.0, zhr, 0.01);
    }

    @Test
    @DisplayName("测试ZHR计算 - 负数计数异常")
    void testZhrWithNegativeCount() {
        int count = -5;
        double observationHours = 1.0;
        double radiantAltitude = 45.0;

        assertThrows(BusinessException.class, () -> 
            calculator.calculateZhr(count, observationHours, radiantAltitude)
        );
    }

    @Test
    @DisplayName("测试ZHR计算 - 零时长异常")
    void testZhrWithZeroDuration() {
        int count = 20;
        double observationHours = 0.0;
        double radiantAltitude = 45.0;

        assertThrows(BusinessException.class, () -> 
            calculator.calculateZhr(count, observationHours, radiantAltitude)
        );
    }

    @Test
    @DisplayName("测试修正后计数计算")
    void testCorrectedCount() {
        int rawCount = 10;
        double observationHours = 1.0;
        double radiantAltitude = 30.0;

        double correctedCount = calculator.calculateCorrectedCount(rawCount, observationHours, radiantAltitude);

        double sinH = Math.sin(Math.toRadians(30.0));
        double altitudeCorrection = 1.0 / sinH;
        double expected = 10.0 * altitudeCorrection;

        assertEquals(expected, correctedCount, 0.01);
    }

    @Test
    @DisplayName("测试不同天顶距的ZHR计算")
    void testZhrWithDifferentAltitudes() {
        int count = 30;
        double observationHours = 2.0;

        double zhrAtZenith = calculator.calculateZhr(count, observationHours, 90.0);
        double zhrAt45 = calculator.calculateZhr(count, observationHours, 45.0);
        double zhrAt30 = calculator.calculateZhr(count, observationHours, 30.0);

        assertTrue(zhrAtZenith < zhrAt45);
        assertTrue(zhrAt45 < zhrAt30);
    }

    @Test
    @DisplayName("测试英仙座流星雨典型场景")
    void testPerseidsTypicalScenario() {
        int count = 50;
        double observationHours = 2.0;
        double radiantAltitude = 60.0;
        double limitingMagnitude = 6.5;
        double populationIndex = 2.0;

        double zhr = calculator.calculateZhr(count, observationHours, radiantAltitude, limitingMagnitude, populationIndex);

        double ratePerHour = 50.0 / 2.0;
        double sinH = Math.sin(Math.toRadians(60.0));
        double altitudeCorrection = 1.0 / sinH;
        double expected = ratePerHour * altitudeCorrection;

        assertEquals(expected, zhr, 0.01);
    }

    @Test
    @DisplayName("测试双子座流星雨高流量场景")
    void testGeminidsHighActivity() {
        int count = 120;
        double observationHours = 1.0;
        double radiantAltitude = 50.0;

        double zhr = calculator.calculateZhr(count, observationHours, radiantAltitude);

        double sinH = Math.sin(Math.toRadians(50.0));
        double expected = 120.0 * (1.0 / sinH);

        assertEquals(expected, zhr, 0.01);
        assertTrue(zhr > 120.0);
    }
}
