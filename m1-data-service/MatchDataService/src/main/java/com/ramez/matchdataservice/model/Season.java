package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Season {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "season_id", nullable = false)
    private Long id;

    @Column(name = "statsbomb_id")
    private Long statsbombId;

    @Column(name = "season_name", length = Integer.MAX_VALUE)
    private String seasonName;

}
