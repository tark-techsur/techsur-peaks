package com.techsur.tracks.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MissionStatus {

    PUBLISHED("Published"),
    ACTIVE("Active"),
    ARCHIVED("Archived");

    @JsonValue
    private final String displayName;
}