# 🏆 Turnamen Catur (Chess Tournament Manager)

A desktop application to manage chess players, pairings, and match history. Built with Java Spring Boot and Swing.

## 🚀 Features
* **Player Management:** Add, Update, Delete, and Search players.
* **Matchmaking:** Automatically pair players based on ELO ratings.
* **ELO System:** Automatically updates player ratings based on match results (Win/Loss/Draw).
* **Match History:** View and export match logs to text files.
* **Data Persistence:** Saves all data to a MySQL database.

## 🛠️ Tech Stack
* **Language:** Java 25 (OpenJDK)
* **Framework:** Spring Boot 3
* **GUI:** Java Swing (FlatLaf/System Look & Feel)
* **Database:** MySQL
* **Build Tool:** Maven

## ⚙️ Setup & Installation

1.  **Clone the Repository**
    ```bash
    git clone https://github.com/RakaPratama8/turnamen-catur.git
    cd turnamen-catur
    ```

2.  **Configure Database**
    * Start MySQL (via XAMPP or Workbench).
    * Create a database named `turnamen_db`.
    * Check `src/main/resources/application.properties` if your username/password differs from `root`/``(empty).

3.  **Build and Run**
    * Using Maven wrapper (if available) or your IDE:
    ```bash
    mvn spring-boot:run
    ```

## 📝 License
This project is open source.