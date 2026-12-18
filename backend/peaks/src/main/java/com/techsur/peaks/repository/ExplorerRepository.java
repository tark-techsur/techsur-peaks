package com.techsur.peaks.repository;

import com.techsur.peaks.entity.Explorer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

public interface ExplorerRepository extends JpaRepository<Explorer, Long> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Explorer> findWithLockById(Long id);

    Optional<Explorer> findByAuthUserId(String authUserId);
}
