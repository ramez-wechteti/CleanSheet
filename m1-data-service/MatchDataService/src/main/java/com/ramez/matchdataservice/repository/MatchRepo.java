package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.Match;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchRepo extends JpaRepository<Match, Long>, JpaSpecificationExecutor<Match> {

    Optional<Match> findByStatsbombId(Long statsbombId);

    @EntityGraph(attributePaths = {"homeTeam", "awayTeam"})
    Optional<Match> findById(Long matchId);
}
