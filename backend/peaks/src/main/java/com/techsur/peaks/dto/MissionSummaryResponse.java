package com.techsur.peaks.dto;

import com.techsur.peaks.enums.MissionDifficulty;

public record MissionSummaryResponse(
    Long id,
    String title,
    MissionDifficulty difficulty,
    Integer milesReward,
    Integer ticketsReward
) {}
