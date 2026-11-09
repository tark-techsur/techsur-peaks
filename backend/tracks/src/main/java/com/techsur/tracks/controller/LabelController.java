package com.techsur.tracks.controller;

import com.techsur.tracks.dto.LabelResponse;
import com.techsur.tracks.service.LabelService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/labels")
@RequiredArgsConstructor
public class LabelController {

    private final LabelService labelService;

    @GetMapping
    public List<LabelResponse> getAllLabels() {
        return labelService.getAllLabels();
    }
}