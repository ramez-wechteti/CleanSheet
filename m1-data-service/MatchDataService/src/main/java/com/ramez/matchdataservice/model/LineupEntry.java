package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@ToString
@NoArgsConstructor
public class LineupEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lineup_entry_id", nullable = false)
    private Long id;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @NotNull
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(name = "jersey_number")
    private Integer jerseyNumber;

    @Column(name = "is_starter")
    private Boolean isStarter;

    @ToString.Exclude
    @OneToMany(
            mappedBy = "lineupEntry",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<LineupPosition> lineupPositions = new LinkedHashSet<>();

    public void addLineupPosition(LineupPosition lineupPosition) {
        lineupPositions.add(lineupPosition);
        lineupPosition.setLineupEntry(this);
    }

    public void removeLineupPosition(LineupPosition lineupPosition) {
        if (lineupPositions.remove(lineupPosition)) {
            lineupPosition.setLineupEntry(null);
        }
    }

}
