package com.techsur.peaks.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum MissionType {

    SOLO("Solo"),
    EXPEDITION("Expedition");

    @JsonValue
    private final String displayName;
}