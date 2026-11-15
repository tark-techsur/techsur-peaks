package com.techsur.peaks.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MissionAssignmentRequest(@NotNull @Positive Long explorerId) {}
