package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.ActivityItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityItemRepository extends JpaRepository<ActivityItem, Long> {

    Page<ActivityItem> findByType(ActivityItem.Type type, Pageable pageable);

    Page<ActivityItem> findByPlayerId(Long playerId, Pageable pageable);

    Page<ActivityItem> findBySessionId(String sessionId, Pageable pageable);

    Page<ActivityItem> findByPlayerIdAndType(Long playerId, ActivityItem.Type type, Pageable pageable);
}
