package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.Match;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * DTO for {@link com.ramez.matchdataservice.model.Match}
 */
public record MatchResponseDto(@NotNull CompetitionSeasonDto competitionSeason, LocalDate matchDate, LocalTime kickOff,
                               @NotNull TeamDto homeTeam, @NotNull TeamDto awayTeam, Short homeScore, Short awayScore,
                               String competitionStage, List<LineupEntryDto> lineupEntries) implements Serializable {
    public MatchResponseDto(Match match, List<LineupEntryDto> lineupEntries) {
        this(new CompetitionSeasonDto(
                        new CompetitionDto(match.getCompetitionSeason().getCompetition().getCompetitionName(),
                                match.getCompetitionSeason().getCompetition().getCompetitionGender(),
                                match.getCompetitionSeason().getCompetition().getCountryName()),
                        new SeasonDto(match.getCompetitionSeason().getSeason().getSeasonName())),
                match.getMatchDate(),
                match.getKickOff(),
                new TeamDto(match.getHomeTeam()),
                new TeamDto(match.getAwayTeam()),
                match.getHomeScore(),
                match.getAwayScore(),
                match.getCompetitionStage(),
                lineupEntries);
    }
}