package com.techsur.peaks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Entity
@Table(name = "marketplace_purchases", uniqueConstraints = @UniqueConstraint(name = "marketplace_purchase_one_per_explorer", columnNames = {"explorer_id", "item_id"}))
@Getter @Setter
public class MarketplacePurchase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "explorer_id", nullable = false) private Explorer explorer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "item_id", nullable = false) private MarketplaceItem item;
    @Column(name = "tickets_paid", nullable = false) private Integer ticketsPaid;
    @Column(name = "purchased_at", nullable = false) private OffsetDateTime purchasedAt;
}
