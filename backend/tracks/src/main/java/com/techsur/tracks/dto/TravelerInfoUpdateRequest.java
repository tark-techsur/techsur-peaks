package com.techsur.tracks.dto;

import jakarta.validation.constraints.Size;

public record TravelerInfoUpdateRequest(
    @Size(max = 100) String firstName,
    @Size(max = 100) String lastName,
    @Size(max = 150) String jobTitle,
    @Size(max = 150) String location,
    String bio,
    String profileImageUrl
) {}