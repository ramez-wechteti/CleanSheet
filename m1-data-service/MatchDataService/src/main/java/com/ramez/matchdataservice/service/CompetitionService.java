package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.exception.ResourceExistException;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.ICompetitionService;
import com.ramez.matchdataservice.model.Competition;
import com.ramez.matchdataservice.repository.CompetitionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompetitionService implements ICompetitionService {

    private final CompetitionRepo  competitionRepo;

    @Override
    public Competition findByStatsbombId(Long statsbombId) {

        return competitionRepo.findByStatsbombId(statsbombId)
                .orElseThrow(() -> new ResourceNotFoundException("Competition not found"));
    }

    @Override
    public Competition save(Competition competition) {

        Optional<Competition> c =  competitionRepo.findByStatsbombId(competition.getStatsbombId());
        if( c.isPresent()){
            Competition existing = c.get();
            existing.setCompetitionName(competition.getCompetitionName());
            existing.setCompetitionGender(competition.getCompetitionGender());
            existing.setCountryName(competition.getCountryName());
            existing.setMatchUpdated(competition.getMatchUpdated());
            existing.setMatchAvailable(competition.getMatchAvailable());

            return competitionRepo.save(existing);
        }
        return competitionRepo.save(competition);
    }
}
