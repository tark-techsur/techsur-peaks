package com.techsur.peaks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Entity
@Table(name = "mission_rewards")
@IdClass(MissionParticipant.Key.class)
@Getter @Setter
public class MissionReward {
    @Id @Column(name = "assignment_id") private Long assignmentId;
    @Id @Column(name = "explorer_id") private Long explorerId;
    @Column(name = "miles_awarded", nullable = false) private Integer milesAwarded;
    @Column(name = "tickets_awarded", nullable = false) private Integer ticketsAwarded;
    @Column(name = "awarded_at", nullable = false) private OffsetDateTime awardedAt;
}
