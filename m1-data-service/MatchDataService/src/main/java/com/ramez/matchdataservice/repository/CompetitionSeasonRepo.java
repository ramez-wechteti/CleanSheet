package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.CompetitionSeason;
import com.ramez.matchdataservice.model.CompetitionSeasonId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CompetitionSeasonRepo extends JpaRepository<CompetitionSeason, CompetitionSeasonId> {
}
