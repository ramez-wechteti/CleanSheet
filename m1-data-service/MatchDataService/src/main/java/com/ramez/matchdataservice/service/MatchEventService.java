package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.dto.MatchEventDto;
import com.ramez.matchdataservice.interfaces.IMatchEventService;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.model.MatchEvent;
import com.ramez.matchdataservice.repository.MatchEventRepo;
import com.ramez.matchdataservice.specification.MatchEventSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class MatchEventService implements IMatchEventService {

    private final MatchEventRepo matchEventRepo;

    @Override
    @Transactional
    public MatchEvent save(MatchEvent matchEvent) {

        Optional<MatchEvent> me =  matchEventRepo.findBySourceEventIdIs(
                matchEvent.getSourceEventId()
        );

        if(me.isPresent()) {
            MatchEvent existing = me.get();
            updateExistingEvent(existing, matchEvent);

            return matchEventRepo.save(existing);


        }
        return matchEventRepo.save(matchEvent);
    }

    @Override
    @Transactional
    public void saveAll(List<MatchEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }

        // 1. Extract incoming event UUIDs
        List<UUID> sourceEventIds = events.stream()
                .map(MatchEvent::getSourceEventId)
                .toList();

        // 2. Fetch all existing events in one query
        Map<UUID, MatchEvent> existingEvents =
                matchEventRepo.findAllBySourceEventIdIn(sourceEventIds)
                        .stream()
                        .collect(Collectors.toMap(
                                MatchEvent::getSourceEventId,
                                Function.identity()
                        ));

        List<MatchEvent> newEvents = new ArrayList<>();

        // 3. Separate new events from existing ones
        for (MatchEvent incoming : events) {

            MatchEvent existing =
                    existingEvents.get(incoming.getSourceEventId());

            if (existing == null) {
                newEvents.add(incoming);
            } else {
                updateExistingEvent(existing, incoming);
            }
        }

        // 4. Insert all new events
        matchEventRepo.saveAll(newEvents);
    }

    @Override
    public Page<MatchEventDto> findByMatchId(Long matchId,
                                             String eventType,
                                             Short period,
                                             Short startMinute,
                                             Short endMinute,
                                             Pageable pageable) {

        Specification<MatchEvent> spec = null;

        if(matchId == null) {
            return Page.empty();
        }

        spec = MatchEventSpecification.hasMatch(matchId);

        if(eventType != null && !eventType.isBlank()) {
            spec = spec.and(MatchEventSpecification.hasType(eventType));
        }

        if(period != null) {
            spec = spec.and(MatchEventSpecification.hasPeriod(period));
        }

        if(startMinute != null && endMinute != null) {
            spec = spec.and(MatchEventSpecification.rangeMinutes(startMinute, endMinute));
        }

        Page<MatchEvent> events = matchEventRepo.findAll(spec, pageable);

        return events.map(MatchEventDto::new);
    }


    private void updateExistingEvent(
            MatchEvent existing,
            MatchEvent incoming
    ) {
        existing.setMatch(incoming.getMatch());
        existing.setEventIndex(incoming.getEventIndex());
        existing.setEventTimestamp(incoming.getEventTimestamp());
        existing.setMinute(incoming.getMinute());
        existing.setSecond(incoming.getSecond());
        existing.setPeriod(incoming.getPeriod());
        existing.setType(incoming.getType());
        existing.setTypeDetails(incoming.getTypeDetails());
        existing.setLocation(incoming.getLocation());
        existing.setPossession(incoming.getPossession());
        existing.setPossessionTeam(incoming.getPossessionTeam());
        existing.setPlayPattern(incoming.getPlayPattern());
        existing.setTeam(incoming.getTeam());
        existing.setPlayer(incoming.getPlayer());
        existing.setDuration(incoming.getDuration());
        existing.setPosition(incoming.getPosition());
    }
}
