package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Player;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<Player> findByRole(Player.Role role, Pageable pageable);

    @Query("SELECT p FROM Player p ORDER BY p.wins DESC")
    Page<Player> findAllOrderByWins(Pageable pageable);

    @Query("SELECT p FROM Player p ORDER BY p.level DESC")
    Page<Player> findAllOrderByLevel(Pageable pageable);

    @Query("SELECT p FROM Player p ORDER BY p.streak DESC")
    Page<Player> findAllOrderByStreak(Pageable pageable);

    @Query("SELECT p FROM Player p ORDER BY p.attendance DESC")
    Page<Player> findAllOrderByAttendance(Pageable pageable);
}
