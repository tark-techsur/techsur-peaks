package com.techsur.peaks.repository;

import com.techsur.peaks.entity.MissionParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MissionParticipantRepository extends JpaRepository<MissionParticipant, MissionParticipant.Key> {
    List<MissionParticipant> findByAssignmentIdOrderByExplorerIdAsc(Long assignmentId);
    Optional<MissionParticipant> findByAssignmentIdAndExplorerId(Long assignmentId, Long explorerId);
}
