package com.example.myGame.client;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.example.myGame.common.Player;

/**
 * Enhanced player rendering with improved visuals
 */
public class PlayerRenderer {
    private static final float PLAYER_SIZE = 45f; // Increased from 30f to 45f (50% bigger)
    private static final float HEALTH_BAR_WIDTH = 50f; // Increased from 35f to 50f
    private static final float HEALTH_BAR_HEIGHT = 6f; // Increased from 4f to 6f (50% taller)
    private static final float HEALTH_BAR_OFFSET = 10f; // Increased from 8f to 10f
    
    // Player colors
    private static final Color LOCAL_PLAYER_COLOR = new Color(0.2f, 0.6f, 1.0f, 1.0f); // Blue
    private static final Color OTHER_PLAYER_COLOR = new Color(1.0f, 0.8f, 0.2f, 1.0f); // Gold
    private static final Color PREDICTION_COLOR = new Color(0.0f, 1.0f, 0.0f, 0.6f); // Green with transparency
    private static final Color INTERPOLATION_COLOR = new Color(1.0f, 0.0f, 1.0f, 0.6f); // Magenta with transparency
    
    // Health bar colors
    private static final Color HEALTH_HIGH = new Color(0.0f, 1.0f, 0.0f, 1.0f); // Green
    private static final Color HEALTH_MID = new Color(1.0f, 1.0f, 0.0f, 1.0f); // Yellow
    private static final Color HEALTH_LOW = new Color(1.0f, 0.0f, 0.0f, 1.0f); // Red
    private static final Color HEALTH_BG = new Color(0.2f, 0.2f, 0.2f, 0.8f); // Dark background
    
    /**
     * Renders a player with enhanced visuals
     */
    public static void renderPlayer(ShapeRenderer shapeRenderer, Player player, boolean isLocalPlayer,
                                  boolean showPrediction, boolean showInterpolation, 
                                  Player predictedPlayer) {
        if (!player.isAlive()) return;
        
        float x = player.getX();
        float y = player.getY();
        
        // Main player body - rounded rectangle effect
        if (isLocalPlayer) {
            renderPlayerBody(shapeRenderer, x, y, LOCAL_PLAYER_COLOR, true);
            
            // Show prediction overlay if enabled
            if (showPrediction && predictedPlayer != null) {
                renderPlayerBody(shapeRenderer, predictedPlayer.getX(), predictedPlayer.getY(), 
                               PREDICTION_COLOR, false);
            }
        } else {
            renderPlayerBody(shapeRenderer, x, y, OTHER_PLAYER_COLOR, false);
            
            // Show interpolation overlay if enabled
            if (showInterpolation) {
                renderPlayerBody(shapeRenderer, player.getInterpolatedX(), player.getInterpolatedY(), 
                               INTERPOLATION_COLOR, false);
            }
        }
        
        // Player direction indicator (small triangle pointing towards movement)
        if (Math.abs(player.getVelocityX()) > 0.1f || Math.abs(player.getVelocityY()) > 0.1f) {
            renderDirectionIndicator(shapeRenderer, x, y, player.getVelocityX(), player.getVelocityY());
        }
        
        // Health bar
        renderHealthBar(shapeRenderer, x, y, player.getHealth(), player.getMaxHealth());
        
        // Player ID badge
        renderPlayerIdBadge(shapeRenderer, x, y, player.getId());
    }
    
    /**
     * Renders the main player body with rounded effect
     */
    private static void renderPlayerBody(ShapeRenderer shapeRenderer, float x, float y, 
                                       Color color, boolean isLocal) {
        shapeRenderer.setColor(color);
        
        if (isLocal) {
            // Local player: Hexagon shape
            renderHexagon(shapeRenderer, x + PLAYER_SIZE/2, y + PLAYER_SIZE/2, PLAYER_SIZE/2);
        } else {
            // Other players: Rounded rectangle
            renderRoundedRect(shapeRenderer, x, y, PLAYER_SIZE, PLAYER_SIZE);
        }
        
        // Inner core for depth effect
        Color innerColor = new Color(color.r * 0.7f, color.g * 0.7f, color.b * 0.7f, color.a);
        shapeRenderer.setColor(innerColor);
        
        if (isLocal) {
            renderHexagon(shapeRenderer, x + PLAYER_SIZE/2, y + PLAYER_SIZE/2, PLAYER_SIZE/3);
        } else {
            renderRoundedRect(shapeRenderer, x + 4, y + 4, PLAYER_SIZE - 8, PLAYER_SIZE - 8);
        }
    }
    
