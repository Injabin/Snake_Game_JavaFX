# Snake Game - JavaFX Edition 🐍

A classic, high-performance Snake game built using **JavaFX**. This project focuses on efficient game-loop management, coordinate-based collision detection, and dynamic UI rendering.

---

## 🚀 Overview

This application brings the nostalgic Snake experience to the desktop using modern Java. It features a responsive grid system where the snake grows as it consumes food, with increasing difficulty as the player progresses.

## ✨ Key Features

* **Smooth Movement:** Frame-based movement logic for precise control.
* **Dynamic Growth:** The snake body expands and tracks coordinates accurately using a Linked List or Array structure.
* **Collision Detection:** * **Wall Collision:** Detects when the snake hits the boundary.
    * **Self-Collision:** Game over logic if the snake intersects its own body.
* **Score Tracking:** Real-time scoring system that updates as you play.
* **Game Loop:** Powered by JavaFX `AnimationTimer` or `Timeline` for consistent tick-rates.

## 🛠️ Tech Stack

* **Language:** Java 17+
* **Framework:** JavaFX
* **Graphics:** Canvas API / Grid-based Node management
* **Version Control:** Git & GitHub

## 📂 Project Structure

* `src/main/java`: Game engine, Snake logic, and Input handling.
* `src/main/resources`: FXML and CSS for the game menu and styling.
* `screenshots/`: Visual previews of the gameplay.

## ⚙️ Installation & Setup

1.  **Clone the Repository:**
    ```bash
    git clone [https://github.com/Injabin/Snake_Game_JavaFX.git](https://github.com/Injabin/Snake_Game_JavaFX.git)
    ```
2.  **Open in IntelliJ:**
    * Make sure the JavaFX SDK is correctly mapped in your Project Settings.
3.  **Controls:**
    * Use the **Arrow Keys** (UP, DOWN, LEFT, RIGHT) or **WASD** to control the snake.
4.  **Run:**
    * Launch `Main.java` to start the game.

## 📸 Gameplay Preview
![Logo](preview/snake.png)
![Start Game](preview/s1.png)
![Snake Gameplay](preview/s2.png)

---
**Developed with 🐍 by [Injabin](https://github.com/Injabin)**