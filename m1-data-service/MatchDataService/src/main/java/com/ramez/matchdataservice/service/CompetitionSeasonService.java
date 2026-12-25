package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.ICompetitionSeasonService;
import com.ramez.matchdataservice.model.Competition;
import com.ramez.matchdataservice.model.CompetitionSeason;
import com.ramez.matchdataservice.model.CompetitionSeasonId;
import com.ramez.matchdataservice.model.Season;
import com.ramez.matchdataservice.repository.CompetitionSeasonRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
public class CompetitionSeasonService implements ICompetitionSeasonService {


    private final SeasonService seasonService;
    private final CompetitionSeasonRepo competitionSeasonRepo;
    private final CompetitionService competitionService;

    @Override
    public CompetitionSeason getByID(CompetitionSeasonId competitionSeasonID) {
        return competitionSeasonRepo.findById(competitionSeasonID)
                .orElseThrow(() -> new ResourceNotFoundException("Competition-season relationship not found"));
    }

    @Override
    @Transactional
    public CompetitionSeason save(Competition competition,
                                  Season season,
                                  LocalDateTime matchUpdated,
                                  LocalDateTime matchAvailable) {

        Competition c = competitionService.save(competition);
        Season s = seasonService.save(season);


        CompetitionSeason cs = competitionSeasonRepo.findById(new CompetitionSeasonId(
                c.getId(),
                s.getId())
        ).orElse(null);

        if(cs == null){
            cs = new CompetitionSeason();
            cs.setId( new CompetitionSeasonId(
                    c.getId(),
                    s.getId()
            ) );
        }

        cs.setMatchUpdated(matchUpdated);
        cs.setMatchAvailable(matchAvailable);
        cs.setCompetition(c);
        cs.setSeason(s);

        return competitionSeasonRepo.save(cs);
    }
}
