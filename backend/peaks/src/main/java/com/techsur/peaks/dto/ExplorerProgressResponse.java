package com.techsur.peaks.dto;

import com.techsur.peaks.enums.ExplorerRank;

public record ExplorerProgressResponse(
    Long explorerId,
    Integer level,
    ExplorerRank rank,
    Integer totalMiles,
    Integer currentLevelMiles,
    Integer nextLevelMiles,
    Double progressPercentage
) {}