package com.vietseeds.badminton.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "match_participants",
        uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "player_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MatchParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(nullable = false)
    private Integer team;

    @Column(name = "is_winner")
    @Builder.Default
    private Boolean isWinner = false;
}
