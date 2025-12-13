/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.turnamen.catur.service;

import com.turnamen.catur.repository.MatchRepository;
import com.turnamen.catur.repository.PlayerRepository;
import com.turnamen.catur.model.Player;
import com.turnamen.catur.model.Match;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Raka
 */

@Service
public class PlayerService {

    @Autowired
    private PlayerRepository repository;
    
    @Autowired
    private MatchRepository matchRepository;
    

    public List<Player> getAllPlayers() {
        return repository.findAll();
    }

    public Player getPlayerById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Player savePlayer(Player player) {
        return repository.save(player);
    }

    public Player updatePlayer(Long id, Player updatedDetails) {
        Optional<Player> existingPlayerOpt = repository.findById(id);

        if (existingPlayerOpt.isPresent()) {
            Player existingPlayer = existingPlayerOpt.get();
            
            existingPlayer.setName(updatedDetails.getName());
            existingPlayer.setAge(updatedDetails.getAge());
            existingPlayer.setEloRating(updatedDetails.getEloRating());

            return repository.save(existingPlayer);
        } else {
            return null;
        }
    }

    public void deletePlayer(Long id) {
        repository.deleteById(id);
    }
    
    public List<Player> searchPlayers(String keyword) {
        return repository.findByNameContainingIgnoreCase(keyword);
    }
    
    public void recordMatchResult(Player white, Player black, String result) {
        Match match = new Match(white, black, result);
        matchRepository.save(match);

        int ratingChange = 10; 

        if (result.equals("1-0")) {
            white.setEloRating(white.getEloRating() + ratingChange);
            black.setEloRating(black.getEloRating() - ratingChange);
        } else if (result.equals("0-1")) {
            white.setEloRating(white.getEloRating() - ratingChange);
            black.setEloRating(black.getEloRating() + ratingChange);
        } else {
            
        }

        repository.save(white);
        repository.save(black);
    }
    
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }
}