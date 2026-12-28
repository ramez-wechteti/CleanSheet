package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.interfaces.IMatchEventService;
import com.ramez.matchdataservice.model.MatchEvent;
import com.ramez.matchdataservice.repository.MatchEventRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class MatchEventService implements IMatchEventService {

    private final MatchEventRepo matchEventRepo;

    @Override
    public MatchEvent save(MatchEvent matchEvent) {

        Optional<MatchEvent> me =  matchEventRepo.findBySourceEventIdIs(
                matchEvent.getSourceEventId()
        );

        if(me.isPresent()) {
            MatchEvent existing = me.get();
            existing.setMatch(matchEvent.getMatch());
            existing.setEventIndex(matchEvent.getEventIndex());
            existing.setEventTimestamp(matchEvent.getEventTimestamp());
            existing.setMinute(matchEvent.getMinute());
            existing.setSecond(matchEvent.getSecond());
            existing.setPeriod(matchEvent.getPeriod());
            existing.setType(matchEvent.getType());
            existing.setTypeDetails(matchEvent.getTypeDetails());
            existing.setLocation(matchEvent.getLocation());
            existing.setPossession(matchEvent.getPossession());
            existing.setPossessionTeam(matchEvent.getPossessionTeam());
            existing.setPlayPattern(matchEvent.getPlayPattern());
            existing.setTeam(matchEvent.getTeam());
            existing.setPlayer(matchEvent.getPlayer());
            existing.setDuration(matchEvent.getDuration());
            existing.setPosition(matchEvent.getPosition());

            return matchEventRepo.save(existing);


        }
        return matchEventRepo.save(matchEvent);
    }
}
