package com.techsur.tracks.specification;

import com.techsur.tracks.entity.Mission;
import com.techsur.tracks.entity.Label;
import com.techsur.tracks.enums.MissionDifficulty;
import com.techsur.tracks.enums.MissionStatus;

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