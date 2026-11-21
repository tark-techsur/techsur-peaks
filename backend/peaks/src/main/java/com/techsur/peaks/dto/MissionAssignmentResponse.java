package com.techsur.peaks.dto;

import com.techsur.peaks.enums.MissionAssignmentStatus;
import java.time.OffsetDateTime;

public record MissionAssignmentResponse(
    Long id,
    Long explorerId,
    MissionAssignmentStatus status,
    OffsetDateTime acceptedAt,
    OffsetDateTime approvedAt,
    MissionSummaryResponse mission
) {}
