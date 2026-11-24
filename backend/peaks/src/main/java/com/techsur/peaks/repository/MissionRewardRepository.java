package com.techsur.peaks.repository;

import com.techsur.peaks.entity.MissionParticipant;
import com.techsur.peaks.entity.MissionReward;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MissionRewardRepository extends JpaRepository<MissionReward, MissionParticipant.Key> {}
