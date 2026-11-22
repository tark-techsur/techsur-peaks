package com.techsur.peaks.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JourneyServiceTest {
    @ParameterizedTest
    @CsvSource({"0, Unranked", "1, Unranked", "2, Bronze", "3, Bronze", "4, Silver", "6, Silver", "7, Gold", "9, Gold", "10, Platinum", "11, Platinum"})
    void masteryBoundaries(long completed, String expected) {
        assertEquals(expected, JourneyService.mastery(completed));
    }
}