    /**
     * Renders a hexagon for local player
     */
    private static void renderHexagon(ShapeRenderer shapeRenderer, float centerX, float centerY, float radius) {
        int sides = 6;
        float[] vertices = new float[sides * 2];
        
        for (int i = 0; i < sides; i++) {
            float angle = i * MathUtils.PI2 / sides;
            vertices[i * 2] = centerX + MathUtils.cos(angle) * radius;
            vertices[i * 2 + 1] = centerY + MathUtils.sin(angle) * radius;
        }
        
        // Draw filled polygon
        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            shapeRenderer.triangle(centerX, centerY,
                                 vertices[i * 2], vertices[i * 2 + 1],
                                 vertices[next * 2], vertices[next * 2 + 1]);
        }
    }
    
    /**
     * Renders a rounded rectangle effect
     */
    private static void renderRoundedRect(ShapeRenderer shapeRenderer, float x, float y, float width, float height) {
        float cornerSize = 4f;
        
        // Main rectangle
        shapeRenderer.rect(x + cornerSize, y, width - 2 * cornerSize, height);
        shapeRenderer.rect(x, y + cornerSize, width, height - 2 * cornerSize);
        
        // Corner circles
        shapeRenderer.circle(x + cornerSize, y + cornerSize, cornerSize);
        shapeRenderer.circle(x + width - cornerSize, y + cornerSize, cornerSize);
        shapeRenderer.circle(x + cornerSize, y + height - cornerSize, cornerSize);
        shapeRenderer.circle(x + width - cornerSize, y + height - cornerSize, cornerSize);
    }
    
    /**
     * Renders direction indicator
     */
    private static void renderDirectionIndicator(ShapeRenderer shapeRenderer, float x, float y, 
                                               float velX, float velY) {
        float centerX = x + PLAYER_SIZE / 2;
        float centerY = y + PLAYER_SIZE / 2;
        
        // Normalize velocity
        float length = (float) Math.sqrt(velX * velX + velY * velY);
        if (length > 0) {
            velX /= length;
            velY /= length;
        }
        
        // Arrow pointing in movement direction
        float arrowLength = 20f;
        float arrowWidth = 6f;
        
        float endX = centerX + velX * arrowLength;
        float endY = centerY + velY * arrowLength;
        
        // Arrow color based on speed
        Color arrowColor = new Color(1.0f, 1.0f, 1.0f, 0.8f);
        shapeRenderer.setColor(arrowColor);
        
        // Arrow line
        shapeRenderer.rectLine(centerX, centerY, endX, endY, 2f);
        
        // Arrow head
        float headX1 = endX - velX * 8 + velY * arrowWidth;
        float headY1 = endY - velY * 8 - velX * arrowWidth;
        float headX2 = endX - velX * 8 - velY * arrowWidth;
        float headY2 = endY - velY * 8 + velX * arrowWidth;
        
        shapeRenderer.triangle(endX, endY, headX1, headY1, headX2, headY2);
    }
    
    /**
     * Renders enhanced health bar
     */
    private static void renderHealthBar(ShapeRenderer shapeRenderer, float x, float y, 
                                      int currentHealth, int maxHealth) {
        float healthPercent = (float) currentHealth / maxHealth;
        float barY = y + PLAYER_SIZE + HEALTH_BAR_OFFSET;
        
        // Background
        shapeRenderer.setColor(HEALTH_BG);
        shapeRenderer.rect(x - 2, barY - 1, HEALTH_BAR_WIDTH + 4, HEALTH_BAR_HEIGHT + 2);
        
        // Health bar color based on percentage
        Color healthColor;
        if (healthPercent > 0.6f) {
            healthColor = HEALTH_HIGH;
        } else if (healthPercent > 0.3f) {
            healthColor = HEALTH_MID;
        } else {
            healthColor = HEALTH_LOW;
        }
        
        shapeRenderer.setColor(healthColor);
        shapeRenderer.rect(x, barY, HEALTH_BAR_WIDTH * healthPercent, HEALTH_BAR_HEIGHT);
        
        // Health bar border
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(x, barY, HEALTH_BAR_WIDTH, 1); // Top
        shapeRenderer.rect(x, barY + HEALTH_BAR_HEIGHT - 1, HEALTH_BAR_WIDTH, 1); // Bottom
        shapeRenderer.rect(x, barY, 1, HEALTH_BAR_HEIGHT); // Left
        shapeRenderer.rect(x + HEALTH_BAR_WIDTH - 1, barY, 1, HEALTH_BAR_HEIGHT); // Right
    }
    
    /**
     * Renders player ID badge
     */
    private static void renderPlayerIdBadge(ShapeRenderer shapeRenderer, float x, float y, int playerId) {
        float badgeSize = 8f;
        float badgeX = x + PLAYER_SIZE - badgeSize;
        float badgeY = y + PLAYER_SIZE - badgeSize;
        
        // Badge background
        shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 0.8f);
        shapeRenderer.circle(badgeX + badgeSize/2, badgeY + badgeSize/2, badgeSize/2);
        
        // Badge border
        shapeRenderer.setColor(Color.WHITE);
        // Draw border as multiple circles with slight offset
        for (int i = 0; i < 8; i++) {
            float angle = i * MathUtils.PI2 / 8;
            float borderX = badgeX + badgeSize/2 + MathUtils.cos(angle) * (badgeSize/2 - 0.5f);
            float borderY = badgeY + badgeSize/2 + MathUtils.sin(angle) * (badgeSize/2 - 0.5f);
            shapeRenderer.circle(borderX, borderY, 0.5f);
        }
        
        // Number representation (simple dots for now)
        shapeRenderer.setColor(Color.CYAN);
        for (int i = 0; i < Math.min(playerId, 4); i++) {
            float dotX = badgeX + 2 + (i % 2) * 4;
            float dotY = badgeY + 2 + (i / 2) * 4;
            shapeRenderer.circle(dotX, dotY, 1f);
        }
    }
}