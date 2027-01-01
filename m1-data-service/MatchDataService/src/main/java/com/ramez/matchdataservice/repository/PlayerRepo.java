package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlayerRepo extends JpaRepository<Player, Long> {

    Optional<Player> findByStatsbombPlayerId(Long statsbombId);

    List<Player> findByPlayerNameContainingIgnoreCase(String search);
}
