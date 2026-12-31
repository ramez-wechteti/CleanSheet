package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.dto.MatchEventDto;
import com.ramez.matchdataservice.model.MatchEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IMatchEventService {

    MatchEvent save(MatchEvent matchEvent);
    public void saveAll(List<MatchEvent> events);
    Page<MatchEventDto> findByMatchId(Long matchId,
                                      String eventType,
                                      Short period,
                                      Short startMinute,
                                      Short endMinute,
                                      Pageable pageable);
}
