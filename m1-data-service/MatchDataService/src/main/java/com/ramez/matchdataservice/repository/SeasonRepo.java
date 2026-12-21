package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeasonRepo extends JpaRepository<Season,Long> {
}
