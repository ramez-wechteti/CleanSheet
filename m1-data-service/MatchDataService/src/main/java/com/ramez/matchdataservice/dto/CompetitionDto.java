package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.Competition;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.Competition}
 */
public record CompetitionDto(@NotNull String competitionName, String competitionGender,
                             String countryName) implements Serializable {
    public CompetitionDto(Competition competition) {
        this(competition.getCompetitionName(), competition.getCompetitionGender(), competition.getCountryName());
    }
}