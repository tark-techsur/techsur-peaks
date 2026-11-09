package com.techsur.tracks.dto;

import com.techsur.tracks.enums.TravelerRank;

public record TravelerProgressResponse(
    Long travelerId,
    Integer level,
    TravelerRank rank,
    Integer totalMiles,
    Integer currentLevelMiles,
    Integer nextLevelMiles,
    Double progressPercentage
) {}