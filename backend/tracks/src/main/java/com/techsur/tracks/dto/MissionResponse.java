package com.techsur.tracks.dto;

import com.techsur.tracks.enums.MissionDifficulty;
import com.techsur.tracks.enums.MissionStatus;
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
    Integer milesReward,
    Integer ticketsReward,
    MissionStatus status,
    List<String> labels,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}