package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class CompetitionSeason {

    @EmbeddedId
    private CompetitionSeasonId id = new CompetitionSeasonId();

    @MapsId("competitionId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competition_id", nullable = false)
    private Competition competition;

    @MapsId("seasonId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @Column(name = "match_updated")
    private LocalDateTime matchUpdated;

    @Column(name = "match_available")
    private LocalDateTime matchAvailable;

}
