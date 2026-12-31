package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.MatchEvent;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for {@link com.ramez.matchdataservice.model.MatchEvent}
 */
public record MatchEventDto(@NotNull Integer eventIndex, LocalTime eventTimestamp, Short minute, Short second,
                            Short period, String type, String position, Map<String, Object> typeDetails,
                            List<Double> location, Short possession, TeamDto possessionTeam, String playPattern,
                            TeamDto team, PlayerDto player, BigDecimal duration) implements Serializable {

    public MatchEventDto(MatchEvent matchEvent) {
        this(
                matchEvent.getEventIndex(),
                matchEvent.getEventTimestamp(),
                matchEvent.getMinute(),
                matchEvent.getSecond(),
                matchEvent.getPeriod(),
                matchEvent.getType(),
                matchEvent.getPosition(),
                matchEvent.getTypeDetails(),
                matchEvent.getLocation(),
                matchEvent.getPossession(),
                matchEvent.getPossessionTeam() != null ? new TeamDto(matchEvent.getPossessionTeam()) : null,
                matchEvent.getPlayPattern(),
                matchEvent.getTeam() != null ? new TeamDto(matchEvent.getTeam()): null,
                matchEvent.getPlayer() != null ? new PlayerDto(matchEvent.getPlayer()) : null,
                matchEvent.getDuration()
        );
    }
}