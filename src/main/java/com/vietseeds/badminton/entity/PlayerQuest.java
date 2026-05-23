package com.vietseeds.badminton.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "player_quests",
        uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "quest_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PlayerQuest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quest_id", nullable = false)
    private Quest quest;

    @Column(nullable = false)
    @Builder.Default
    private Boolean done = false;

    @Builder.Default
    private Integer progress = 0;
}
