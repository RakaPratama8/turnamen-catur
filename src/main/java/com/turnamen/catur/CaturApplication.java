package com.turnamen.catur;

import com.turnamen.catur.view.PlayerFrame;
import com.turnamen.catur.service.PlayerService;
import com.turnamen.catur.model.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 *
 * @author Raka
 */

@SpringBootApplication
public class CaturApplication implements CommandLineRunner {

    @Autowired
    private PlayerService playerService;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "false");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {}
        new SpringApplicationBuilder(CaturApplication.class)
                .headless(false)
                .run(args);
    }

    @Override
    public void run(String... args) throws Exception {
        if (playerService.getAllPlayers().isEmpty()) {
            System.out.println("Database is empty. Adding dummy players...");
            playerService.savePlayer(new Player("Magnus Carlsen", 32, 2852));
            playerService.savePlayer(new Player("Hikaru Nakamura", 35, 2788));
            playerService.savePlayer(new Player("Ian Nepomniachtchi", 32, 2773));
        }

        SwingUtilities.invokeLater(() -> {
            PlayerFrame frame = new PlayerFrame(playerService);
            frame.setVisible(true);
        });
    }
}