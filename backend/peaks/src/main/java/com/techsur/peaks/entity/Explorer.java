package com.techsur.peaks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "explorers")
@Getter
@Setter
public class Explorer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "auth_user_id", unique = true)
    private String authUserId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "job_title")
    private String jobTitle;

    private String location;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    private String bio;

    @Column(name = "total_miles", nullable = false)
    private Integer totalMiles = 0;

    @Column(name = "tickets_balance", nullable = false)
    private Integer ticketsBalance = 0;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "explorer_labels",
        joinColumns = @JoinColumn(name = "explorer_id"),
        inverseJoinColumns = @JoinColumn(name = "label_id")
    )
    private Set<Label> labels = new HashSet<>();

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false)
    private OffsetDateTime updatedAt;

    @PreUpdate
    public void updateTimestamp() {
        updatedAt = OffsetDateTime.now();
    }
}