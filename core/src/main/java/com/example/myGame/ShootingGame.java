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
import com.example.myGame.client.PlayerRenderer;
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
    private boolean showHelpPanel = false;
    
    // Demo status tracking
    private String currentNetworkingMode = "STATE_SYNC";
    private boolean isDesyncTestEnabled = false;
    private String lastDemoAction = "Ready for demo";
    private boolean isNetworkDelayEnabled = true; // Default ON to show lag effects // NEW: Toggle help panel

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
        
        // DEMO controls - dùng các phím không trùng với di chuyển
        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            currentNetworkingMode = currentNetworkingMode.equals("STATE_SYNC") ? "INPUT_SYNC" : "STATE_SYNC";
            lastDemoAction = "Switched to " + currentNetworkingMode;
            System.out.println("🔄 DEMO: Switch networking mode (State Sync <-> Input Sync)");
            System.out.println("Current mode: " + currentNetworkingMode);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F6)) {
            isDesyncTestEnabled = !isDesyncTestEnabled;
            lastDemoAction = "Desync test " + (isDesyncTestEnabled ? "ENABLED" : "DISABLED");
            System.out.println("⚠️ DEMO: Toggle Desync Test (Enable/Disable artificial desync)");
            System.out.println("Desync test: " + (isDesyncTestEnabled ? "ENABLED" : "DISABLED"));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F7)) {
            lastDemoAction = "Comparing sync modes...";
            System.out.println("📊 DEMO: Compare networking modes (Check server console)");
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F8)) {
            showHelpPanel = !showHelpPanel; // Toggle help panel instead of console
            lastDemoAction = showHelpPanel ? "Help panel SHOWN" : "Help panel HIDDEN";
            System.out.println("Help panel: " + (showHelpPanel ? "SHOWN" : "HIDDEN"));
        }
        
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            // NEW: Toggle network delay simulation
            gameClient.toggleNetworkDelay();
            isNetworkDelayEnabled = gameClient.isNetworkDelayEnabled();
            lastDemoAction = "Network delay " + (isNetworkDelayEnabled ? "ENABLED" : "DISABLED") + 
                           " (" + gameClient.getArtificialDelayMs() + "ms)";
            System.out.println("🌐 DEMO: Network delay simulation " + 
                             (isNetworkDelayEnabled ? "ENABLED" : "DISABLED"));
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

            // Render players with enhanced visuals
            for (Player player : gameState.getPlayers().values()) {
                if (player.isAlive()) {
                    boolean isLocalPlayer = (player.getId() == gameClient.getPlayerId());
                    Player predictedPlayer = null;
                    
                    if (isLocalPlayer && showPrediction) {
                        predictedPlayer = predictedState.getPlayer(player.getId());
                    }
                    
                    // Use enhanced player renderer
                    PlayerRenderer.renderPlayer(shapeRenderer, player, isLocalPlayer, 
                                              showPrediction, showInterpolation, predictedPlayer);
                }
            }

            // Render bullets with enhanced visuals
            for (Bullet bullet : gameState.getBullets().values()) {
                if (bullet.isActive()) {
                    renderEnhancedBullet(shapeRenderer, bullet);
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

            // Controls - using ASCII only
            font.draw(batch, "WASD: Move | Mouse: Aim & Shoot | F8: Help", 10, GameState.WORLD_HEIGHT - 50);

            if (showDebugInfo) {
                // Debug info - using ASCII only
                font.draw(batch, "=== NETWORKING CONCEPTS ===", 10, GameState.WORLD_HEIGHT - 80);
                font.draw(batch, "HEXAGON: Your player (authoritative server)", 10, GameState.WORLD_HEIGHT - 100);

                if (showPrediction) {
                    font.draw(batch, "GREEN OVERLAY: Client-side PREDICTION (immediate response)", 10,
                            GameState.WORLD_HEIGHT - 120);
                } else {
                    font.draw(batch, "F1: Show PREDICTION (OFF)", 10, GameState.WORLD_HEIGHT - 120);
                }

                font.draw(batch, "ROUNDED RECT: Other players (server position)", 10, GameState.WORLD_HEIGHT - 140);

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
                
                // Demo info - updated với key mới
                font.draw(batch, "=== DEMO CONTROLS ===", 10, GameState.WORLD_HEIGHT - 300);
                font.draw(batch, "F5-Mode F6-Desync F7-Compare F8-Help F9-Delay", 10, GameState.WORLD_HEIGHT - 320);
                font.draw(batch, "Check console for demo networking info!", 10, GameState.WORLD_HEIGHT - 340);
            } else {
                font.draw(batch, "F1/F2/F3: Toggle visualizations | F8: Help", 10,
                        GameState.WORLD_HEIGHT - 80);
            }
        }

        // NEW: Render help panel overlay
        if (showHelpPanel) {
            renderHelpPanel();
        }
        
        // NEW: Always show demo status for presentation
        renderDemoStatus();

        batch.end();
    }

    /**
     * Render demo status info - always visible for presentation
     */
    private void renderDemoStatus() {
        // Simple text-only version to avoid batch complications
        
        float rightMargin = GameState.WORLD_WIDTH - 250; // Right side of screen
        float startY = GameState.WORLD_HEIGHT - 60;
        float lineHeight = 18f;
        
        // Demo status title
        font.setColor(0.3f, 0.7f, 1f, 1f); // Light blue
        font.draw(batch, "=== DEMO STATUS ===", rightMargin, startY);
        font.setColor(1f, 1f, 1f, 1f); // Reset to white
        startY -= lineHeight;
        
        // Current networking mode
        font.setColor(0f, 1f, 0f, 1f); // Green for current mode
        font.draw(batch, "Mode: " + currentNetworkingMode, rightMargin, startY);
        font.setColor(1f, 1f, 1f, 1f); // Reset to white
        startY -= lineHeight;
        
        // Desync test status
        font.setColor(1f, 0.8f, 0f, 1f); // Orange for status
        font.draw(batch, "Desync: " + (isDesyncTestEnabled ? "ON" : "OFF"), rightMargin, startY);
        font.setColor(1f, 1f, 1f, 1f); // Reset to white
        startY -= lineHeight;
        
        // Last demo action
        font.setColor(0.8f, 0.8f, 1f, 1f); // Light purple
        font.draw(batch, lastDemoAction, rightMargin, startY);
        font.setColor(1f, 1f, 1f, 1f); // Reset to white
        startY -= lineHeight;
        
        // Active features
        font.draw(batch, "Prediction: " + (showPrediction ? "ON" : "OFF"), rightMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "Interpolation: " + (showInterpolation ? "ON" : "OFF"), rightMargin, startY);
        startY -= lineHeight;
        
        // Network delay status  
        font.setColor(1f, 0.5f, 0f, 1f); // Orange for network status
        if (gameClient != null && gameClient.isNetworkDelayEnabled()) {
            font.draw(batch, "Network Delay: " + gameClient.getArtificialDelayMs() + "ms", rightMargin, startY);
        } else {
            font.draw(batch, "Network Delay: OFF", rightMargin, startY);
        }
        font.setColor(1f, 1f, 1f, 1f); // Reset to white
        
        // Don't call batch.end() here - let caller handle it
    }

    /**
     * Renders enhanced bullet with trail effect
     */
    private void renderEnhancedBullet(ShapeRenderer shapeRenderer, Bullet bullet) {
        float x = bullet.getX();
        float y = bullet.getY();
        float velX = bullet.getVelocityX();
        float velY = bullet.getVelocityY();
        
        // Calculate velocity magnitude for effects
        float speed = (float) Math.sqrt(velX * velX + velY * velY);
        float normalizedSpeed = Math.min(speed / 200f, 1f); // Normalize to 0-1
        
        // Bullet trail effect
        float trailLength = 15f * normalizedSpeed;
        if (speed > 0) {
            // Normalize velocity for trail direction
            float dirX = -velX / speed;
            float dirY = -velY / speed;
            
            // Draw trail with fading effect
            for (int i = 0; i < 5; i++) {
                float alpha = (5 - i) * 0.15f; // Fading trail
                float trailX = x + dirX * trailLength * i * 0.3f;
                float trailY = y + dirY * trailLength * i * 0.3f;
                
                shapeRenderer.setColor(1f, 1f, 0.8f, alpha);
                shapeRenderer.circle(trailX + 2.5f, trailY + 2.5f, 2f - i * 0.3f);
            }
        }
        
        // Main bullet body
        shapeRenderer.setColor(1f, 1f, 1f, 1f); // White core
        shapeRenderer.circle(x + 2.5f, y + 2.5f, 2.5f);
        
        // Inner glow
        shapeRenderer.setColor(1f, 1f, 0.8f, 0.8f); // Warm white
        shapeRenderer.circle(x + 2.5f, y + 2.5f, 1.5f);
        
        // Core
        shapeRenderer.setColor(1f, 1f, 0.6f, 1f); // Yellow core
        shapeRenderer.circle(x + 2.5f, y + 2.5f, 1f);
    }

    /**
     * Render help panel overlay - in-game UI instead of console
     */
    private void renderHelpPanel() {
        // Draw semi-transparent background
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0, 0, 0, 0.8f); // Dark overlay
        shapeRenderer.rect(50, 50, GameState.WORLD_WIDTH - 100, GameState.WORLD_HEIGHT - 100);
        
        // Draw border
        shapeRenderer.setColor(1, 1, 1, 1f); // White border
        shapeRenderer.rectLine(50, 50, GameState.WORLD_WIDTH - 50, 50, 2); // Bottom
        shapeRenderer.rectLine(GameState.WORLD_WIDTH - 50, 50, GameState.WORLD_WIDTH - 50, GameState.WORLD_HEIGHT - 50, 2); // Right
        shapeRenderer.rectLine(GameState.WORLD_WIDTH - 50, GameState.WORLD_HEIGHT - 50, 50, GameState.WORLD_HEIGHT - 50, 2); // Top
        shapeRenderer.rectLine(50, GameState.WORLD_HEIGHT - 50, 50, 50, 2); // Left
        shapeRenderer.end();
        
        // Draw text content
        batch.begin();
        
        float startY = GameState.WORLD_HEIGHT - 80;
        float lineHeight = 20f;
        float leftMargin = 70f;
        
        // Title
        font.draw(batch, "=== GAME CONTROLS & DEMO GUIDE ===", leftMargin, startY);
        startY -= lineHeight * 1.5f;
        
        // Game controls section
        font.draw(batch, "BASIC CONTROLS:", leftMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "  WASD        - Move player", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  Mouse       - Aim and shoot (left click)", leftMargin + 20, startY);
        startY -= lineHeight * 1.5f;
        
        // Debug controls
        font.draw(batch, "DEBUG CONTROLS:", leftMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "  F1          - Toggle Prediction (green overlay)", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F2          - Toggle Interpolation (purple overlay)", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F3          - Toggle debug info", leftMargin + 20, startY);
        startY -= lineHeight * 1.5f;
        
        // Demo controls
        font.draw(batch, "DEMO CONTROLS (for presentation):", leftMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "  F5          - Switch networking mode notification", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F6          - Toggle desync test notification", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F7          - Compare networking modes", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F8          - Toggle this help panel", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  F9          - Toggle network delay (100ms)", leftMargin + 20, startY);
        startY -= lineHeight * 1.5f;
        
        // Networking concepts
        font.draw(batch, "NETWORKING CONCEPTS VISUALIZATION:", leftMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "  HEXAGON     - Your player (authoritative server)", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  ROUNDED BOX - Other players (server position)", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  GREEN       - Client prediction overlay", leftMargin + 20, startY);
        startY -= lineHeight;
        font.draw(batch, "  PURPLE      - Interpolation overlay", leftMargin + 20, startY);
        startY -= lineHeight * 1.5f;
        
        // Note
        font.draw(batch, "NOTE: Demo controls show notifications only.", leftMargin, startY);
        startY -= lineHeight;
        font.draw(batch, "Full networking demo requires server implementation.", leftMargin, startY);
        startY -= lineHeight * 2f;
        
        // Close instruction
        font.draw(batch, "Press F8 again to close this help panel", leftMargin, startY);
        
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
