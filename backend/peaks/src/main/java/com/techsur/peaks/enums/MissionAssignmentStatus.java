package com.techsur.peaks.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MissionAssignmentStatus {
    ACTIVE("Active"),
    SUBMITTED("Submitted"),
    APPROVED("Approved");

    @JsonValue
    private final String displayName;
}
