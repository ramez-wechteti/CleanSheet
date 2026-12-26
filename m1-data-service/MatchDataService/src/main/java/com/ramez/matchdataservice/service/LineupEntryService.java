package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.interfaces.ILineupEntryService;
import com.ramez.matchdataservice.model.LineupEntry;
import com.ramez.matchdataservice.model.LineupPosition;
import com.ramez.matchdataservice.repository.LineupEntryRepo;
import com.ramez.matchdataservice.repository.LineupPositionRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class LineupEntryService implements ILineupEntryService {

    //private final LineupPositionRepo lineupPositionRepo;
    private final LineupEntryRepo lineupEntryRepo;

    @Override
    @Transactional
    public LineupEntry save(LineupEntry entry, Set<LineupPosition> positions) {

        Optional<LineupEntry> lineup = lineupEntryRepo.findByMatchAndTeamAndPlayer(
                entry.getMatch(),
                entry.getTeam(),
                entry.getPlayer()
        );

        if (lineup.isPresent()) {
            LineupEntry existing = lineup.get();

            existing.setJerseyNumber(entry.getJerseyNumber());
            existing.setIsStarter(entry.getIsStarter());

            existing.getLineupPositions().clear();

            for (LineupPosition position : positions) {
                existing.addLineupPosition(position);
            }


            return  lineupEntryRepo.save(existing);
        }

        for (LineupPosition position : positions) {
            entry.addLineupPosition(position);
        }

        return lineupEntryRepo.save(entry);
    }
}
