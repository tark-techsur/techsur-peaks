package com.techsur.peaks.repository;

import com.techsur.peaks.entity.FeaturedJourneyMastery;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FeaturedJourneyMasteryRepository extends JpaRepository<FeaturedJourneyMastery, Long> {
    @EntityGraph(attributePaths = {"explorer", "label"})
    List<FeaturedJourneyMastery> findAllByOrderByExplorerIdAscPositionAsc();

    @Modifying
    @Query("delete from FeaturedJourneyMastery f where f.explorer.id = :explorerId")
    void deleteForExplorer(@Param("explorerId") Long explorerId);
}
