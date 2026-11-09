package com.techsur.tracks.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
    "ticketsBalance",
    "labels",
    "createdAt",
    "updatedAt"
})
public record TravelerResponse(
    Long id,
    String firstName,
    String lastName,
    String jobTitle,
    String location,
    String profileImageUrl,
    String bio,
    Integer totalMiles,
    Integer ticketsBalance,
    List<String> labels,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {}