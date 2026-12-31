package com.ramez.matchdataservice.repository;

import com.ramez.matchdataservice.model.MatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MatchEventRepo extends JpaRepository<MatchEvent, Long>, JpaSpecificationExecutor<MatchEvent> {

    Optional<MatchEvent> findBySourceEventIdIs(UUID sourceEventId);

    List<MatchEvent> findAllBySourceEventIdIn(Collection<UUID> sourceEventId);

    Page<MatchEvent> findByMatch_Id(Long matchId, Pageable pageable);
}
