package com.vietseeds.badminton.service;

import com.vietseeds.badminton.entity.ActivityItem;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.entity.Session;
import com.vietseeds.badminton.repository.ActivityItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityItemRepository activityItemRepository;

    @Transactional
    public void emit(Player who, ActivityItem.Type type, String text,
                     Player target, Integer xp, Integer level, Session session) {
        ActivityItem item = ActivityItem.builder()
                .player(who)
                .type(type)
                .text(text)
                .target(target)
                .xp(xp)
                .newLevel(level)
                .session(session)
                .build();
        activityItemRepository.save(item);
    }
}
