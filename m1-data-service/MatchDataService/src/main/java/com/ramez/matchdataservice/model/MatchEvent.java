package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "match_events")
@ToString
@NoArgsConstructor
public class MatchEvent {
    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "match_event_seq"
    )
    @SequenceGenerator(
            name = "match_event_seq",
            sequenceName = "match_events_id_seq",
            schema = "public",
            allocationSize = 50
    )
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "source_event_id", nullable = false)
    private UUID sourceEventId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @NotNull
    @Column(name = "event_index", nullable = false)
    private Integer eventIndex;

    @Column(name = "event_timestamp")
    private LocalTime eventTimestamp;

    @Column(name = "minute")
    private Short minute;

    @Column(name = "second")
    private Short second;

    @Column(name = "period")
    private Short period;

    @Column(name = "type", length = Integer.MAX_VALUE)
    private String type;

    @Column(name = "position", length = Integer.MAX_VALUE)
    private String position;

    @Column(name = "type_details")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> typeDetails;

    @Column(name = "location")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<Double> location;

    @Column(name = "possession")
    private Short possession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "possession_team_id")
    private Team possessionTeam;

    @Column(name = "play_pattern", length = Integer.MAX_VALUE)
    private String playPattern;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id")
    private Player player;

    @Column(name = "duration")
    private BigDecimal duration;

}
