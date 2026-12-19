package com.techsur.peaks.service;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.entity.FeaturedJourneyMastery;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.repository.ExplorerRepository;
import com.techsur.peaks.repository.FeaturedJourneyMasteryRepository;
import com.techsur.peaks.repository.LabelRepository;
import com.techsur.peaks.repository.MissionAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeaturedJourneyMasteryService {
    private final FeaturedJourneyMasteryRepository featured;
    private final ExplorerRepository explorers;
    private final LabelRepository labels;
    private final MissionAssignmentRepository assignments;

    public record FeaturedMastery(long explorerId, long labelId, String label, String mastery) {}
    private record ExplorerLabel(long explorerId, long labelId) {}

    @Transactional(readOnly = true)
    public List<FeaturedMastery> list() {
        List<FeaturedJourneyMastery> selections = featured.findAllByOrderByExplorerIdAscPositionAsc();
        if (selections.isEmpty()) return List.of();
        // Recalculate the displayed tier so a featured badge upgrades with Journey progress.
        Map<ExplorerLabel, Long> counts = new HashMap<>();
        addCounts(counts, assignments.countSoloCompletedByExplorerAndLabel(MissionAssignmentStatus.APPROVED));
        addCounts(counts, assignments.countExpeditionCompletedByExplorerAndLabel(MissionAssignmentStatus.APPROVED));
        return selections.stream().map(selection -> {
            long explorerId = selection.getExplorer().getId();
            long labelId = selection.getLabel().getId();
            String mastery = JourneyService.mastery(counts.getOrDefault(new ExplorerLabel(explorerId, labelId), 0L));
            return new FeaturedMastery(explorerId, labelId, selection.getLabel().getName(), mastery);
        }).filter(item -> !item.mastery().equals("Unranked")).toList();
    }

    private void addCounts(Map<ExplorerLabel, Long> counts, List<Object[]> rows) {
        for (Object[] row : rows) {
            counts.merge(new ExplorerLabel((Long) row[0], (Long) row[1]), ((Number) row[2]).longValue(), Long::sum);
        }
    }

    @Transactional
    public void save(long explorerId, List<Long> labelIds) {
        if (labelIds == null || labelIds.size() > 3 || labelIds.stream().anyMatch(id -> id == null || id <= 0)
                || new HashSet<>(labelIds).size() != labelIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select up to three different Journeys");
        }
        Explorer explorer = explorers.findWithLockById(explorerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
        Map<Long, Long> completed = assignments.countCompletedByLabel(explorerId, MissionAssignmentStatus.APPROVED).stream()
            .collect(Collectors.toMap(row -> (Long) row[0], row -> ((Number) row[1]).longValue()));
        if (labelIds.stream().anyMatch(id -> completed.getOrDefault(id, 0L) < 2)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only Journeys with Bronze mastery or higher can be displayed");
        }
        var labelMap = labels.findAllById(labelIds).stream().collect(Collectors.toMap(label -> label.getId(), Function.identity()));
        if (labelMap.size() != labelIds.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Journey not found");
        featured.deleteForExplorer(explorerId);
        for (int i = 0; i < labelIds.size(); i++) {
            FeaturedJourneyMastery selection = new FeaturedJourneyMastery();
            selection.setExplorer(explorer);
            selection.setLabel(labelMap.get(labelIds.get(i)));
            selection.setPosition(i);
            featured.save(selection);
        }
        featured.flush();
    }
}
