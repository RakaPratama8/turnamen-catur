/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.turnamen.catur.repository;

import com.turnamen.catur.model.Player;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Raka
 */
public interface PlayerRepository extends JpaRepository<Player, Long>{
    List<Player> findByNameContainingIgnoreCase(String name);
}
