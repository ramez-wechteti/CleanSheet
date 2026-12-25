package com.ramez.matchdataservice.ingestion;

import com.ramez.matchdataservice.interfaces.ICompetitionSeasonService;
import com.ramez.matchdataservice.model.Competition;
import com.ramez.matchdataservice.model.Season;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(
        prefix = "ingested.competition.ingestion",
        name = "service",
        havingValue = "false"
)
@Order(1)
public class CompetitionIngestionService implements ApplicationRunner {

    private final ICompetitionSeasonService competitionSeasonService;
    private final JsonMapper mapper;
    private final Resource datafile;

    CompetitionIngestionService(
            ICompetitionSeasonService competitionSeasonService,
            JsonMapper mapper,
            @Value("classpath:data/competitions.json") Resource datafile
    ) {
        this.competitionSeasonService = competitionSeasonService;
        this.mapper = mapper;
        this.datafile = datafile;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {


        try (InputStream in = datafile.getInputStream()) {
            List<CompetitionItem> items = mapper.readValue(
                    in, new TypeReference<List<CompetitionItem>>() {});
            for (CompetitionItem item : items) {

                //Initialize competition and season each time
                Competition c = new Competition();
                Season s =  new Season();

                // Set Competition
                c.setStatsbombId(item.competition_id.longValue());
                c.setCompetitionName(item.competition_name);
                c.setCompetitionGender(item.competition_gender);
                c.setCountryName(item.country_name);

                //set Season
                s.setStatsbombId(item.season_id().longValue());
                s.setSeasonName(item.season_name());


                competitionSeasonService.save(c, s, item.match_updated, item.match_available);
            }
        }
    }

    public record CompetitionItem( Integer competition_id,
                                   Integer season_id,
                                   String competition_name,
                                   String competition_gender,
                                   String country_name,
                                   String season_name,
                                   LocalDateTime match_updated,
                                   LocalDateTime match_available
    ) {}
}
