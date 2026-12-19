package com.techsur.peaks.service;

import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;
import com.techsur.peaks.repository.MissionAssignmentRepository;
import com.techsur.peaks.repository.MissionRepository;
import com.techsur.peaks.repository.ExplorerRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MissionAssignmentService {

    private static final String MISSION_UNIQUE_CONSTRAINT = "mission_assignments_mission_id_key";

    private final MissionRepository missionRepository;
    private final ExplorerRepository explorerRepository;
    private final MissionAssignmentRepository assignmentRepository;

    @Transactional
    public MissionAssignment acceptMission(Long missionId, Long explorerId) {
        Mission mission = missionRepository.findWithLockById(missionId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Mission not found with ID: " + missionId));
        Explorer explorer = explorerRepository.findById(explorerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Explorer not found with ID: " + explorerId));

        if (mission.getStatus() != MissionStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mission is not published");
        }
        if (mission.getMissionType() == MissionType.EXPEDITION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expeditions are not available yet");
        }
        if (assignmentRepository.existsByMissionId(missionId)) {
            throw alreadyAssigned(missionId);
        }

        MissionAssignment assignment = new MissionAssignment();
        assignment.setMission(mission);
        assignment.setExplorer(explorer);
        assignment.setStatus(MissionAssignmentStatus.ACTIVE);
        assignment.setAcceptedAt(OffsetDateTime.now());

        try {
            return assignmentRepository.saveAndFlush(assignment);
        } catch (DataIntegrityViolationException ex) {
            if (isMissionUniqueViolation(ex)) {
                throw alreadyAssigned(missionId);
            }
            throw ex;
        }
    }

    @Transactional
    public MissionAssignment completeAssignment(Long assignmentId, Long explorerId) {
        MissionAssignment assignment = assignmentRepository.findWithLockByIdAndExplorerId(assignmentId, explorerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found"));
        if (assignment.getStatus() != MissionAssignmentStatus.ACTIVE && assignment.getStatus() != MissionAssignmentStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active assignments can be completed");
        }
        if (assignment.getMission().getMissionType() == MissionType.EXPEDITION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Use the Expedition completion workflow");
        }
        // Returning an already approved assignment keeps completion retries from awarding twice.
        if (assignment.getStatus() == MissionAssignmentStatus.APPROVED) return assignment;
        Explorer explorer = explorerRepository.findWithLockById(explorerId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
        Mission mission = assignment.getMission();
        explorer.setTotalMiles(Math.addExact(explorer.getTotalMiles(), mission.getMilesReward()));
        explorer.setTicketsBalance(Math.addExact(explorer.getTicketsBalance(), mission.getTicketsReward()));
        assignment.setStatus(MissionAssignmentStatus.APPROVED);
        assignment.setApprovedAt(OffsetDateTime.now());
        return assignment;
    }

    @Transactional(readOnly = true)
    public List<MissionAssignment> getExplorerAssignments(Long explorerId) {
        return getExplorerAssignments(explorerId, null);
    }

    @Transactional
    public void resetAssignment(Long explorerId, Long assignmentId) {
        MissionAssignment assignment = assignmentRepository.findById(assignmentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found"));
        if (!assignment.getExplorer().getId().equals(explorerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found");
        }
        if (assignment.getMission().getMissionType() == MissionType.EXPEDITION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Use the Expedition leave workflow");
        }
        missionRepository.findWithLockById(assignment.getMission().getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mission not found"));
        int deleted = assignmentRepository.deleteByIdAndExplorerIdAndStatus(
            assignmentId, explorerId, MissionAssignmentStatus.ACTIVE);
        if (deleted == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active assignments can be reset");
        }
    }

    @Transactional(readOnly = true)
    public List<MissionAssignment> getExplorerAssignments(Long explorerId, MissionAssignmentStatus status) {
        if (!explorerRepository.existsById(explorerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found with ID: " + explorerId);
        }
        return status == null
            ? assignmentRepository.findByExplorerId(explorerId)
            : assignmentRepository.findByExplorerIdAndStatus(explorerId, status);
    }

    private ResponseStatusException alreadyAssigned(Long missionId) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Mission already has an assignment: " + missionId);
    }

    private boolean isMissionUniqueViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && MISSION_UNIQUE_CONSTRAINT.equals(violation.getConstraintName())
                    && "23505".equals(violation.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
