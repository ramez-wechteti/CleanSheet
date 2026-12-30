package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.Team;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.Team}
 */
public record TeamDto(Long id, String teamGender, String teamName, String teamCountry) implements Serializable {
    public TeamDto(Team team) {
        this(team.getId(), team.getTeamGender(), team.getTeamName(), team.getTeamCountry());
    }
}