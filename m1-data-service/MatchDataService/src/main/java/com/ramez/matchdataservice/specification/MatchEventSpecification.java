package com.ramez.matchdataservice.specification;

import com.ramez.matchdataservice.model.MatchEvent;
import org.springframework.data.jpa.domain.Specification;

public final class MatchEventSpecification {
    private MatchEventSpecification() {}

    public static Specification<MatchEvent> hasMatch(Long matchId) {
        if(matchId == null) {
            return null;
        }
        return (root, query, cb) ->
                cb.equal(root.get("match").get("id"), matchId);
    }

    public static Specification<MatchEvent> hasType(String eventType) {

        if (eventType == null || eventType.isBlank()) {
            return null;
        }

        return (root, query, cb) -> eventType == null ? null : cb.equal(root.get("type"), eventType);

    }

    public static Specification<MatchEvent> hasPeriod(Short period) {
        if (period == null ) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("period"), period);
    }

    public static Specification<MatchEvent> rangeMinutes(Short startMinute,  Short endMinute) {
        if (startMinute == null || endMinute == null) {
            return null;
        }

        return ((root, query, cb) -> cb.between(root.get("minute"), startMinute, endMinute) );
    }
}
