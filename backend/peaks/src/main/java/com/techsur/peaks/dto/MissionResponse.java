package com.techsur.peaks.dto;

import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.OffsetDateTime;
import java.util.List;

@JsonPropertyOrder({
    "id",
    "title",
    "description",
    "difficulty",
    "milesReward",
    "ticketsReward",
    "status",
    "labels",
    "createdAt",
    "updatedAt"
})
public record MissionResponse(
    Long id,
    String title,
    String description,
    MissionDifficulty difficulty,
    MissionType missionType,
    Integer milesReward,
    Integer ticketsReward,
    MissionStatus status,
    List<String> labels,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}
