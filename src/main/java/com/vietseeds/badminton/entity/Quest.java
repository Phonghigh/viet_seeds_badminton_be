package com.vietseeds.badminton.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "quests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Quest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private Integer xp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    private Integer total;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public enum Type { ATTEND, VOTE, WIN, CUSTOM }
}
