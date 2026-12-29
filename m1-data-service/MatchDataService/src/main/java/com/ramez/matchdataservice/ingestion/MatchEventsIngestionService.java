package com.ramez.matchdataservice.ingestion;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchEventService;
import com.ramez.matchdataservice.interfaces.IMatchService;
import com.ramez.matchdataservice.interfaces.IPlayerService;
import com.ramez.matchdataservice.interfaces.ITeamService;
import com.ramez.matchdataservice.model.Match;
import com.ramez.matchdataservice.model.MatchEvent;
import com.ramez.matchdataservice.model.Player;
import com.ramez.matchdataservice.model.Team;
import com.ramez.matchdataservice.service.MatchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.MissingNode;

import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "ingested.event.ingestion",
        name = "service",
        havingValue = "false"
)
@Order(5)
public class MatchEventsIngestionService implements ApplicationRunner {

    private final IMatchEventService  matchEventService;
    private final JsonMapper mapper;
    private final ResourcePatternResolver resolver;
    private final IMatchService matchService;
    private final String dataDirectory;
    private final ITeamService teamService;
    private final IPlayerService playerService;

    public MatchEventsIngestionService(
            IMatchEventService matchEventService,
            IMatchService matchService,
            ITeamService teamService,
            IPlayerService playerService,
            JsonMapper mapper,
            ResourcePatternResolver resolver,
            @Value("${DATA_DIR}") String dataDirectory
    ) {
        this.matchEventService = matchEventService;
        this.matchService = matchService;
        this.mapper = mapper;
        this.resolver = resolver;
        this.dataDirectory = dataDirectory;
        this.teamService = teamService;
        this.playerService = playerService;
    }

