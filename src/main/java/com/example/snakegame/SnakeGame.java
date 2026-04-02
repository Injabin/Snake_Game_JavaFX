package com.example.snakegame;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.*;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends Application {
    private static final int WIDTH = 1050; // Fixed window width
    private static final int HEIGHT = 1000; // Fixed window height
    private static final int TILE_SIZE = 20; // Size of each tile
    private static final int ROWS = (HEIGHT - 100) / TILE_SIZE; // Adjusted for score panel
    private static final int COLS = WIDTH / TILE_SIZE;
    private LinkedList<int[]> snake = new LinkedList<>();
    private int[] food = new int[2];
    private String direction = "RIGHT";
    private boolean running = true;
    private boolean paused = false;
    private int score = 0;
    private int highScore = 0;

    private Timeline timeline;
    private GraphicsContext gc;
    private Canvas gameCanvas;
    private HBox scorePanel;
    private BorderPane root;
    private Stage primaryStage;
    private Scene gameScene;
    private Scene menuScene;

    private static final String HIGH_SCORE_FILE = "highscore.txt";

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        loadHighScore(); // Load high score from file
        showStartMenu();

        // Set the game icon
        Image icon = new Image(getClass().getResourceAsStream("/snake.png"));
        primaryStage.getIcons().add(icon);
    }

    private void showStartMenu() {
        VBox menu = new VBox(20);
        menu.setAlignment(Pos.CENTER);
        menu.setBackground(new Background(new BackgroundFill(Color.rgb(30, 30, 30), null, null)));

        Text title = new Text("Snake Game");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        title.setFill(Color.LIMEGREEN);

        Button startButton = createMenuButton("Start Game");
        startButton.setOnAction(e -> startGame());

        Button resumeButton = createMenuButton("Resume Game");
        resumeButton.setDisable(true); // Disabled by default
        resumeButton.setOnAction(e -> resumeGame());

        Button exitButton = createMenuButton("Exit");
        exitButton.setOnAction(e -> System.exit(0));

        menu.getChildren().addAll(title, startButton, resumeButton, exitButton);

        menuScene = new Scene(menu, WIDTH, HEIGHT);
        menuScene.setFill(Color.rgb(30, 30, 30));
        primaryStage.setScene(menuScene);
        primaryStage.setTitle("Snake Game - Start Menu");
        primaryStage.setResizable(false); // Make window non-resizable
        primaryStage.show();
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-background-color: limegreen; -fx-text-fill: white; -fx-padding: 10 20;");
        button.setOnMouseEntered(e -> button.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-background-color: darkgreen; -fx-text-fill: white; -fx-padding: 10 20;"));
        button.setOnMouseExited(e -> button.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-background-color: limegreen; -fx-text-fill: white; -fx-padding: 10 20;"));
        return button;
    }

    private void startGame() {
        initializeGame();
        setupGameScreen();
    }

    private void resumeGame() {
        paused = false;
        primaryStage.setScene(gameScene);
        timeline.play();
    }

    private void setupGameScreen() {
        root = new BorderPane();
        gameCanvas = new Canvas(WIDTH, HEIGHT - 100); // Adjusted for score panel
        gc = gameCanvas.getGraphicsContext2D();

        scorePanel = new HBox(20);
        scorePanel.setAlignment(Pos.CENTER);
        scorePanel.setStyle("-fx-padding: 10; -fx-background-color: rgba(30, 30, 30, 0.8);");

        Text scoreLabel = createScoreLabel("Score: " + score);
        Text highScoreLabel = createScoreLabel("High Score: " + highScore);
        scorePanel.getChildren().addAll(scoreLabel, highScoreLabel);

        root.setCenter(gameCanvas);
        root.setTop(scorePanel);

        gameScene = new Scene(root, WIDTH, HEIGHT);
        gameScene.setFill(Color.rgb(30, 30, 30));
        gameScene.setOnKeyPressed(e -> handleKeyPress(e.getCode()));

        timeline = new Timeline(new KeyFrame(Duration.millis(100), e -> gameLoop()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        primaryStage.setScene(gameScene);
        primaryStage.setTitle("Snake Game");
        primaryStage.setResizable(false); // Make window non-resizable
        primaryStage.show();

        // Enable Resume Button after game starts
        ((Button) ((VBox) menuScene.getRoot()).getChildren().get(2)).setDisable(false);
    }

    private void initializeGame() {
        snake.clear();
        // Start with 3 segments to make the snake 3x bigger
        snake.add(new int[]{5, 5}); // Head
        snake.add(new int[]{4, 5}); // Middle segment
        snake.add(new int[]{3, 5}); // Tail
        spawnFood();
        direction = "RIGHT";
        running = true;
        paused = false;
        score = 0;
        updateScorePanel();
    }

    private void spawnFood() {
        Random rand = new Random();
        boolean validPosition;
        do {
            food[0] = rand.nextInt(COLS);
            food[1] = rand.nextInt(ROWS);
            validPosition = true;
            for (int[] segment : snake) {
                if (food[0] == segment[0] && food[1] == segment[1]) {
                    validPosition = false;
                    break;
                }
            }
        } while (!validPosition);
    }

    private void gameLoop() {
        if (!running || paused) return;

        int[] head = snake.getFirst().clone();

        switch (direction) {
            case "UP" -> head[1] = (head[1] - 1 + ROWS) % ROWS;
            case "DOWN" -> head[1] = (head[1] + 1) % ROWS;
            case "LEFT" -> head[0] = (head[0] - 1 + COLS) % COLS;
            case "RIGHT" -> head[0] = (head[0] + 1) % COLS;
        }

        if (collidesWithBody(head)) {
            running = false;
            if (score > highScore) {
                highScore = score;
                saveHighScore(); // Save new high score to file
            }
            updateScorePanel();
            return;
        }

        snake.addFirst(head);
        if (head[0] == food[0] && head[1] == food[1]) {
            spawnFood();
            score++;
            increaseSpeed();
            updateScorePanel();
        } else {
            snake.removeLast();
        }

        draw();
    }

    private void handleKeyPress(KeyCode code) {
        if (code == KeyCode.UP && !direction.equals("DOWN")) direction = "UP";
        if (code == KeyCode.DOWN && !direction.equals("UP")) direction = "DOWN";
        if (code == KeyCode.LEFT && !direction.equals("RIGHT")) direction = "LEFT";
        if (code == KeyCode.RIGHT && !direction.equals("LEFT")) direction = "RIGHT";
        if (code == KeyCode.R && !running) initializeGame();
        if (code == KeyCode.P) togglePause();
        if (code == KeyCode.ESCAPE) returnToMenu();
    }

    private void togglePause() {
        paused = !paused;
        if (paused) {
            timeline.pause();
        } else {
            timeline.play();
        }
    }

    private void returnToMenu() {
        paused = true;
        timeline.pause();
        primaryStage.setScene(menuScene);
    }

    private boolean collidesWithBody(int[] head) {
        for (int i = 1; i < snake.size(); i++) {
            if (head[0] == snake.get(i)[0] && head[1] == snake.get(i)[1]) return true;
        }
        return false;
    }

    private void increaseSpeed() {
        timeline.setRate(1 + score * 0.1);
    }

    private void updateScorePanel() {
        if (scorePanel != null) {
            scorePanel.getChildren().clear();
            scorePanel.getChildren().addAll(
                    createScoreLabel("Score: " + score),
                    createScoreLabel("High Score: " + highScore)
            );
        }
    }

    private Text createScoreLabel(String text) {
        Text label = new Text(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        label.setFill(Color.LIMEGREEN);
        return label;
    }

    private void draw() {
        // Draw Background Grid
        gc.setFill(Color.rgb(20, 20, 20));
        gc.fillRect(0, 0, WIDTH, HEIGHT - 100); // Adjusted for score panel
        gc.setStroke(Color.rgb(40, 40, 40));
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                gc.strokeRect(i * TILE_SIZE, j * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        // Draw Food (Circular Fruit)
        gc.setFill(Color.RED);
        gc.fillOval(food[0] * TILE_SIZE, food[1] * TILE_SIZE, TILE_SIZE, TILE_SIZE);

        // Draw Snake (Rounded Body and Head)
        for (int i = 0; i < snake.size(); i++) {
            int[] segment = snake.get(i);
            gc.setFill(Color.LIMEGREEN);
            // Make the snake segments slightly larger for a thicker appearance
            gc.fillRoundRect(segment[0] * TILE_SIZE, segment[1] * TILE_SIZE, TILE_SIZE, TILE_SIZE, 10, 10);

            // Draw Eyes on the Snake's Head
            if (i == 0) {
                gc.setFill(Color.WHITE);
                gc.fillOval(segment[0] * TILE_SIZE + 5, segment[1] * TILE_SIZE + 5, 5, 5);
                gc.fillOval(segment[0] * TILE_SIZE + 10, segment[1] * TILE_SIZE + 5, 5, 5);
            }
        }

        // Draw Pause Message
        if (paused) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
            gc.fillText("Paused", WIDTH / 2 - 50, HEIGHT / 2 - 50);
        }

        // Draw Game Over Message
        if (!running) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
            gc.fillText("Game Over", WIDTH / 2 - 70, HEIGHT / 2 - 50);
            gc.fillText("Press R to Restart", WIDTH / 2 - 100, HEIGHT / 2);
        }
    }

    private void loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            String line = reader.readLine();
            if (line != null) {
                highScore = Integer.parseInt(line);
            }
        } catch (IOException | NumberFormatException e) {
            // If file doesn't exist or is invalid, highScore remains 0
        }
    }

    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}