
package com.techsur.peaks.controller;

import com.techsur.peaks.dto.MissionResponse;
import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.service.MissionService;
import com.techsur.peaks.security.CurrentExplorer;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/missions")
@RequiredArgsConstructor
public class MissionController {

    private final MissionService missionService;
    private final CurrentExplorer current;

    @GetMapping("/{id}")
    public MissionResponse getMissionById(@PathVariable Long id) {
        return missionService.getMissionById(id);
    }

    @GetMapping
    public List<MissionResponse> getMissions(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false, name = "label") List<String> labels) {

        MissionDifficulty parsedDifficulty = null;

        if (difficulty != null && !difficulty.isBlank()) {
            try {
                parsedDifficulty = MissionDifficulty.valueOf(
                    difficulty.trim().toUpperCase(Locale.ROOT)
                );
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid difficulty: " + difficulty
                );
            }
        }

        return missionService.searchMissions(
        search, parsedDifficulty, labels, current.get().getId()
        );
    }

}
