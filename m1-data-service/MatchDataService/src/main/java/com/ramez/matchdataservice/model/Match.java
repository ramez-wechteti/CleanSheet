package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

@Getter
@Setter
@Entity
@ToString
@NoArgsConstructor
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "match_id", nullable = false)
    private Long id;

    //TODO make it not null
    @Column(name = "statsbomb_id")
    private Long statsbombId;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(name = "competition_id", referencedColumnName = "competition_id", nullable = false),
            @JoinColumn(name = "season_id", referencedColumnName = "season_id", nullable = false)
    })
    private CompetitionSeason competitionSeason;

//    @Column(name = "country_name", length = Integer.MAX_VALUE)
//    private String countryName;

    @Column(name = "match_date")
    private LocalDate matchDate;

    @Column(name = "kick_off")
    private LocalTime kickOff;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Team homeTeam;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Team awayTeam;

    @Column(name = "home_score")
    private Short homeScore;

    @Column(name = "away_score")
    private Short awayScore;

    @Column(name = "match_status", length = Integer.MAX_VALUE)
    private String matchStatus;

    @Column(name = "match_week")
    private Integer matchWeek;

    @Column(name = "competition_stage", length = Integer.MAX_VALUE)
    private String competitionStage;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "metadata")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> metadata;

    @Column(name = "data_version", length = Integer.MAX_VALUE)
    private String dataVersion;

}