    public String getBaseName(Resource resource) {
        String filename = resource.getFilename();
        if (filename == null) {
            return null;
        }

        int dotIndex = filename.lastIndexOf('.');
        // Ensure there is a dot and it's not the very first character
        return (dotIndex > 0) ? filename.substring(0, dotIndex) : filename;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {

        log.info("Starting the injection of Match events...");
        //Resource[] files = resolver.getResources("classpath*:data/events/*.json");

        log.info(this.dataDirectory);
        Resource[] files = resolver.getResources(
                "file:" + Paths.get(this.dataDirectory).toAbsolutePath() + "/events/*.json"
        );

        Map<Long, Player> players = new HashMap<>();
        Map<Long, Team> teams = new HashMap<>();

        int processedFiles = 0;

        for(Resource datafile : files) {
            long start = System.currentTimeMillis();
            if (!datafile.isReadable()) {
                continue;
            }


            try (InputStream in = datafile.getInputStream()) {
                JsonNode jsonData = mapper.readTree(in);

                if (!jsonData.isArray()) {
                    continue;
                }

                Long matchEventStatsbomid = Long.valueOf(
                        Objects.requireNonNull(getBaseName(datafile))
                );
                Match match = new Match();
                try {
                    match = matchService.findByStatsbombid(matchEventStatsbomid);
                } catch (ResourceNotFoundException e) {
                    continue;
                }

                List<MatchEvent> events = new ArrayList<>();

                for (JsonNode event : jsonData) {
                    MatchEvent matchEvent = new MatchEvent();

                    matchEvent.setMatch(match);

                    matchEvent.setSourceEventId(
                            UUID.fromString(event.path("id").asString())
                    );

                    matchEvent.setEventIndex(
                            event.path("index").asInt()
                    );

                    matchEvent.setPeriod(
                            event.path("period").asShort()
                    );

                    String timestamp = event.path("timestamp").asString();
                    matchEvent.setEventTimestamp(
                            timestamp.isEmpty() ? null : LocalTime.parse(timestamp)
                    );

                    matchEvent.setMinute(
                            event.path("minute").asShort()
                    );

                    matchEvent.setSecond(
                            event.path("second").asShort()
                    );

                    matchEvent.setType(
                            event.path("type").path("name").asString()
                    );

                    matchEvent.setPossession(
                            event.path("possession").asShort()
                    );

                    matchEvent.setPlayPattern(
                            event.path("play_pattern").path("name").asString()
                    );

                    matchEvent.setPosition(
                            event.path("position").path("name").asString()
                    );

                    if( event.hasNonNull("location")) {
                        ArrayNode location = event.path("location").asArray();
                        matchEvent.setLocation(
                                location.isEmpty() ? null : new ArrayList<>(List.of(
                                        location.get(0).asDouble(),
                                        location.get(1).asDouble()
                                ))
                        );
                    }

                    if( event.hasNonNull("duration")) {
                        matchEvent.setDuration(
                                BigDecimal.valueOf(event.path("duration").asDouble())
                        );

                    }

                    Long team_id = event.path("possession_team").path("id").asLong();
                    Team team = teams.get(team_id);
                    if( team == null) {
                        try {
                            team = teamService.findByStatsBombId(team_id);
                            teams.put(team.getStatsbombTeamId(), team);
                        } catch (ResourceNotFoundException e) {
                            team = null;
                        }
                    }
                    matchEvent.setPossessionTeam(team);

                    team_id = event.path("team").path("id").asLong();
                    team = teams.get(team_id);
                    if( team == null) {
                        try {
                            team = teamService.findByStatsBombId(team_id);
                            teams.put(team.getStatsbombTeamId(), team);
                        } catch (ResourceNotFoundException e) {
                            team = null;
                        }
                    }
                    matchEvent.setTeam(team);

                    Long player_id = event.path("player").path("id").asLong();
                    Player player = players.get(player_id);
                    if( player == null) {
                        try {
                            player = playerService.findByStatsbombId(player_id);
                            players.put(player.getStatsbombPlayerId(), player);
                        } catch (ResourceNotFoundException e) {
                            player = null;
                        }
                    }
                    matchEvent.setPlayer(player);

                    String eventType = matchEvent.getType();
                    if ( (eventType.equals("Starting XI")) || (eventType.equals("Tactical Shift"))) {
                        matchEvent.setTypeDetails(
                                mapper.convertValue(
                                        event.path("tactics"),
                                        new TypeReference<Map<String, Object>>() {}
                                )
                        );
                    } else {
                        if ( event.has(eventType.toLowerCase() ) ) {
                            matchEvent.setTypeDetails(
                                    mapper.convertValue(
                                            event.path(eventType.toLowerCase()),
                                            new TypeReference<Map<String, Object>>() {}
                                    )
                            );
                        }
                    }

                    Map<String, Object> typeDetails = matchEvent.getTypeDetails();
                    if (typeDetails == null) {
                        typeDetails = new HashMap<>();
                    }

                    if (event.has("off_camera")) {
                        typeDetails.put("off_camera", event.path("off_camera").asBoolean());
                    }

                    if( event.has("out")) {
                        typeDetails.put("out", event.path("out").asBoolean());
                    }

                    if( event.has("under_pressure")) {
                        typeDetails.put("under_pressure", event.path("under_pressure").asBoolean());
                    }

                    if( event.hasNonNull("related_events")) {
                        ArrayNode related_events = event.path("related_events").asArray();
                        if( !related_events.isEmpty() ) {
                            List<String> relatedList = new ArrayList<>();
                            for (JsonNode eventNode : related_events) {
                                relatedList.add(eventNode.asString());
                            }
                            typeDetails.put("related_events", relatedList);
                        }

                    }

                    matchEvent.setTypeDetails(typeDetails);





                    //log.info("Event : {}", matchEvent);
                    //matchEventService.save(matchEvent);
                    events.add(matchEvent);
                }

                matchEventService.saveAll(events);

            }
            long elapsed = System.currentTimeMillis() - start;

            log.info("Processed {} in {} ms", datafile.getFilename(), elapsed);
            processedFiles++;

            if (processedFiles >= 16) {
                break;
            }
        }

        log.info("Done injecting Match events");
    }
}
