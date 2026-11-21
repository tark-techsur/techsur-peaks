package com.techsur.peaks.controller;

import com.techsur.peaks.dto.ExplorerInfoUpdateRequest;
import com.techsur.peaks.dto.ExplorerLabelsRequest;
import com.techsur.peaks.dto.ExplorerProgressResponse;
import com.techsur.peaks.dto.ExplorerResponse;
import com.techsur.peaks.service.ExplorerProgressService;
import com.techsur.peaks.service.ExplorerService;
import com.techsur.peaks.security.CurrentExplorer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/explorers")
@RequiredArgsConstructor
public class ExplorerController {

    private final ExplorerService explorerService;
    private final ExplorerProgressService explorerProgressService;
    private final CurrentExplorer current;

    @GetMapping
    public List<ExplorerResponse> getAllExplorers() {
        return explorerService.getAllExplorers();
    }

    @GetMapping("/{id}")
    public ExplorerResponse getExplorerById(
            @PathVariable Long id) {

        return explorerService.getExplorerById(id);
    }

    @PatchMapping("/{id}")
    public ExplorerResponse updateExplorer(
            @PathVariable Long id,
            @Valid @RequestBody ExplorerInfoUpdateRequest request) {

        current.requireOwner(id);
        return explorerService.updateExplorer(id, request);
    }

    @PostMapping("/{id}/labels")
    public ExplorerResponse updateExplorerLabels(
            @PathVariable Long id,
            @Valid @RequestBody ExplorerLabelsRequest request) {

        current.requireOwner(id);
        return explorerService.updateExplorerLabels(
            id,
            request.labelIds()
        );
    }

    @GetMapping("/{id}/progress")
    public ExplorerProgressResponse getExplorerProgress(
            @PathVariable Long id) {

        current.requireOwner(id);
        return explorerProgressService.getExplorerProgress(id);
    }
    
}