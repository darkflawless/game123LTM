package com.example.myGame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;

import com.example.myGame.client.GameClient;
import com.example.myGame.common.*;

/**
 * Main LibGDX Game Class - Networked Shooting Game
 * Demonstrates Prediction, Reconciliation, and Interpolation
 */
public class ShootingGame extends ApplicationAdapter {
    // Rendering
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;

    // Networking
    private GameClient gameClient;

    // Game state
    private boolean showPrediction = true;
    private boolean showInterpolation = true;
    private boolean showDebugInfo = true;

    // Colors
    private Color playerColor = Color.BLUE;
    private Color otherPlayerColor = Color.RED;
    private Color predictedColor = Color.GREEN;
    private Color interpolatedColor = Color.YELLOW;
    private Color bulletColor = Color.WHITE;

    // Background texture
    private Texture backgroundTexture;

    @Override
    public void create() {
        // Initialize rendering
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.2f);

        backgroundTexture = new Texture(Gdx.files.internal("background.png"));

        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, GameState.WORLD_WIDTH, GameState.WORLD_HEIGHT);

        // Initialize networking
        gameClient = new GameClient();

        System.out.println("=== NETWORKED SHOOTING GAME ===");
        System.out.println("Demonstrating: Prediction, Reconciliation, Interpolation");
        System.out.println("Controls:");
        System.out.println("  WASD - Move");
        System.out.println("  Mouse - Aim and shoot");
        System.out.println("  F1 - Toggle prediction visualization");
        System.out.println("  F2 - Toggle interpolation visualization");
        System.out.println("  F3 - Toggle debug info");
        System.out.println("Connecting to server...");

        // Connect to server
        if (!gameClient.connect()) {
            System.err.println("Failed to connect to server!");
            System.err.println("Make sure the server is running on localhost:12345");
        }
    }

    @Override
    public void render() {

        handleInput();

        // Clear screen
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        // Render game
        renderGame();
        renderUI();
    }

    private void handleInput() {
        // Movement input
        gameClient.setMoveLeft(Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT));
        gameClient.setMoveRight(Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT));
        gameClient.setMoveUp(Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP));
        gameClient.setMoveDown(Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN));

        // Shooting input
        gameClient.setShooting(Gdx.input.isButtonPressed(Input.Buttons.LEFT));

        // Mouse position for aiming
        Vector3 mousePos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mousePos);
        gameClient.setMousePosition(mousePos.x, mousePos.y);

        // Debug toggles
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            showPrediction = !showPrediction;
            System.out.println("Prediction visualization: " + (showPrediction ? "ON" : "OFF"));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            showInterpolation = !showInterpolation;
            System.out.println("Interpolation visualization: " + (showInterpolation ? "ON" : "OFF"));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F3)) {
            showDebugInfo = !showDebugInfo;
            System.out.println("Debug info: " + (showDebugInfo ? "ON" : "OFF"));
        }
    }

    private void renderGame() {
        batch.begin();
        batch.draw(backgroundTexture, 0, 0, GameState.WORLD_WIDTH, GameState.WORLD_HEIGHT);
        batch.end();

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw world bounds
        shapeRenderer.setColor(0.3f, 0.3f, 0.3f, 1);
        shapeRenderer.rectLine(0, 0, GameState.WORLD_WIDTH, 0, 2);
        shapeRenderer.rectLine(GameState.WORLD_WIDTH, 0, GameState.WORLD_WIDTH, GameState.WORLD_HEIGHT, 2);
        shapeRenderer.rectLine(GameState.WORLD_WIDTH, GameState.WORLD_HEIGHT, 0, GameState.WORLD_HEIGHT, 2);
        shapeRenderer.rectLine(0, GameState.WORLD_HEIGHT, 0, 0, 2);

        if (gameClient.isConnected()) {
            GameState gameState = gameClient.getGameState();
            GameState predictedState = gameClient.getPredictedState();

            // Render players
            for (Player player : gameState.getPlayers().values()) {
                if (player.isAlive()) {
                    boolean isLocalPlayer = (player.getId() == gameClient.getPlayerId());

                    if (isLocalPlayer) {
                        // Render our player
                        shapeRenderer.setColor(playerColor);
                        shapeRenderer.rect(player.getX(), player.getY(), 30, 30);

                        // Show prediction if enabled
                        if (showPrediction) {
                            Player predictedPlayer = predictedState.getPlayer(player.getId());
                            if (predictedPlayer != null) {
                                shapeRenderer.setColor(predictedColor.r, predictedColor.g, predictedColor.b, 0.5f);
                                shapeRenderer.rect(predictedPlayer.getX(), predictedPlayer.getY(), 30, 30);
                            }
                        }
                    } else {
                        // Render other players
                        shapeRenderer.setColor(otherPlayerColor);
                        shapeRenderer.rect(player.getX(), player.getY(), 30, 30);

                        // Show interpolation if enabled
                        if (showInterpolation) {
                            shapeRenderer.setColor(interpolatedColor.r, interpolatedColor.g, interpolatedColor.b, 0.5f);
                            shapeRenderer.rect(player.getInterpolatedX(), player.getInterpolatedY(), 30, 30);
                        }
                    }

                    // Health bar
                    float healthPercent = (float) player.getHealth() / player.getMaxHealth();
                    shapeRenderer.setColor(1 - healthPercent, healthPercent, 0, 1);
                    shapeRenderer.rect(player.getX(), player.getY() + 35, 30 * healthPercent, 5);
                }
            }

            // Render bullets
            shapeRenderer.setColor(bulletColor);
            for (Bullet bullet : gameState.getBullets().values()) {
                if (bullet.isActive()) {
                    shapeRenderer.rect(bullet.getX(), bullet.getY(), 5, 5);
                }
            }
        }

        shapeRenderer.end();
    }

    private void renderUI() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        if (!gameClient.isConnected()) {
            font.draw(batch, "Connecting to server...", 10, GameState.WORLD_HEIGHT - 10);
            font.draw(batch, "Make sure server is running on localhost:12345", 10, GameState.WORLD_HEIGHT - 30);
        } else {
            // Game title
            font.draw(batch, "NETWORKED SHOOTING GAME", 10, GameState.WORLD_HEIGHT - 10);
            font.draw(batch, "Player ID: " + gameClient.getPlayerId(), 10, GameState.WORLD_HEIGHT - 30);

            // Controls
            font.draw(batch, "WASD: Move | Mouse: Aim & Shoot", 10, GameState.WORLD_HEIGHT - 50);

            if (showDebugInfo) {
                // Debug info
                font.draw(batch, "=== NETWORKING CONCEPTS ===", 10, GameState.WORLD_HEIGHT - 80);
                font.draw(batch, "BLUE: Your player (authoritative server position)", 10, GameState.WORLD_HEIGHT - 100);

                if (showPrediction) {
                    font.draw(batch, "GREEN: Client-side PREDICTION (immediate response)", 10,
                            GameState.WORLD_HEIGHT - 120);
                } else {
                    font.draw(batch, "F1: Show PREDICTION (OFF)", 10, GameState.WORLD_HEIGHT - 120);
                }

                font.draw(batch, "RED: Other players (server position)", 10, GameState.WORLD_HEIGHT - 140);

                if (showInterpolation) {
                    font.draw(batch, "YELLOW: INTERPOLATION (smooth movement)", 10, GameState.WORLD_HEIGHT - 160);
                } else {
                    font.draw(batch, "F2: Show INTERPOLATION (OFF)", 10, GameState.WORLD_HEIGHT - 160);
                }

                font.draw(batch, "RECONCILIATION: Automatic correction when prediction differs from server", 10,
                        GameState.WORLD_HEIGHT - 180);
                font.draw(batch, "F3: Hide debug info", 10, GameState.WORLD_HEIGHT - 200);

                // Game state info
                GameState gameState = gameClient.getGameState();
                font.draw(batch, "Players: " + gameState.getPlayerCount(), 10, GameState.WORLD_HEIGHT - 230);
                font.draw(batch, "Bullets: " + gameState.getBullets().size(), 10, GameState.WORLD_HEIGHT - 250);
                font.draw(batch, "FPS: " + Gdx.graphics.getFramesPerSecond(), 10, GameState.WORLD_HEIGHT - 270);
            } else {
                font.draw(batch, "F1/F2/F3: Toggle visualizations | F3: Show debug info", 10,
                        GameState.WORLD_HEIGHT - 80);
            }
        }

        batch.end();
    }

    @Override
    public void dispose() {
        if (gameClient != null) {
            gameClient.disconnect();
        }

        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
        backgroundTexture.dispose();

        System.out.println("Game disposed");
    }
}
