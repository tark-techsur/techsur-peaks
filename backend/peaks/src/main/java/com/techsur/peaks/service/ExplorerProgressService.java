package com.techsur.peaks.service;

import com.techsur.peaks.dto.ExplorerProgressResponse;
import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.enums.ExplorerRank;
import com.techsur.peaks.repository.ExplorerRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ExplorerProgressService {

    private static final int MAX_LEVEL = 30;
    private static final int MILES_PER_LEVEL = 500;

    private final ExplorerRepository explorerRepository;

    @Transactional(readOnly = true)
    public ExplorerProgressResponse getExplorerProgress(Long explorerId) {

        Explorer explorer = explorerRepository.findById(explorerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Explorer not found with ID: " + explorerId
            ));

        int totalMiles = explorer.getTotalMiles();

        // calculate current level
        int level = calculateLevel(totalMiles);

        // determine rank from enum
        ExplorerRank rank = ExplorerRank.fromLevel(level);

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

        return new ExplorerProgressResponse(
            explorerId,
            level,
            rank,
            totalMiles,
            currentLevelMiles,
            nextLevelMiles,
            progressPercentage
        );
    }

    public static int calculateLevel(int totalMiles) {
        return Math.min(
            MAX_LEVEL,
            (totalMiles / MILES_PER_LEVEL) + 1
        );
    }

    private int milesRequiredForLevel(int level) {
        return (level - 1) * MILES_PER_LEVEL;
    }
}