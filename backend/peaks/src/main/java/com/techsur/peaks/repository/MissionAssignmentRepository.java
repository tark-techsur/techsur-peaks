package com.techsur.peaks.repository;

import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.enums.MissionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MissionAssignmentRepository extends JpaRepository<MissionAssignment, Long> {

    Optional<MissionAssignment> findByMissionId(Long missionId);

    boolean existsByMissionId(Long missionId);

    boolean existsByExplorerIdAndStatusAndMissionMissionType(Long explorerId, MissionAssignmentStatus status, MissionType missionType);
    
    @EntityGraph(attributePaths = {"mission", "explorer"})
    List<MissionAssignment> findByExplorerId(Long explorerId);

    @EntityGraph(attributePaths = {"mission", "explorer"})
    List<MissionAssignment> findByExplorerIdAndStatus(Long explorerId, MissionAssignmentStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from MissionAssignment a where a.id = :id and a.explorer.id = :explorerId")
    Optional<MissionAssignment> findOwnedForUpdate(
        @Param("id") Long id, 
        @Param("explorerId") Long explorerId
    );

    @Query("select l.id, count(distinct a.mission.id) from MissionAssignment a join a.mission.labels l " +
        "where a.status = :status and ((a.mission.missionType = com.techsur.peaks.enums.MissionType.SOLO and a.explorer.id = :explorerId) or exists " +
        "(select p.assignmentId from MissionParticipant p where p.assignmentId = a.id and p.explorerId = :explorerId)) group by l.id")
    List<Object[]> countCompletedByLabel(
        @Param("explorerId") Long explorerId, 
        @Param("status") MissionAssignmentStatus status
    );

    @Query("select a.explorer.id, l.id, count(distinct a.mission.id) from MissionAssignment a join a.mission.labels l " +
        "where a.status = :status and a.mission.missionType = com.techsur.peaks.enums.MissionType.SOLO group by a.explorer.id, l.id")
    List<Object[]> countSoloCompletedByExplorerAndLabel(@Param("status") MissionAssignmentStatus status);

    @Query("select p.explorerId, l.id, count(distinct a.mission.id) from MissionParticipant p " +
        "join MissionAssignment a on a.id = p.assignmentId join a.mission.labels l " +
        "where a.status = :status and a.mission.missionType = com.techsur.peaks.enums.MissionType.EXPEDITION group by p.explorerId, l.id")
    List<Object[]> countExpeditionCompletedByExplorerAndLabel(@Param("status") MissionAssignmentStatus status);

    @Modifying
    @Query("delete from MissionAssignment a where a.id = :id and a.explorer.id = :explorerId and a.status = :status")
    int deleteByIdAndExplorerIdAndStatus(
        @Param("id") Long id, 
        @Param("explorerId") Long explorerId,
        @Param("status") MissionAssignmentStatus status
    );

}
