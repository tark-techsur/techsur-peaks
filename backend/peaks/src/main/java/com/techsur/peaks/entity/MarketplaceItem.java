package com.techsur.peaks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "marketplace_items")
@Getter @Setter
public class MarketplaceItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150) private String name;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(name = "ticket_price", nullable = false) private Integer ticketPrice;
    @Column(name = "image_url", columnDefinition = "TEXT") private String imageUrl;
    @Column(nullable = false) private boolean active = true;
}
