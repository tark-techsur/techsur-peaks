package com.techsur.tracks.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TravelerRank {

    ROOKIE("Rookie", 1),
    ADVENTURER("Adventurer", 5),
    EXPLORER("Explorer", 10),
    PATHFINDER("Pathfinder", 15),
    TRAILBLAZER("Trailblazer", 20),
    LEGEND("Legend", 25);

    @JsonValue
    private final String displayName;

    private final int requiredLevel;

    public static TravelerRank fromLevel(int level) {

        TravelerRank rank = ROOKIE;

        for (TravelerRank value : values()) {
            if (level >= value.getRequiredLevel()) {
                rank = value;
            }
        }

        return rank;
    }
}