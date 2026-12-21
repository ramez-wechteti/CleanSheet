package com.ramez.matchdataservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class Competition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "competition_id", nullable = false)
    private Long id;

    @NotNull
    @Column(name = "statsbomb_id", nullable = false)
    private Long statsbombId;

    @NotNull
    @Column(name = "competition_name", nullable = false, length = Integer.MAX_VALUE)
    private String competitionName;

    @Column(name = "competition_gender", length = Integer.MAX_VALUE)
    private String competitionGender;

    @Column(name = "country_name", length = Integer.MAX_VALUE)
    private String countryName;

    @Column(name = "match_updated")
    private OffsetDateTime matchUpdated;

    @Column(name = "match_available")
    private OffsetDateTime matchAvailable;

}
