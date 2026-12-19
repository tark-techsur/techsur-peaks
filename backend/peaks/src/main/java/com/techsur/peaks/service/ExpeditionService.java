package com.techsur.peaks.service;

import com.techsur.peaks.entity.Explorer;
import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.entity.MissionParticipant;
import com.techsur.peaks.entity.MissionReward;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;
import com.techsur.peaks.repository.ExplorerRepository;
import com.techsur.peaks.repository.MissionAssignmentRepository;
import com.techsur.peaks.repository.MissionParticipantRepository;
import com.techsur.peaks.repository.MissionRepository;
import com.techsur.peaks.repository.MissionRewardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpeditionService {
    
    private final MissionRepository missions;
    private final MissionAssignmentRepository assignments;
    private final MissionParticipantRepository participants;
    private final ExplorerRepository explorers;
    private final MissionRewardRepository rewards;

    public record Participant(long explorerId, String name, boolean confirmed, String comment) {}
    public record Expedition(long missionId, String title, int milesReward, int ticketsReward,
                             Long assignmentId, String status, List<Participant> participants) {}
    public record Board(boolean eligible, List<Expedition> expeditions) {}

    @Transactional(readOnly = true)
    public Board board(long explorerId) {
        boolean eligible = isEligible(explorerId);
        List<Expedition> result = missions.findByStatusAndMissionTypeOrderByIdAsc(MissionStatus.PUBLISHED, MissionType.EXPEDITION)
            .stream().map(mission -> {
                MissionAssignment assignment = assignments.findByMissionId(mission.getId()).orElse(null);
                List<Participant> team = assignment == null ? List.of() : team(assignment.getId()).stream()
                    .map(participant -> {
                        Explorer explorer = explorers.findById(participant.getExplorerId()).orElseThrow();
                        return new Participant(explorer.getId(), explorer.getFirstName() + " " + explorer.getLastName(),
                            participant.getConfirmedAt() != null, participant.getCompletionComment());
                    }).toList();
                return new Expedition(mission.getId(), mission.getTitle(), mission.getMilesReward(), mission.getTicketsReward(),
                    assignment == null ? null : assignment.getId(), assignment == null ? null : assignment.getStatus().name(), team);
            }).toList();
        return new Board(eligible, result);
    }

    private boolean isEligible(long explorerId) {
        return assignments.existsByExplorerIdAndStatusAndMissionMissionType(explorerId, MissionAssignmentStatus.APPROVED, MissionType.SOLO);
    }

    private List<MissionParticipant> team(long assignmentId) {
        return participants.findByAssignmentIdOrderByExplorerIdAsc(assignmentId);
    }

    // All membership and completion changes lock the same mission first.
    private Mission lockMission(long missionId) {
        Mission mission = missions.findWithLockById(missionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedition not found"));
        if (mission.getMissionType() != MissionType.EXPEDITION || mission.getStatus() != MissionStatus.PUBLISHED) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedition not found");
        }
        return mission;
    }

    private MissionAssignment activeAssignment(long missionId, long explorerId) {
        MissionAssignment assignment = assignments.findByMissionId(missionId)
            .filter(item -> item.getStatus() == MissionAssignmentStatus.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active Expedition not found"));
        if (participants.findByAssignmentIdAndExplorerId(assignment.getId(), explorerId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Active Expedition not found");
        }
        return assignment;
    }

    @Transactional
    public void join(long missionId, long explorerId) {
        Mission mission = lockMission(missionId);
        if (!isEligible(explorerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Complete at least 1 Solo Mission before joining an Expedition");
        }
        MissionAssignment assignment = assignments.findByMissionId(missionId).orElse(null);
        if (assignment == null) {
            // The first participant creates the assignment shared by the entire Expedition.
            Explorer explorer = explorers.findById(explorerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
            assignment = new MissionAssignment();
            assignment.setMission(mission);
            assignment.setExplorer(explorer);
            assignment.setStatus(MissionAssignmentStatus.ACTIVE);
            assignment.setAcceptedAt(OffsetDateTime.now());
            assignment = assignments.saveAndFlush(assignment);
        }
        if (assignment.getStatus() != MissionAssignmentStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expedition is completed");
        }
        List<MissionParticipant> team = team(assignment.getId());
        if (team.stream().anyMatch(p -> p.getExplorerId().equals(explorerId))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already joined");
        }
        // Keep the team fixed once anyone has confirmed their work.
        if (team.size() >= 4 || team.stream().anyMatch(p -> p.getConfirmedAt() != null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expedition is closed to new participants");
        }
        MissionParticipant participant = new MissionParticipant();
        participant.setAssignmentId(assignment.getId());
        participant.setExplorerId(explorerId);
        participant.setJoinedAt(OffsetDateTime.now());
        participants.save(participant);
    }

    @Transactional
    public void leave(long missionId, long explorerId) {
        lockMission(missionId);
        MissionAssignment assignment = activeAssignment(missionId, explorerId);
        List<MissionParticipant> team = team(assignment.getId());
        if (team.stream().anyMatch(p -> p.getConfirmedAt() != null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Membership is locked after confirmation begins");
        }
        MissionParticipant member = team.stream().filter(p -> p.getExplorerId().equals(explorerId)).findFirst().orElseThrow();
        participants.delete(member);
        // An empty team releases the Mission so another group can start it.
        if (team.size() == 1) {
            participants.flush();
            assignments.delete(assignment);
        }
    }

    @Transactional
    public void confirm(long missionId, long explorerId, String comment) {
        if (comment == null || comment.isBlank() || comment.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A comment of up to 2000 characters is required");
        }
        lockMission(missionId);
        MissionAssignment assignment = activeAssignment(missionId, explorerId);
        List<MissionParticipant> team = team(assignment.getId());
        if (team.size() < 2) throw new ResponseStatusException(HttpStatus.CONFLICT, "At least two participants are required");
        MissionParticipant member = team.stream().filter(p -> p.getExplorerId().equals(explorerId)).findFirst().orElseThrow();
        if (member.getConfirmedAt() != null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Already confirmed");
        member.setConfirmedAt(OffsetDateTime.now());
        member.setCompletionComment(comment.trim());
    }

    @Transactional
    public void complete(long missionId, long explorerId) {
        Mission mission = lockMission(missionId);
        MissionAssignment assignment = assignments.findByMissionId(missionId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedition not found"));
        List<MissionParticipant> team = team(assignment.getId());
        if (team.stream().noneMatch(p -> p.getExplorerId().equals(explorerId))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedition not found");
        }
        if (assignment.getStatus() == MissionAssignmentStatus.APPROVED) return;
        if (assignment.getStatus() != MissionAssignmentStatus.ACTIVE || team.size() < 2 || team.stream().anyMatch(p -> p.getConfirmedAt() == null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "All participants must confirm before completion");
        }
        // Award each participant the full reward and record it in the same transaction.
        for (MissionParticipant participant : team) {
            Explorer explorer = explorers.findWithLockById(participant.getExplorerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Explorer not found"));
            MissionReward reward = new MissionReward();
            reward.setAssignmentId(assignment.getId());
            reward.setExplorerId(explorer.getId());
            reward.setMilesAwarded(mission.getMilesReward());
            reward.setTicketsAwarded(mission.getTicketsReward());
            reward.setAwardedAt(OffsetDateTime.now());
            rewards.save(reward);
            explorer.setTotalMiles(Math.addExact(explorer.getTotalMiles(), mission.getMilesReward()));
            explorer.setTicketsBalance(Math.addExact(explorer.getTicketsBalance(), mission.getTicketsReward()));
        }
        assignment.setStatus(MissionAssignmentStatus.APPROVED);
        assignment.setApprovedAt(OffsetDateTime.now());
    }
}
