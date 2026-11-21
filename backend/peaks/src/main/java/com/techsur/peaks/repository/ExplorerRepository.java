package com.techsur.peaks.repository;

import com.techsur.peaks.entity.Explorer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExplorerRepository
        extends JpaRepository<Explorer, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Explorer e where e.id = :id")
    Optional<Explorer> findByIdForUpdate(@Param("id") Long id);

    Optional<Explorer> findByAuthUserId(String authUserId);
}