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
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "player_id", nullable = false)
    private Long id;


    @Column(name = "statsbomb_player_id")
    private Long statsbombPlayerId;


    @Column(name = "player_name", length = Integer.MAX_VALUE)
    private String playerName;


    @Column(name = "player_nickname", length = Integer.MAX_VALUE)
    private String playerNickname;


    @Column(name = "player_country", length = Integer.MAX_VALUE)
    private String playerCountry;

}
