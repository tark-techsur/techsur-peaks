package com.techsur.tracks.repository;

import com.techsur.tracks.entity.Label;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabelRepository extends JpaRepository<Label, Long> {
}