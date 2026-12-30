package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.LineupEntry;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.model.Player;
import com.ramez.matchdataservice.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LineupEntryRepo extends JpaRepository<LineupEntry,Long> {
    Optional<LineupEntry> findByMatchAndTeamAndPlayer(Match match, Team team, Player player);

    List<LineupEntry> findByMatchId(Long matchId);
}
