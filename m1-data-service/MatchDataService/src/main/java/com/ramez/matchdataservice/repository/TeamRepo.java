package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeamRepo extends JpaRepository<Team, Long> {

    Optional<Team> findByStatsbombTeamId(Long statsbombTeamId);
}
