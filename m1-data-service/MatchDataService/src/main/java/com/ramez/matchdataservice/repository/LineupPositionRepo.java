package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.LineupPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LineupPositionRepo extends JpaRepository<LineupPosition,Long> {
}
