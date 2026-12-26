package com.ramez.matchdataservice.interfaces;

import com.ramez.matchdataservice.model.LineupEntry;
import com.ramez.matchdataservice.model.LineupPosition;

import java.util.Set;

public interface ILineupEntryService {

    LineupEntry save(LineupEntry entry, Set<LineupPosition> positions);
}
