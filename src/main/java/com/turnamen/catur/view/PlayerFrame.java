/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.turnamen.catur.view;
import com.turnamen.catur.service.PlayerService;
import com.turnamen.catur.model.Player;
import com.turnamen.catur.model.Match;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

import java.awt.Taskbar;
import java.awt.Toolkit;
import java.net.URL;

/**
 *
 * @author Raka
 */

public class PlayerFrame extends JFrame {

    private final PlayerService playerService;
    
    private JTable table;
    private DefaultTableModel tableModel;
    private JTable matchTable;
    private DefaultTableModel matchModel;

    public PlayerFrame(PlayerService playerService) {
        this.playerService = playerService;
        initComponents();
        setAppIcon();
        loadData();
        loadMatchData();
    }

    private void initComponents() {
        setTitle("Turnamen Catur \"Christiano Azhar\" - Manager");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();

        JPanel playerPanel = createPlayerPanel();
        tabbedPane.addTab("Manage Players", playerPanel);

        JPanel matchPanel = createMatchPanel();
        tabbedPane.addTab("Match History", matchPanel);

        add(tabbedPane);
        
        tabbedPane.addChangeListener(e -> {
            loadData();
            loadMatchData();
        });
    }
    
    private JPanel createPlayerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel searchPanel = new JPanel();
        JTextField searchField = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnReset = new JButton("Reset");
        
        btnSearch.addActionListener(e -> loadData(searchField.getText()));
        btnReset.addActionListener(e -> { searchField.setText(""); loadData(null); });
        
        searchPanel.add(new JLabel("Find Player:"));
        searchPanel.add(searchField);
        searchPanel.add(btnSearch);
        searchPanel.add(btnReset);
        panel.add(searchPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Name", "Age", "ELO Rating"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        styleTable(table);
        
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnAdd = new JButton("Add Player");
        JButton btnUpdate = new JButton("Update Selected");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnMatch = new JButton("Generate Pairings");

        btnRefresh.addActionListener(e -> loadData());
        btnAdd.addActionListener(e -> addPlayer());
        btnUpdate.addActionListener(e -> updatePlayer());
        btnDelete.addActionListener(e -> deletePlayer());
        btnMatch.addActionListener(e -> generatePairings());

        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(btnMatch);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createMatchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] columns = {"ID", "Date", "White Player", "Black Player", "Result"};
        matchModel = new DefaultTableModel(columns, 0);
        matchTable = new JTable(matchModel);
        styleTable(matchTable);
        
