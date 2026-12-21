package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.Competition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompetitionRepo extends JpaRepository<Competition,Long> {

    Optional<Competition> findByStatsbombId(Long statsbombId);
}
