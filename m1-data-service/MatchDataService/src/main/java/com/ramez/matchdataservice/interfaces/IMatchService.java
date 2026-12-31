package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.dto.MatchResponseDto;
import com.ramez.matchdataservice.model.Match;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

public interface IMatchService {

    Match findByStatsbombid(Long statsbombid);
    Match save(Match match);
    MatchResponseDto findById(Long id);
    Page<MatchResponseDto> findAll(LocalDate date, String competitionName, String seasonName,String teamName , Pageable pageable);
}
