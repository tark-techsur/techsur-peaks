package com.techsur.peaks.repository;

import com.techsur.peaks.entity.MarketplacePurchase;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MarketplacePurchaseRepository extends JpaRepository<MarketplacePurchase, Long> {
    @EntityGraph(attributePaths = "item")
    List<MarketplacePurchase> findByExplorerIdOrderByPurchasedAtDesc(Long explorerId);
    @EntityGraph(attributePaths = "item")
    Optional<MarketplacePurchase> findByExplorerIdAndItemId(Long explorerId, Long itemId);
}
