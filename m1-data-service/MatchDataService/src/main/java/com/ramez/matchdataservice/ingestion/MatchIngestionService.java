package com.ramez.matchdataservice.ingestion;

import com.ramez.matchdataservice.interfaces.*;
import com.ramez.matchdataservice.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

@Component
@Slf4j
@ConditionalOnProperty(
        prefix = "ingested.match.ingestion",
        name = "service",
        havingValue = "false"
)
@Order(3)
public class MatchIngestionService implements ApplicationRunner {

    private final IMatchService matchService;
    private final ICompetitionSeasonService competitionSeasonService;
    private final ICompetitionService competitionService;
    private final ISeasonService seasonService;
    private final ITeamService teamService;
    private final JsonMapper mapper;
    private final ResourcePatternResolver resolver;

    public MatchIngestionService(IMatchService matchService,
                                 JsonMapper mapper,
                                 ResourcePatternResolver resolver,
                                 ICompetitionSeasonService competitionSeasonService,
                                 ITeamService teamService,
                                 ICompetitionService competitionService,
                                 ISeasonService seasonService
             ) {
        this.matchService = matchService;
        this.mapper = mapper;
        this.resolver = resolver;
        this.competitionSeasonService = competitionSeasonService;
        this.teamService = teamService;
        this.competitionService = competitionService;
        this.seasonService = seasonService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        Resource[] files = resolver.getResources("classpath*:data/matches/**/*.json");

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

                    Match matchData = new Match();

                    matchData.setStatsbombId(match.path("match_id").asLong());
                    matchData.setMatchDate(
                            LocalDate.parse(
                                    match.get("match_date").asString()
                            )
                    );

                    //Asiging kick off time
                    String kickOff = match.path("kick_off").asString();
                    matchData.setKickOff(
                            kickOff.isEmpty() ? null : LocalTime.parse(kickOff)
                    );

                    matchData.setHomeScore(
                            match.path("home_score").asShort()
                    );

                    matchData.setAwayScore(
                            match.path("away_score").asShort()
                    );

                    matchData.setMatchStatus(
                            match.path("match_status").asString()
                    );

                    matchData.setLastUpdated(
                            LocalDateTime.parse(match.path("last_updated").asString())
                    );

                    matchData.setMetadata(
                            mapper.convertValue(
                                    match.path("metadata"),
                                    new TypeReference<Map<String, Object>>() {}
                            )
                    );

                    matchData.setMatchWeek(
                            match.path("match_week").asInt()
                    );

                    matchData.setCompetitionStage(
                            match.path("competition_stage")
                                    .path("name").asString()
                    );

                    //Fetching CompetitionSeason relationship and assiging it
                    Competition c = competitionService.findByStatsbombId(
                            match
                                    .path("competition")
                                    .path("competition_id")
                                    .asLong()
                    );
                    Season s = seasonService.findByStatsbombId(
                            match.path("season").path("season_id").asLong()
                    );
                    CompetitionSeason cs = competitionSeasonService.getByID(
                            new CompetitionSeasonId(
                                    c.getId(),
                                    s.getId()
                            )
                    );

                    matchData.setCompetitionSeason(cs);

                    //Assiging Home Team
                    Team homeTeam = teamService.findByStatsBombId(
                            match.path("home_team").path("home_team_id").asLong()
                    );
                    matchData.setHomeTeam(homeTeam);

                    //Assiging AwayTeam
                    Team awayTeam = teamService.findByStatsBombId(
                            match.path("away_team").path("away_team_id").asLong()
                    );
                    matchData.setAwayTeam(awayTeam);


                    //Assiging dataVersion

                    String dataVersion = match.path("metadata").path("data_version").asString();
                    matchData.setDataVersion(
                            dataVersion.isEmpty() ? null : dataVersion
                    );

                    //save
                    matchService.save(matchData);

                }
            }
        }

    }
}
