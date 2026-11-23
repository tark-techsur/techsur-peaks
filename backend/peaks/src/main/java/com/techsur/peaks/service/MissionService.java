package com.techsur.peaks.service;

import com.techsur.peaks.dto.MissionResponse;
import com.techsur.peaks.entity.Label;
import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.repository.MissionRepository;
import com.techsur.peaks.specification.MissionSpecification;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionService {

    private final MissionRepository missionRepository;

    // get Mission by id
    @Transactional(readOnly = true)
    public MissionResponse getMissionById(Long id) {
        Mission mission = missionRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Mission not found with ID: " + id
            ));

        return toMissionResponse(mission);
}

    // gets all Published Missions
    @Transactional(readOnly = true)
    public List<MissionResponse> getPublishedMissions() {
        return missionRepository
            .findByStatus(MissionStatus.PUBLISHED)
            .stream()
            .map(mission -> new MissionResponse(
                mission.getId(),
                mission.getTitle(),
                mission.getDescription(),
                mission.getDifficulty(),
                mission.getMissionType(),
                mission.getMilesReward(),
                mission.getTicketsReward(),
                mission.getStatus(),
                mission.getLabels()
                    .stream()
                    .map(Label::getName)
                    .sorted()
                    .toList(),
                mission.getCreatedAt(),
                mission.getUpdatedAt()
            ))
            .toList();
    }

    // maps a Mission to MissionResponse
    private MissionResponse toMissionResponse(Mission mission) {
        return new MissionResponse(
            mission.getId(),
            mission.getTitle(),
            mission.getDescription(),
            mission.getDifficulty(),
            mission.getMissionType(),
            mission.getMilesReward(),
            mission.getTicketsReward(),
            mission.getStatus(),
            mission.getLabels()
                .stream()
                .map(Label::getName)
                .sorted()
                .toList(),
            mission.getCreatedAt(),
            mission.getUpdatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<MissionResponse> searchMissions(
            String search,
            MissionDifficulty difficulty,
            List<String> labels, Long explorerId) {

        Specification<Mission> spec =
            MissionSpecification.hasStatus(MissionStatus.PUBLISHED)
                .and(MissionSpecification.availableOrOwnedActive(explorerId));

        if (search != null && !search.isBlank()) {
            spec = spec.and(MissionSpecification.containsText(search));
        }

        if (difficulty != null) {
            spec = spec.and(MissionSpecification.hasDifficulty(difficulty));
        }

        if (labels != null && !labels.isEmpty()) {
            spec = spec.and(MissionSpecification.hasAnyLabel(labels));
        }

        return missionRepository
            .findAll(spec, Sort.by(Sort.Direction.ASC, "id"))
            .stream()
            .map(this::toMissionResponse)
            .toList();
    }
}
