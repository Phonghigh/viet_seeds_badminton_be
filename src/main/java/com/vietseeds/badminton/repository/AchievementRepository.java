package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementRepository extends JpaRepository<Achievement, String> {
}
