package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.dto.*;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchService;
import com.ramez.matchdataservice.model.LineupEntry;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.repository.LineupEntryRepo;
import com.ramez.matchdataservice.repository.MatchRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class MatchService implements IMatchService {

    private final MatchRepo matchRepo;
    private final LineupEntryRepo lineupEntryRepo;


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

    @Override
    public MatchResponseDto findById(Long id) {

        Match m = matchRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        List<LineupEntry> lineupEntries = lineupEntryRepo.findByMatchId(m.getId());

        List<LineupEntryDto> le = new ArrayList<>();

        for (LineupEntry lineupEntry : lineupEntries) {
            le.add(new LineupEntryDto(lineupEntry));
        }

        CompetitionSeasonDto cs = new CompetitionSeasonDto(
                new CompetitionDto(m.getCompetitionSeason().getCompetition()),
                new SeasonDto(m.getCompetitionSeason().getSeason())
        );



        return new MatchResponseDto(
                cs,
                m.getMatchDate(),
                m.getKickOff(),
                new TeamDto(m.getHomeTeam()),
                new TeamDto(m.getAwayTeam()),
                m.getHomeScore(),
                m.getAwayScore(),
                m.getCompetitionStage(),
                le
        );
    }


}
