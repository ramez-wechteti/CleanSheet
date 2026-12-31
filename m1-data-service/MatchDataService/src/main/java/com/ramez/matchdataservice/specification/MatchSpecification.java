package com.ramez.matchdataservice.specification;

import com.ramez.matchdataservice.model.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class MatchSpecification {
    private MatchSpecification() {}

    public static Specification<Match>  hasDate(LocalDate date) {
        return (root, query, cb) -> date == null ? null : cb.equal(root.get("matchDate"), date);
    }

    public static Specification<Match> hasCompetitionName(String competitionName) {
        return (root, query, cb) -> {
            if (competitionName == null || competitionName.isBlank()) {
                return null;
            }

            // Avoid adding JOINs during Hibernate's count query when paginating
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.distinct(true);
            }

            Join<Match, CompetitionSeason> competitionSeasonJoin = root.join("competitionSeason", JoinType.INNER);
            Join<CompetitionSeason, Competition> competitionJoin = competitionSeasonJoin.join("competition", JoinType.INNER);

            return cb.equal(
                    cb.lower(competitionJoin.get("competitionName")),
                    competitionName.trim().toLowerCase()
            );
        };
    }

    public static Specification<Match> hasSeasonName(String seasonName) {

        return (root, query, cb) -> {
            if (seasonName == null || seasonName.isBlank()) {
                return null;
            }

            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.distinct(true);
            }

            Join<Match, CompetitionSeason> competitionSeasonJoin = root.join("competitionSeason", JoinType.INNER);
            Join<CompetitionSeason, Season> seasonJoin = competitionSeasonJoin.join("season", JoinType.INNER);

            return cb.equal(
                    cb.lower(seasonJoin.get("seasonName")),
                    seasonName.trim().toLowerCase()
            );

        };
    }

    public static Specification<Match> hasTeam(String team) {

        return (root, query, cb) -> {
            if (team == null || team.isBlank()) {
                return null;
            }

            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.distinct(true);
            }

            //Join<Match, Team> teamJoin = root.join("team", JoinType.INNER);

            return  cb.or(
                    cb.equal(
                            cb.lower(root.get("homeTeam").get("teamName")),
                            team.trim().toLowerCase()
                    ),
                    cb.equal(
                            cb.lower(root.get("awayTeam").get("teamName")),
                            team.trim().toLowerCase()
                    )
            );

        };


    }
}
