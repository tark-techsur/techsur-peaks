package com.techsur.peaks.repository;

import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.enums.MissionAssignmentStatus;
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
        "where a.explorer.id = :explorerId and a.status = :status group by l.id")
    List<Object[]> countCompletedByLabel(
        @Param("explorerId") Long explorerId, 
        @Param("status") MissionAssignmentStatus status
    );

    @Modifying
    @Query("delete from MissionAssignment a where a.id = :id and a.explorer.id = :explorerId and a.status = :status")
    int deleteByIdAndExplorerIdAndStatus(
        @Param("id") Long id, 
        @Param("explorerId") Long explorerId,
        @Param("status") MissionAssignmentStatus status
    );

}
