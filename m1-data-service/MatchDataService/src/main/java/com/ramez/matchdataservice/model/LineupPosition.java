package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Entity
@ToString
@NoArgsConstructor
public class LineupPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "position_id", nullable = false)
    private Long id;


    @Column(name = "statsbomb_id")
    private Long statsbombId;

    @NotNull
    @Column(name = "\"position\"", nullable = false, length = Integer.MAX_VALUE)
    private String position;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lineup_entry_id", nullable = false)
    private LineupEntry lineupEntry;


    @Column(name = "from_time", length = Integer.MAX_VALUE)
    private String fromTime;


    @Column(name = "to_time", length = Integer.MAX_VALUE)
    private String toTime;


    @Column(name = "from_period")
    private Short fromPeriod;


    @Column(name = "to_period")
    private Short toPeriod;


    @Column(name = "start_reason", length = Integer.MAX_VALUE)
    private String startReason;


    @Column(name = "end_reason", length = Integer.MAX_VALUE)
    private String endReason;

}
