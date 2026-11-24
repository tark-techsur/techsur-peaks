package com.techsur.peaks.controller;

import com.techsur.peaks.dto.ExplorerOnboardingRequest;
import com.techsur.peaks.dto.ExplorerResponse;
import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.ExplorerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class CurrentExplorerController {

    private final CurrentExplorer current;
    private final ExplorerService service;
    
    @GetMapping
    public ExplorerResponse me() {
        return service.getExplorerById(current.get().getId());
    }

    @PostMapping
    public ExplorerResponse create(@Valid @RequestBody ExplorerOnboardingRequest request) {
        return service.createForAuthUser(current.subject(), request);
    }
}
