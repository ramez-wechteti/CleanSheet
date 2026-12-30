package com.ramez.matchdataservice.dto;

import com.ramez.matchdataservice.model.LineupPosition;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * DTO for {@link com.ramez.matchdataservice.model.LineupPosition}
 */
public record LineupPositionDto(@NotNull String position, String fromTime, String toTime, Short fromPeriod,
                                Short toPeriod, String startReason, String endReason) implements Serializable {
    public LineupPositionDto(LineupPosition lineupPosition) {
        this(lineupPosition.getPosition(), lineupPosition.getFromTime(),
                lineupPosition.getToTime(), lineupPosition.getFromPeriod(),
                lineupPosition.getToPeriod(), lineupPosition.getStartReason(),
                lineupPosition.getEndReason());
    }
}