package com.zqastro.service.util;

import com.zqastro.common.exception.BusinessException;
import org.springframework.stereotype.Component;

@Component
public class MeteorZhrCalculator {

    private static final double DEFAULT_LIMIT_MAG = 6.5;
    private static final double DEFAULT_POPULATION_INDEX = 2.0;

    public double calculateZhr(int count, double observationHours, double radiantAltitudeDegrees) {
        return calculateZhr(count, observationHours, radiantAltitudeDegrees, DEFAULT_LIMIT_MAG, DEFAULT_POPULATION_INDEX);
    }

    public double calculateZhr(int count, double observationHours, 
                                double radiantAltitudeDegrees, 
                                double limitingMagnitude,
                                double populationIndex) {
        if (count < 0) {
            throw new BusinessException("流星计数不能为负数");
        }
        if (observationHours <= 0) {
            throw new BusinessException("观测时长必须大于0");
        }

        double countRate = count / observationHours;

        double sinH = Math.sin(Math.toRadians(radiantAltitudeDegrees));
        if (sinH <= 0) {
            return 0;
        }
        double altitudeCorrection = 1.0 / sinH;

        double magnitudeCorrection = Math.pow(populationIndex, 6.5 - limitingMagnitude);

        return countRate * altitudeCorrection * magnitudeCorrection;
    }

    public double calculateCorrectedCount(int rawCount, double observationHours, 
                                           double radiantAltitudeDegrees) {
        return calculateCorrectedCount(rawCount, observationHours, radiantAltitudeDegrees, 
                DEFAULT_LIMIT_MAG, DEFAULT_POPULATION_INDEX);
    }

    public double calculateCorrectedCount(int rawCount, double observationHours,
                                           double radiantAltitudeDegrees,
                                           double limitingMagnitude,
                                           double populationIndex) {
        if (rawCount < 0) {
            throw new BusinessException("流星计数不能为负数");
        }

        double sinH = Math.sin(Math.toRadians(radiantAltitudeDegrees));
        if (sinH <= 0) {
            return 0;
        }
        double altitudeCorrection = 1.0 / sinH;

        double magnitudeCorrection = Math.pow(populationIndex, 6.5 - limitingMagnitude);

        return rawCount * altitudeCorrection * magnitudeCorrection;
    }
}
