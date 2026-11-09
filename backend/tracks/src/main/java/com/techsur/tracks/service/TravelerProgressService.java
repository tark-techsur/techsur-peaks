package com.techsur.tracks.service;

import com.techsur.tracks.dto.TravelerProgressResponse;
import com.techsur.tracks.entity.Traveler;
import com.techsur.tracks.enums.TravelerRank;
import com.techsur.tracks.repository.TravelerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TravelerProgressService {

    private static final int MAX_LEVEL = 30;
    private static final int MILES_PER_LEVEL = 500;

    private final TravelerRepository travelerRepository;

    @Transactional(readOnly = true)
    public TravelerProgressResponse getTravelerProgress(Long travelerId) {

        Traveler traveler = travelerRepository.findById(travelerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Traveler not found with ID: " + travelerId
            ));

        int totalMiles = traveler.getTotalMiles();

        // calculate current level
        int level = calculateLevel(totalMiles);

        // determine rank from enum
        TravelerRank rank = TravelerRank.fromLevel(level);

        // miles required to reach current level
        int currentLevelMiles = milesRequiredForLevel(level);

        // miles required to reach next level
        Integer nextLevelMiles = level == MAX_LEVEL
            ? null
            : milesRequiredForLevel(level + 1);

        // calculate progress percentage
        double progressPercentage = level == MAX_LEVEL
            ? 100.0
            : ((double) (totalMiles - currentLevelMiles)
                / (nextLevelMiles - currentLevelMiles)) * 100.0;

        return new TravelerProgressResponse(
            travelerId,
            level,
            rank,
            totalMiles,
            currentLevelMiles,
            nextLevelMiles,
            progressPercentage
        );
    }

    private int calculateLevel(int totalMiles) {
        return Math.min(
            MAX_LEVEL,
            (totalMiles / MILES_PER_LEVEL) + 1
        );
    }

    private int milesRequiredForLevel(int level) {
        return (level - 1) * MILES_PER_LEVEL;
    }
}