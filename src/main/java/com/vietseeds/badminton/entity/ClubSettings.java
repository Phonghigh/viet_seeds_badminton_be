package com.vietseeds.badminton.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "club_settings")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClubSettings {

    @Id
    private Long id;

    @Column(name = "club_name", nullable = false)
    @Builder.Default
    private String clubName = "VietSeeds Smashers";

    @Column(name = "default_capacity", nullable = false)
    @Builder.Default
    private Integer defaultCapacity = 12;

    @Column(name = "default_session_duration", nullable = false)
    @Builder.Default
    private Integer defaultSessionDuration = 120;

    @Column(name = "shuttle_unit_price", nullable = false)
    @Builder.Default
    private Integer shuttleUnitPrice = 20000;

    @Column(name = "xp_per_win", nullable = false)
    @Builder.Default
    private Integer xpPerWin = 50;

    @Column(name = "xp_per_attendance", nullable = false)
    @Builder.Default
    private Integer xpPerAttendance = 30;

    @Column(name = "xp_per_vote", nullable = false)
    @Builder.Default
    private Integer xpPerVote = 25;

    @Column(name = "default_court_id")
    private String defaultCourtId;

    @Column(nullable = false)
    @Builder.Default
    private String timezone = "Asia/Ho_Chi_Minh";
}
