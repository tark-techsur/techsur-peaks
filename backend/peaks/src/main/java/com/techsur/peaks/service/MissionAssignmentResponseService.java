package com.techsur.peaks.service;

import com.techsur.peaks.dto.MissionAssignmentResponse;
import com.techsur.peaks.dto.MissionSummaryResponse;
import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionAssignmentResponseService {
    private final MissionAssignmentService assignmentService;

    public void resetAssignment(Long explorerId, Long assignmentId) {
        assignmentService.resetAssignment(explorerId, assignmentId);
    }

    @Transactional
    public MissionAssignmentResponse acceptMission(Long missionId, Long explorerId) {
        return toResponse(assignmentService.acceptMission(missionId, explorerId));
    }

    @Transactional
    public MissionAssignmentResponse completeAssignment(Long assignmentId, Long explorerId) {
        return toResponse(assignmentService.completeAssignment(assignmentId, explorerId));
    }

    @Transactional(readOnly = true)
    public List<MissionAssignmentResponse> getExplorerAssignments(Long explorerId, MissionAssignmentStatus status) {
        return assignmentService.getExplorerAssignments(explorerId, status).stream()
            .map(this::toResponse)
            .toList();
    }

    private MissionAssignmentResponse toResponse(MissionAssignment assignment) {
        Mission mission = assignment.getMission();
        return new MissionAssignmentResponse(
            assignment.getId(), assignment.getExplorer().getId(), assignment.getStatus(), assignment.getAcceptedAt(), assignment.getApprovedAt(),
            new MissionSummaryResponse(mission.getId(), mission.getTitle(), mission.getDifficulty(), mission.getMissionType(),
                mission.getMilesReward(), mission.getTicketsReward())
        );
    }
}
