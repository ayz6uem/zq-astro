package com.zqastro.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ObservationSessionServiceTest {

    private ObservationSessionService sessionService;

    @BeforeEach
    void setUp() {
        sessionService = new ObservationSessionService(null, null, null);
    }

    @Test
    @DisplayName("测试时长计算 - 正常时段")
    void testCalculateDurationHours() {
        LocalTime startTime = LocalTime.of(20, 0);
        LocalTime endTime = LocalTime.of(22, 30);

        double duration = sessionService.calculateDurationHours(startTime, endTime);

        assertEquals(2.5, duration, 0.01);
    }

    @Test
    @DisplayName("测试时长计算 - 跨午夜时段")
    void testCalculateDurationHoursAcrossMidnight() {
        LocalTime startTime = LocalTime.of(23, 0);
        LocalTime endTime = LocalTime.of(1, 0);

        double duration = sessionService.calculateDurationHours(startTime, endTime);

        assertEquals(-22.0, duration, 0.01);
    }

    @Test
    @DisplayName("测试时长计算 - 空值返回0")
    void testCalculateDurationHoursWithNull() {
        double duration1 = sessionService.calculateDurationHours(null, LocalTime.of(22, 0));
        double duration2 = sessionService.calculateDurationHours(LocalTime.of(20, 0), null);
        double duration3 = sessionService.calculateDurationHours(null, null);

        assertEquals(0.0, duration1, 0.01);
        assertEquals(0.0, duration2, 0.01);
        assertEquals(0.0, duration3, 0.01);
    }

    @Test
    @DisplayName("测试时长计算 - 整小时")
    void testCalculateDurationHoursExactHours() {
        LocalTime startTime = LocalTime.of(19, 0);
        LocalTime endTime = LocalTime.of(23, 0);

        double duration = sessionService.calculateDurationHours(startTime, endTime);

        assertEquals(4.0, duration, 0.01);
    }

    @Test
    @DisplayName("测试时长计算 - 分钟计算")
    void testCalculateDurationHoursWithMinutes() {
        LocalTime startTime = LocalTime.of(20, 15);
        LocalTime endTime = LocalTime.of(21, 45);

        double duration = sessionService.calculateDurationHours(startTime, endTime);

        assertEquals(1.5, duration, 0.01);
    }
}
