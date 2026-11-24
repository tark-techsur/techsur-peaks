package com.techsur.peaks.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;
import java.time.OffsetDateTime;

@Entity
@Table(name = "mission_participants")
@IdClass(MissionParticipant.Key.class)
@Getter @Setter
public class MissionParticipant {
    @Id @Column(name = "assignment_id") private Long assignmentId;
    @Id @Column(name = "explorer_id") private Long explorerId;
    @Column(name = "joined_at", nullable = false) private OffsetDateTime joinedAt;
    @Column(name = "confirmed_at") private OffsetDateTime confirmedAt;
    @Column(name = "completion_comment", columnDefinition = "TEXT") private String completionComment;

    @Getter @Setter
    public static class Key implements Serializable {
        private Long assignmentId;
        private Long explorerId;
        public Key() {}
        @Override public boolean equals(Object o) {
            if (!(o instanceof Key k)) return false;
            return java.util.Objects.equals(assignmentId, k.assignmentId) && java.util.Objects.equals(explorerId, k.explorerId);
        }
        @Override public int hashCode() { return java.util.Objects.hash(assignmentId, explorerId); }
    }
}
