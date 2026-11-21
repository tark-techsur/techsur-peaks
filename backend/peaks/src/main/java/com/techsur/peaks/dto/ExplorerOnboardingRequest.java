package com.techsur.peaks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExplorerOnboardingRequest(
    @NotBlank @Size(max = 100) String firstName,
    @NotBlank @Size(max = 100) String lastName,
    @Size(max = 150) String jobTitle,
    @Size(max = 150) String location,
    @Size(max = 2000) String bio
) {}
