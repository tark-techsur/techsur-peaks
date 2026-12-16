package com.techsur.peaks.controller;

import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.FeaturedJourneyMasteryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/journey-masteries")
@RequiredArgsConstructor
public class FeaturedJourneyMasteryController {
    private final CurrentExplorer current;
    private final FeaturedJourneyMasteryService service;

    public record SelectionRequest(@NotNull List<Long> labelIds) {}

    @GetMapping
    public List<FeaturedJourneyMasteryService.FeaturedMastery> list() {
        return service.list();
    }

    @PutMapping("/me")
    public void save(@Valid @RequestBody SelectionRequest request) {
        service.save(current.get().getId(), request.labelIds());
    }
}
