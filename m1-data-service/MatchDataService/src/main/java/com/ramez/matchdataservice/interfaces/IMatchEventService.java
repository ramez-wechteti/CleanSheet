package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.MatchEvent;

import java.util.List;

public interface IMatchEventService {

    MatchEvent save(MatchEvent matchEvent);
    public void saveAll(List<MatchEvent> events);
}