        panel.add(new JScrollPane(matchTable), BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel();
        
        JButton btnRefresh = new JButton("Refresh History");
        btnRefresh.addActionListener(e -> loadMatchData());
        
        JButton btnExport = new JButton("Export to .txt");
        btnExport.addActionListener(e -> exportToTextFile());
        
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnExport);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }
    
    private void loadMatchData() {
        matchModel.setRowCount(0);
        List<Match> matches = playerService.getAllMatches();

        for (Match m : matches) {
            matchModel.addRow(new Object[]{
                m.getId(),
                m.getMatchDate().toLocalDate(),
                m.getWhitePlayer().getName() + " (" + m.getWhitePlayer().getEloRating() + ")",
                m.getBlackPlayer().getName() + " (" + m.getBlackPlayer().getEloRating() + ")",
                m.getResult()
            });
        }
    }

    private void loadData() {
        loadData(null);
    }
    
    private void loadData(String keyword) {
        tableModel.setRowCount(0);
        
        List<Player> players;
        if (keyword == null || keyword.isEmpty()) {
            players = playerService.getAllPlayers();
        } else {
            players = playerService.searchPlayers(keyword);
        }
        
        for (Player p : players) {
            tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getAge(), p.getEloRating()});
        }
    }
    
    private void addPlayer() {
        Player newPlayer = showPlayerForm(null);

        if (newPlayer != null) {
            playerService.savePlayer(newPlayer);
            loadData();
            JOptionPane.showMessageDialog(this, "Player added successfully!");
        }
    }

    private void updatePlayer() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a player to update.");
            return;
        }

        Long id = (Long) tableModel.getValueAt(selectedRow, 0);

        Player existingPlayer = playerService.getPlayerById(id);

        Player updatedDetails = showPlayerForm(existingPlayer);

        if (updatedDetails != null) {
            playerService.updatePlayer(id, updatedDetails);
            loadData();
            JOptionPane.showMessageDialog(this, "Player updated successfully!");
        }
    }

    private void deletePlayer() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a player to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this player?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Long id = (Long) tableModel.getValueAt(selectedRow, 0);
            playerService.deletePlayer(id);
            loadData();
            JOptionPane.showMessageDialog(this, "Player deleted!");
        }
    }
    
    private void generatePairings() {
        List<Player> players = playerService.getAllPlayers();
        if (players.size() < 2) return;

        players.sort((p1, p2) -> p2.getEloRating().compareTo(p1.getEloRating()));

        for (int i = 0; i < players.size(); i += 2) {
            if (i + 1 < players.size()) {
                Player white = players.get(i);
                Player black = players.get(i + 1);

                JPanel panel = new JPanel();
                panel.add(new JLabel(white.getName() + " (White) vs " + black.getName() + " (Black)"));
                
                String[] options = {"White Wins (1-0)", "Draw (0.5-0.5)", "Black Wins (0-1)", "Skip"};
                int choice = JOptionPane.showOptionDialog(this, panel, 
                        "Record Match Result",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, options, options[0]);

                String result = "";
                switch (choice) {
                    case 0 -> result = "1-0";
                    case 1 -> result = "0.5-0.5";
                    case 2 -> result = "0-1";
                    default -> {
                        continue;
                    }
                }

                playerService.recordMatchResult(white, black, result);
            }
        }
        
        loadData(); 
        JOptionPane.showMessageDialog(this, "Tournament Round Complete! Ratings Updated.");
    }
    
    private void exportToTextFile() {
        // 1. Open a "Save As" Dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Match History");
        fileChooser.setSelectedFile(new File("tournament_history.txt")); // Default name

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure it ends with .txt
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }

            // 2. Write the data
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                
                // Write Header
                writer.write("=========================================");
                writer.newLine();
                writer.write("       TURNAMEN CATUR - MATCH HISTORY    ");
                writer.newLine();
                writer.write("=========================================");
                writer.newLine();
                writer.newLine();

                // Write Rows
                List<Match> matches = playerService.getAllMatches();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

                for (Match m : matches) {
                    String line = String.format("Date: %s | %s vs %s | Result: %s",
                            m.getMatchDate().format(formatter),
                            m.getWhitePlayer().getName(),
                            m.getBlackPlayer().getName(),
                            m.getResult()
                    );
                    writer.write(line);
                    writer.newLine();
                }

                writer.write("=========================================");
                writer.newLine();
                writer.write("Total Matches: " + matches.size());
                
                JOptionPane.showMessageDialog(this, "Export Successful!\nSaved to: " + fileToSave.getAbsolutePath());
                
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private Player showPlayerForm(Player existingPlayer) {
        JTextField nameField = new JTextField(existingPlayer != null ? existingPlayer.getName() : "");
        JTextField ageField = new JTextField(existingPlayer != null ?String.valueOf(existingPlayer.getAge()) : "");
        JTextField eloField = new JTextField(existingPlayer != null ? String.valueOf(existingPlayer.getEloRating()) : "");

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Age:"));
        panel.add(ageField);
        panel.add(new JLabel("ELO Rating:"));
        panel.add(eloField);

        int result = JOptionPane.showConfirmDialog(this, panel, 
                existingPlayer == null ? "Add New Player" : "Update Player", 
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name cannot be empty!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }

                Integer age = Integer.valueOf(ageField.getText());
                Integer elo = Integer.valueOf(eloField.getText());

                if (age < 5 || age > 100) {
                    JOptionPane.showMessageDialog(this, "Age must be between 5 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                if (elo < 0 || elo > 3000) {
                    JOptionPane.showMessageDialog(this, "ELO Rating must be between 0 and 3000.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }

                return new Player(name, age, elo);

            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid Number Format! Age and ELO must be whole numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        return null;
    }
    
    private void styleTable(JTable table) {
        table.setRowHeight(25);
        
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
    }
    
    private void setAppIcon() {
    URL iconURL = getClass().getResource("/icon.png");

    if (iconURL != null) {
        Image icon = Toolkit.getDefaultToolkit().getImage(iconURL);

        setIconImage(icon);

        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                taskbar.setIconImage(icon);
            }
        }
    } else {
        System.err.println("Icon image not found! Check src/main/resources/icon.png");
    }
}
}