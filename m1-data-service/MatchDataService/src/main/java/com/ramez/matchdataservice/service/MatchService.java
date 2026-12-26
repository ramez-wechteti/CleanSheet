package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchService;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.repository.MatchRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class MatchService implements IMatchService {

    private final MatchRepo matchRepo;


    @Override
    public Match findByStatsbombid(Long statsbombid) {
        return matchRepo.findByStatsbombId(statsbombid)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
    }

    @Override
    public Match save(Match match) {
        Optional<Match> m =  matchRepo.findByStatsbombId(match.getStatsbombId());
        if( m.isPresent()){
            Match existing = m.get();
            existing.setCompetitionSeason(match.getCompetitionSeason());
            //existing.setCountryName(match.getCountryName());
            existing.setMatchDate(match.getMatchDate());
            existing.setKickOff(match.getKickOff());
            existing.setHomeTeam(match.getHomeTeam());
            existing.setAwayTeam(match.getAwayTeam());
            existing.setHomeScore(match.getHomeScore());
            existing.setAwayScore(match.getAwayScore());
            existing.setMatchStatus(match.getMatchStatus());
            existing.setMatchWeek(match.getMatchWeek());
            existing.setCompetitionStage(match.getCompetitionStage());
            existing.setLastUpdated(match.getLastUpdated());
            existing.setMetadata(match.getMetadata());
            existing.setDataVersion(match.getDataVersion());



            return matchRepo.save(existing);
        }
        return matchRepo.save(match);
    }


}
