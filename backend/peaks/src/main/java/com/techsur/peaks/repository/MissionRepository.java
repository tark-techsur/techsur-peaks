package com.techsur.peaks.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;

import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;

// Spring Data JPA dynamically build SQL queries from multiple filtering 
// conditions without creating a repository method for every combination.
public interface MissionRepository extends
        JpaRepository<Mission, Long>,
        JpaSpecificationExecutor<Mission> {

    List<Mission> findByStatus(MissionStatus status);

    List<Mission> findByStatusAndMissionTypeOrderByIdAsc(MissionStatus status, MissionType missionType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Mission m where m.id = :id")
    Optional<Mission> findByIdForUpdate(@Param("id") Long id);
}
