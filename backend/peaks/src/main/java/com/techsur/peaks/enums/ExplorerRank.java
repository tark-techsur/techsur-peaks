package com.techsur.peaks.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExplorerRank {

    ROOKIE("Rookie", 1),
    SCOUT("Scout", 5),
    PIONEER("Pioneer", 10),
    PATHFINDER("Pathfinder", 15),
    TRAILBLAZER("Trailblazer", 20),
    LEGEND("Legend", 25);

    @JsonValue
    private final String displayName;

    private final int requiredLevel;

    public static ExplorerRank fromLevel(int level) {

        ExplorerRank rank = ROOKIE;

        for (ExplorerRank value : values()) {
            if (level >= value.getRequiredLevel()) {
                rank = value;
            }
        }

        return rank;
    }
}