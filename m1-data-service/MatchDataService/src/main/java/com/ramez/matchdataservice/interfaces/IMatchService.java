package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.Match;

public interface IMatchService {

    Match findByStatsbombid(Long statsbombid);
    Match save(Match match);
}
