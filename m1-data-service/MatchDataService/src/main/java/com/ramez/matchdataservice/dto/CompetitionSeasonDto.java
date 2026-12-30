package com.ramez.matchdataservice.dto;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.CompetitionSeason}
 */
public record CompetitionSeasonDto(CompetitionDto competition, SeasonDto season) implements Serializable {
}