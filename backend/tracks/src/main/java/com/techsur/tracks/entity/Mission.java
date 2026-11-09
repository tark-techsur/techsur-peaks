
package com.techsur.tracks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.techsur.tracks.enums.MissionDifficulty;
import com.techsur.tracks.enums.MissionStatus;

@Entity
@Table(name = "missions")
@Getter
@Setter
@JsonPropertyOrder({
    "id",
    "title",
    "description",
    "difficulty",
    "milesReward",
    "ticketsReward",
    "status",
    "createdAt",
    "updatedAt"
})
@NoArgsConstructor
public class Mission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MissionDifficulty difficulty;

    @Column(name = "miles_reward", nullable = false)
    private Integer milesReward;

    @Column(name = "tickets_reward", nullable = false)
    private Integer ticketsReward;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MissionStatus status;

    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false,
            insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "mission_labels",
        joinColumns = @JoinColumn(name = "mission_id"),
        inverseJoinColumns = @JoinColumn(name = "label_id")
    )
    private Set<Label> labels = new HashSet<>();

}
