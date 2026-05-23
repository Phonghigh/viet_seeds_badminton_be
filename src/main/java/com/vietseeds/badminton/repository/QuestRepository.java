package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Quest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestRepository extends JpaRepository<Quest, Long> {
}
