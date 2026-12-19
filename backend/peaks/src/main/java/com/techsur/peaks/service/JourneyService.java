package com.techsur.peaks.service;

import com.techsur.peaks.dto.JourneyResponse;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.repository.LabelRepository;
import com.techsur.peaks.repository.MissionAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JourneyService {
    private static final int GOAL = 10;
    private final LabelRepository labels;
    private final MissionAssignmentRepository assignments;

    @Transactional(readOnly = true)
    public List<JourneyResponse> journeys(Long explorerId) {
        // Journey progress comes from completed Missions grouped by their labels.
        Map<Long, Long> counts = assignments.countCompletedByLabel(explorerId, MissionAssignmentStatus.APPROVED)
            .stream().collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
        return labels.findAll().stream().sorted(Comparator.comparing(label -> label.getName().toLowerCase(java.util.Locale.ROOT)))
            .map(label -> {
                long count = counts.getOrDefault(label.getId(), 0L);
                return new JourneyResponse(
                    label.getId(), 
                    label.getName(), 
                    count, 
                    GOAL,
                    (int) (Math.min(count, GOAL) * 100 / GOAL), 
                    mastery(count)
                );
            }).toList();
    }

    static String mastery(long count) {
        if (count >= 10) return "Platinum";
        if (count >= 7) return "Gold";
        if (count >= 4) return "Silver";
        if (count >= 2) return "Bronze";
        return "Unranked";
    }
}
