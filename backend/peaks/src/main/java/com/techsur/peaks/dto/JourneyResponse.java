package com.techsur.peaks.dto;

public record JourneyResponse(
    Long labelId, 
    String label, 
    long completedMissions, 
    int missionGoal,
    int progressPercentage,
    String mastery
) {}
