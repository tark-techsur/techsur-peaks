package com.techsur.peaks.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.techsur.peaks.enums.ExplorerRank;
import java.time.OffsetDateTime;
import java.util.List;

@JsonPropertyOrder({
    "id",
    "firstName",
    "lastName",
    "jobTitle",
    "location",
    "profileImageUrl",
    "bio",
    "totalMiles",
    "rank",
    "ticketsBalance",
    "labels",
    "createdAt",
    "updatedAt"
})
public record ExplorerResponse(
    Long id,
    String firstName,
    String lastName,
    String jobTitle,
    String location,
    String profileImageUrl,
    String bio,
    Integer totalMiles,
    ExplorerRank rank,
    Integer ticketsBalance,
    List<String> labels,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}