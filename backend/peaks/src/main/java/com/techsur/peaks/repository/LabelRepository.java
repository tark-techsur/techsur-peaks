package com.techsur.peaks.repository;

import com.techsur.peaks.entity.Label;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabelRepository extends JpaRepository<Label, Long> {
}