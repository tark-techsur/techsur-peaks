package com.techsur.tracks.repository;

import com.techsur.tracks.entity.Traveler;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelerRepository
        extends JpaRepository<Traveler, Long> {
}