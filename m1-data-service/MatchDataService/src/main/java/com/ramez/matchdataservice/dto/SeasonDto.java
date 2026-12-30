package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.Season;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.Season}
 */
public record SeasonDto(String seasonName) implements Serializable {
    public SeasonDto(Season season) {
        this(season.getSeasonName());
    }
}