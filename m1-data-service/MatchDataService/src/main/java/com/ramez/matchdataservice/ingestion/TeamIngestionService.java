package com.ramez.matchdataservice.ingestion;

import com.ramez.matchdataservice.interfaces.ITeamService;
import com.ramez.matchdataservice.model.Team;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.HashSet;

@Component
@Slf4j
@ConditionalOnProperty(
        prefix = "ingested.team.ingestion",
        name = "service",
        havingValue = "false"
)
@Order(2)
public class TeamIngestionService implements ApplicationRunner {

    private final ITeamService teamService;
    private final JsonMapper mapper;
    private final ResourcePatternResolver resolver;

    public TeamIngestionService(ITeamService teamService,
                                JsonMapper mapper,
                                ResourcePatternResolver resolver) {
        this.teamService = teamService;
        this.mapper = mapper;
        this.resolver = resolver;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Resource[] files = resolver.getResources("classpath*:data/matches/**/*.json");


        HashSet<Long> savedTeams = new HashSet<>();

        for(Resource datafile : files){



            if (!datafile.isReadable()) {
                continue;
            }

            try(InputStream in = datafile.getInputStream()){
                JsonNode matches =  mapper.readTree(in);

                if(!matches.isArray()){
                    continue;
                }

                for(JsonNode match : matches){

                    //Extract Home team and Away team
                    Team homeTeam = mapTeam(match, "home_team");
                    Team awayTeam = mapTeam(match, "away_team");

                    //save
                    if(!savedTeams
                            .contains(homeTeam.getStatsbombTeamId())
                    ) {
                        teamService.save(homeTeam);
                        savedTeams.add(homeTeam.getStatsbombTeamId());
                    }



                    if(!savedTeams
                            .contains(awayTeam.getStatsbombTeamId())
                    ){
                        teamService.save(awayTeam);

                        savedTeams.add(awayTeam.getStatsbombTeamId());

                    }
                }
            }
        }
    }

    private Team mapTeam(JsonNode match, String prefix){
        Team team = new Team();

        team.setStatsbombTeamId(match
                .path(prefix)
                .path(prefix + "_id").asLong()
        );
        team.setTeamName(match
                .path(prefix)
                .path(prefix + "_name").asString());

        team.setTeamCountry(match
                .path(prefix)
                .path("country")
                .path("name").asString()
        );
        team.setTeamGender(match
                .path(prefix)
                .path(prefix + "_gender").asString());

        return team;
    }

}
