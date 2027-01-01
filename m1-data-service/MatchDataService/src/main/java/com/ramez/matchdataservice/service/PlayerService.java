package com.ramez.matchdataservice.service;

import com.ramez.matchdataservice.dto.PlayerDto;
import com.ramez.matchdataservice.exception.ResourceNotFoundException;
import com.ramez.matchdataservice.interfaces.IPlayerService;
import com.ramez.matchdataservice.model.Player;
import com.ramez.matchdataservice.repository.PlayerRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PlayerService implements IPlayerService {

    private PlayerRepo playerRepo;

    @Override
    public Player findByStatsbombId(Long statsbombId) {
        return playerRepo.findByStatsbombPlayerId(statsbombId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
    }

    @Override
    public Player save(Player player) {

        Optional<Player> p = playerRepo.findByStatsbombPlayerId(player.getStatsbombPlayerId());

        if (p.isPresent()) {
            Player existing = p.get();
            existing.setPlayerName(player.getPlayerName());
            existing.setPlayerCountry(player.getPlayerCountry());
            existing.setPlayerNickname(player.getPlayerNickname());

            return playerRepo.save(existing);
        }

        return playerRepo.save(player);
    }

    @Override
    public List<PlayerDto> searchPlayers(String search) {

        List<Player> players = playerRepo.findByPlayerNameContainingIgnoreCase(search);

        return players.stream().map(PlayerDto::new).toList();
    }
}
