/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.turnamen.catur.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 *
 * @author Raka
 */

@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "white_player_id")
    private Player whitePlayer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "black_player_id")
    private Player blackPlayer;

    private String result; 
    
    private LocalDateTime matchDate;

    public Match() {}

    public Match(Player whitePlayer, Player blackPlayer, String result) {
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.result = result;
        this.matchDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Player getWhitePlayer() { return whitePlayer; }
    public Player getBlackPlayer() { return blackPlayer; }
    public String getResult() { return result; }
    public LocalDateTime getMatchDate() { return matchDate; }
    
    public void setResult(String result) { this.result = result; }
}
