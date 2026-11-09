package com.techsur.tracks.controller;

import com.techsur.tracks.dto.TravelerInfoUpdateRequest;
import com.techsur.tracks.dto.TravelerLabelsRequest;
import com.techsur.tracks.dto.TravelerProgressResponse;
import com.techsur.tracks.dto.TravelerResponse;
import com.techsur.tracks.service.TravelerProgressService;
import com.techsur.tracks.service.TravelerService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travelers")
@RequiredArgsConstructor
public class TravelerController {

    private final TravelerService travelerService;
    private final TravelerProgressService travelerProgressService;

    @GetMapping
    public List<TravelerResponse> getAllTravelers() {
        return travelerService.getAllTravelers();
    }

    @GetMapping("/{id}")
    public TravelerResponse getTravelerById(
            @PathVariable Long id) {

        return travelerService.getTravelerById(id);
    }

    @PatchMapping("/{id}")
    public TravelerResponse updateTraveler(
            @PathVariable Long id,
            @Valid @RequestBody TravelerInfoUpdateRequest request) {

        return travelerService.updateTraveler(id, request);
    }

    @PostMapping("/{id}/labels")
    public TravelerResponse updateTravelerLabels(
            @PathVariable Long id,
            @Valid @RequestBody TravelerLabelsRequest request) {

        return travelerService.updateTravelerLabels(
            id,
            request.labelIds()
        );
    }

    @GetMapping("/{id}/progress")
    public TravelerProgressResponse getTravelerProgress(
            @PathVariable Long id) {

        return travelerProgressService.getTravelerProgress(id);
    }
    
}