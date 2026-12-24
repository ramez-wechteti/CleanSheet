package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Entity
@ToString
@NoArgsConstructor
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_id", nullable = false)
    private Long id;

    @Column(name = "statsbomb_team_id")
    private Long statsbombTeamId;

    @Column(name = "gender", length = Integer.MAX_VALUE)
    private String teamGender;

    @Column(name = "team_name", length = Integer.MAX_VALUE)
    private String teamName;

    @Column(name = "team_country", length = Integer.MAX_VALUE)
    private String teamCountry;

}
