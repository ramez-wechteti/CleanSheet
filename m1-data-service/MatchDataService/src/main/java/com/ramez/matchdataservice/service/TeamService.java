package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.ITeamService;
import com.ramez.matchdataservice.model.Season;
import com.ramez.matchdataservice.model.Team;
import com.ramez.matchdataservice.repository.TeamRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class TeamService implements ITeamService {

    private final TeamRepo teamRepo;


    @Override
    public Team findByStatsBombId(Long statsbombId) {

        return teamRepo.findByStatsbombTeamId(statsbombId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
    }

    @Override
    public Team save(Team team) {
        Optional<Team> t =  teamRepo.findByStatsbombTeamId(team.getStatsbombTeamId());
        if( t.isPresent()){
            Team existing = t.get();
            existing.setTeamGender(team.getTeamGender());
            existing.setTeamName(team.getTeamName());
            existing.setTeamCountry(team.getTeamCountry());

            return teamRepo.save(existing);
        }
        return teamRepo.save(team);
    }
}
