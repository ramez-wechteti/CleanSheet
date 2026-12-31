package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.dto.*;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchService;
import com.ramez.matchdataservice.model.LineupEntry;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.repository.LineupEntryRepo;
import com.ramez.matchdataservice.repository.MatchRepo;
import com.ramez.matchdataservice.specification.MatchSpecification;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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

    @Override
    public Page<MatchResponseDto> findAll(LocalDate date, String competitionName, String seasonName,String teamName , Pageable pageable) {
        Specification<Match> spec = null;

        if (date != null) {
            spec = MatchSpecification.hasDate(date);
        }

        if (competitionName != null && !competitionName.isBlank()) {
            if( spec != null ) {
                spec = spec.and(MatchSpecification.hasCompetitionName(competitionName));
            }else  {
                spec = MatchSpecification.hasCompetitionName(competitionName);
            }
        }

        if(teamName != null && !teamName.isBlank()) {
            if( spec != null ) {
                spec = spec.and(MatchSpecification.hasTeam(teamName));
            }else {
                spec = MatchSpecification.hasTeam(teamName);
            }
        }

        if(seasonName != null && !seasonName.isBlank()) {
            if( spec != null ) {
                spec = spec.and(MatchSpecification.hasSeasonName(seasonName));
            } else {
                spec = MatchSpecification.hasSeasonName(seasonName);
            }
        }

        Page<Match> matches = matchRepo.findAll(spec, pageable);
        return matches.map(match -> {
            List<LineupEntry> lineupEntries = lineupEntryRepo.findByMatchId(match.getId());
            List<LineupEntryDto> le = lineupEntries.stream()
                    .map(LineupEntryDto::new)
                    .collect(Collectors.toList());

            CompetitionSeasonDto cs = new CompetitionSeasonDto(match.getCompetitionSeason());

            return new MatchResponseDto(
                    cs,
                    match.getMatchDate(),
                    match.getKickOff(),
                    new TeamDto(match.getHomeTeam()),
                    new TeamDto(match.getAwayTeam()),
                    match.getHomeScore(),
                    match.getAwayScore(),
                    match.getCompetitionStage(),
                    le
            );
        });
    }


}
