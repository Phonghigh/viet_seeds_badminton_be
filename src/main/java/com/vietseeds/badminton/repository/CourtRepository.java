package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Court;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourtRepository extends JpaRepository<Court, String> {
}
