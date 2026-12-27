package com.ramez.matchdataservice.ingestion;

import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.ILineupEntryService;
import com.ramez.matchdataservice.interfaces.IMatchService;
import com.ramez.matchdataservice.interfaces.IPlayerService;
import com.ramez.matchdataservice.interfaces.ITeamService;
import com.ramez.matchdataservice.model.*;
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
import java.util.*;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "ingested.player.ingestion",
        name = "service",
        havingValue = "false"
)
@Order(4)
public class PlayerLineupIngestionService implements ApplicationRunner {

    private final IPlayerService  playerService;
    private final IMatchService matchService;
    private final ITeamService  teamService;
    private final ILineupEntryService lineupEntryService;
    private final JsonMapper mapper;
    private final ResourcePatternResolver resolver;

    public PlayerLineupIngestionService(
            IPlayerService playerService,
            IMatchService matchService,
            ITeamService teamService,
            ILineupEntryService lineupEntryService,
            JsonMapper mapper,
            ResourcePatternResolver resolver
    ) {
        this.playerService = playerService;
        this.matchService = matchService;
        this.teamService = teamService;
        this.lineupEntryService = lineupEntryService;
        this.mapper = mapper;
        this.resolver = resolver;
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

        log.info("Starting the injection of Lineup with its players and their positions...");
        Resource[] files = resolver.getResources("classpath*:data/lineups/*.json");

        Map<Long, Player> players = new HashMap<>();

        for(Resource datafile : files) {
            if (!datafile.isReadable()) {
                continue;
            }

            try (InputStream in = datafile.getInputStream()) {
                JsonNode jsonData = mapper.readTree(in);

                if (!jsonData.isArray()) {
                    continue;
                }

                Long matchStatsbomid = Long.valueOf(
                        Objects.requireNonNull(getBaseName(datafile))
                );
                Match match = new Match();
                try {
                    match = matchService.findByStatsbombid(matchStatsbomid);
                } catch (ResourceNotFoundException e) {
                    continue;
                }

                log.info("Match {} : ", match);
                for (JsonNode item : jsonData) {
                    Team team = teamService.findByStatsBombId(
                            item.path("team_id").asLong()
                    );


                    for(JsonNode lineup: item.path("lineup").asArray()) {

                        LineupEntry lineupEntry = new LineupEntry();
                        lineupEntry.setTeam(team);
                        lineupEntry.setMatch(match);

                        Player player = new Player();
                        player.setStatsbombPlayerId(lineup.path("player_id").asLong());
                        player.setPlayerName(lineup.path("player_name").asString());
                        player.setPlayerNickname(readNullableString(lineup, "player_nickname"));
                        //player.setPlayerNickname(lineup.path("player_nickname").asString());
                        player.setPlayerCountry(readNullableString(lineup.path("country"), "name"));
                        //player.setPlayerCountry(lineup.path("country").path("name").asString());

                        Player savedPlayer = players.get(player.getStatsbombPlayerId());
                        if(savedPlayer == null) {
                            savedPlayer = playerService.save(player);
                            players.put(savedPlayer.getStatsbombPlayerId(), savedPlayer);

                        }

                        //saving a player instance
                        //Player savedPlayer = playerService.save(player);
                        //log.info("Saving this player {} : ", savedPlayer);

                        lineupEntry.setPlayer(savedPlayer);
                        lineupEntry.setJerseyNumber(lineup.path("jersey_number").asInt());
//                        lineupEntry.setIsStarter(
//                                lineup.path("positions").path(0).path("start_reason").asString().equals("Starting XI") ? Boolean.TRUE: Boolean.FALSE
//                        );
                        lineupEntry.setIsStarter(Boolean.FALSE);

                        Set<LineupPosition> positions = new HashSet<LineupPosition>();

                        for (JsonNode position: lineup.path("positions").asArray()) {
                            LineupPosition lineupPosition = new LineupPosition();
                            lineupPosition.setStatsbombId(position.path("position_id").asLong());
                            lineupPosition.setPosition(position.path("position").asString());
                            lineupPosition.setFromTime(position.path("from").asString());
                            lineupPosition.setToTime(readNullableString(position, "to"));
                            //lineupPosition.setToTime(position.path("to").asString());
                            lineupPosition.setFromPeriod(position.path("from_period").asShort());
                            lineupPosition.setToPeriod(readNullableShort(position, "to_period"));
                            //lineupPosition.setToPeriod(position.path("to_period").asShort());
                            String start_reason =  position.path("start_reason").asString();
                            lineupPosition.setStartReason(start_reason);
                            if(start_reason.equals("Starting XI")) {
                                lineupEntry.setIsStarter(Boolean.TRUE);
                            }
                            lineupPosition.setEndReason(position.path("end_reason").asString());

                            positions.add(lineupPosition);
                        }

                        lineupEntryService.save(lineupEntry,  positions);
//                        log.info("lineup {} : ", lineupEntry);
//                        log.info("positions {} : ", positions);
                    }
                    //log.info("Item: {} ",  item);
                }
            }

        }

        log.info("Done Injecting");


    }

    private static Short readNullableShort(JsonNode parent, String fieldName) {
        JsonNode node = parent.path(fieldName);
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        return node.isNumber()
                ? node.shortValue()
                : Short.parseShort(node.asString().trim());
    }

    private static String readNullableString(JsonNode parent, String fieldName) {
        JsonNode node = parent.path(fieldName);
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        return node.asString();
    }
}
