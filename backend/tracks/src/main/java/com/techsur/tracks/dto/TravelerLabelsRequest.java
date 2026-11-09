package com.techsur.tracks.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record TravelerLabelsRequest(
    @NotNull Set<Long> labelIds
) {}