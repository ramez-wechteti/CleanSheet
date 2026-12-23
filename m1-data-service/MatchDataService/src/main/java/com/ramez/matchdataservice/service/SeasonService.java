package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.ISeasonService;
import com.ramez.matchdataservice.model.Season;
import com.ramez.matchdataservice.repository.SeasonRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class SeasonService implements ISeasonService {

    private final SeasonRepo  seasonRepo;


    @Override
    public Season findByStatsbombId(Long statsbombId) {
        return seasonRepo.findByStatsbombId(statsbombId)
                .orElseThrow(() -> new ResourceNotFoundException("Season not found"));
    }

    @Override
    public Season save(Season season) {
        Optional<Season> s =  seasonRepo.findByStatsbombId(season.getStatsbombId());
        if( s.isPresent()){
            Season existing = s.get();
            existing.setSeasonName(season.getSeasonName());

            return seasonRepo.save(existing);
        }
        return seasonRepo.save(season);
    }
}
