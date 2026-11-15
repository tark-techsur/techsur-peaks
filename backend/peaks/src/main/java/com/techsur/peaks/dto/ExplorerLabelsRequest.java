package com.techsur.peaks.dto;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record ExplorerLabelsRequest(
    @NotNull Set<Long> labelIds
) {}