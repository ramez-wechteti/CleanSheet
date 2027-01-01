package com.ramez.matchdataservice.controller;

import com.ramez.matchdataservice.dto.PlayerDto;
import com.ramez.matchdataservice.interfaces.IPlayerService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@AllArgsConstructor
@Slf4j
public class PlayerController {

    private final IPlayerService playerService;

    @GetMapping
    public ResponseEntity<?> findPlayers(@RequestParam(required = false) String search) {

        List<PlayerDto> players = playerService.searchPlayers(search);

        return new ResponseEntity<>(players, HttpStatus.OK);
    }
}
