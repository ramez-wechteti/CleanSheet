package com.ramez.matchdataservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ramez.matchdataservice.model.LineupEntry;

import java.io.Serializable;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DTO for {@link com.ramez.matchdataservice.model.LineupEntry}
 */
public record LineupEntryDto(@JsonProperty("player") PlayerDto playerDto, Integer jerseyNumber, Boolean isStarter,
                             Set<LineupPositionDto> lineupPositions) implements Serializable {
    public LineupEntryDto(LineupEntry lineupEntry) {
        this(new PlayerDto(lineupEntry.getPlayer()),
                lineupEntry.getJerseyNumber(),
                lineupEntry.getIsStarter(),
                lineupEntry.getLineupPositions().stream()
                        .map(LineupPositionDto::new)
                        .collect(Collectors.toSet()));
    }
}