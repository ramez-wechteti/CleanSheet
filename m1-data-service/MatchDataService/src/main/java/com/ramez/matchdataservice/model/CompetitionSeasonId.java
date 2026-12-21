package com.ramez.matchdataservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CompetitionSeasonId implements Serializable {

    @Column(name = "competition_id")
    private Long competitionId;

    @Column(name = "season_id")
    private Long seasonId;

    public CompetitionSeasonId() {}

    public CompetitionSeasonId(Long competitionId, Long seasonId) {
        this.competitionId = competitionId;
        this.seasonId = seasonId;
    }

    public Long getCompetitionId() { return competitionId; }
    public Long getSeasonId() { return seasonId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompetitionSeasonId other)) return false;
        return Objects.equals(competitionId, other.competitionId)
                && Objects.equals(seasonId, other.seasonId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(competitionId, seasonId);
    }
}
