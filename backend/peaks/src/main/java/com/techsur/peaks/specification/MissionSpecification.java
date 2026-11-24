package com.techsur.peaks.specification;

import com.techsur.peaks.entity.Mission;
import com.techsur.peaks.entity.MissionAssignment;
import com.techsur.peaks.enums.MissionAssignmentStatus;
import com.techsur.peaks.entity.Label;
import com.techsur.peaks.enums.MissionDifficulty;
import com.techsur.peaks.enums.MissionStatus;
import com.techsur.peaks.enums.MissionType;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

public class MissionSpecification {

    public static Specification<Mission> hasStatus(MissionStatus status) {
        return (root, query, cb) ->
            cb.equal(root.get("status"), status);
    }

    public static Specification<Mission> availableOrOwnedActive(Long explorerId) {
        return (root, query, cb) -> {
            Subquery<Long> unavailable = query.subquery(Long.class);
            var assignment = unavailable.from(MissionAssignment.class);
            unavailable.select(assignment.get("id")).where(
                cb.equal(assignment.get("mission").get("id"), root.get("id")),
                cb.or(
                    cb.notEqual(assignment.get("explorer").get("id"), explorerId),
                    cb.notEqual(assignment.get("status"), MissionAssignmentStatus.ACTIVE)));
            Subquery<Long> completedExpedition = query.subquery(Long.class);
            var expeditionAssignment = completedExpedition.from(MissionAssignment.class);
            completedExpedition.select(expeditionAssignment.get("id")).where(
                cb.equal(expeditionAssignment.get("mission").get("id"), root.get("id")),
                cb.notEqual(expeditionAssignment.get("status"), MissionAssignmentStatus.ACTIVE));
            return cb.or(
                cb.and(cb.equal(root.get("missionType"), MissionType.EXPEDITION), cb.not(cb.exists(completedExpedition))),
                cb.and(cb.equal(root.get("missionType"), MissionType.SOLO), cb.not(cb.exists(unavailable)))
            );
        };
    }

    public static Specification<Mission> hasDifficulty(MissionDifficulty difficulty) {
        return (root, query, cb) ->
            cb.equal(root.get("difficulty"), difficulty);
    }

    public static Specification<Mission> hasAnyLabel(List<String> labels) {
        return (root, query, cb) -> {

            List<String> normalizedLabels = labels.stream()
                .map(label -> label.trim().toLowerCase(Locale.ROOT))
                .filter(label -> !label.isBlank())
                .toList();

            if (normalizedLabels.isEmpty()) {
                return cb.conjunction();
            }

            Subquery<Long> subquery = query.subquery(Long.class);
            var missionRoot = subquery.from(Mission.class);
            Join<Mission, Label> labelJoin = missionRoot.join("labels");

            subquery.select(missionRoot.get("id"))
                .where(
                    cb.equal(missionRoot.get("id"), root.get("id")),
                    cb.lower(labelJoin.get("name")).in(normalizedLabels)
                );

            return cb.exists(subquery);
        };
    }

    public static Specification<Mission> containsText(String search) {
        return (root, query, cb) -> {

            String[] keywords = search.trim()
                .toLowerCase(Locale.ROOT)
                .split("\\s+");

            List<Predicate> predicates = new ArrayList<>();

            for (String keyword : keywords) {
                String pattern = "%" + keyword + "%";

                Predicate keywordMatch = cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)
                );

                predicates.add(keywordMatch);
            }

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }
}
