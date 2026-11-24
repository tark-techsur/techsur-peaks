package com.techsur.peaks.controller;

import com.techsur.peaks.dto.JourneyResponse;
import com.techsur.peaks.security.CurrentExplorer;
import com.techsur.peaks.service.JourneyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/me/journeys")
@RequiredArgsConstructor
public class JourneyController {
    
    private final CurrentExplorer current;
    private final JourneyService journeys;

    @GetMapping
    public List<JourneyResponse> getJourneys() {
        return journeys.journeys(current.get().getId());
    }
}
