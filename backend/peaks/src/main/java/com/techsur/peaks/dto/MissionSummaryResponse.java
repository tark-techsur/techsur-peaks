package com.techsur.peaks.dto;

import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.enums.MissionType;

public record MissionSummaryResponse(
    Long id,
    String title,
    MissionDifficulty difficulty,
    MissionType missionType,
    Integer milesReward,
    Integer ticketsReward
) {}
