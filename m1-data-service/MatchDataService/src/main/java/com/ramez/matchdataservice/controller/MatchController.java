package com.ramez.matchdataservice.controller;

import com.ramez.matchdataservice.dto.ErrorDto;
import com.ramez.matchdataservice.dto.MatchEventDto;
import com.ramez.matchdataservice.dto.MatchResponseDto;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchEventService;
import com.ramez.matchdataservice.interfaces.IMatchService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;

@RestController
@RequestMapping("/api/matches")
@AllArgsConstructor
@Slf4j
public class MatchController {

    private final IMatchService matchService;
    private final IMatchEventService matchEventService;

    @GetMapping
    public ResponseEntity<Page<MatchResponseDto>> getMatches(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) String competitionName,
            @RequestParam(required = false) String seasonName,
            @RequestParam(required = false) String teamName,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        Page<MatchResponseDto> page = matchService.findAll(
                date,
                competitionName,
                seasonName,
                teamName,
                pageable
        );
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") Long matchId){
        try {
            MatchResponseDto match =  matchService.findById(matchId);
            return new ResponseEntity<>(match, HttpStatus.OK) ;
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(new ErrorDto("Match not found"), HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}/events")
    public ResponseEntity<?> getMatchEvents(
            @PathVariable("id") Long matchId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) Short period,
            @RequestParam(required = false) Short startMinute,
            @RequestParam(required = false) Short endMinute,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ){
        Page<MatchEventDto> events = matchEventService.findByMatchId( matchId, eventType, period, startMinute, endMinute, pageable);

        return  new ResponseEntity<>(events, HttpStatus.OK);
    }
}
