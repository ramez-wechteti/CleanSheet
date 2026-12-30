package com.ramez.matchdataservice.controller;

import com.ramez.matchdataservice.dto.ErrorDto;
import com.ramez.matchdataservice.dto.MatchResponseDto;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IMatchService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches")
@AllArgsConstructor
@Slf4j
public class MatchController {

    private final IMatchService matchService;

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") Long matchId){
        try {
            MatchResponseDto match =  matchService.findById(matchId);
            return new ResponseEntity<>(match, HttpStatus.OK) ;
        } catch (ResourceNotFoundException e) {
            return new ResponseEntity<>(new ErrorDto("Match not found"), HttpStatus.NOT_FOUND);
        }
    }
}
