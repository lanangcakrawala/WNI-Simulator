package com.kelompok4.oop_finpro_backend.repository;

import com.kelompok4.oop_finpro_backend.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {

    Optional<Score> findByUsernameIgnoreCase(String username);

    List<Score> findTop10ByOrderByHighestScoreDescBalanceDescElapsedTimeDesc();
}
