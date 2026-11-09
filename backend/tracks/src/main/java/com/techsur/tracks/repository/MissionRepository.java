package com.techsur.tracks.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.techsur.tracks.entity.Mission;
import com.techsur.tracks.enums.MissionStatus;

// Spring Data JPA dynamically build SQL queries from multiple filtering 
// conditions without creating a repository method for every combination.
public interface MissionRepository extends
        JpaRepository<Mission, Long>,
        JpaSpecificationExecutor<Mission> {

    List<Mission> findByStatus(MissionStatus status);
}