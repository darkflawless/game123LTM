package com.example.myGame.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.io.Serializable;

/**
 * Shared game state between client and server
 * Contains all game objects and their states
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<Integer, Player> players;
    private Map<Integer, Bullet> bullets;
    private long timestamp;
    private int nextBulletId;
    private int sequenceNumber; // For packet ordering
    
    // Game world bounds
    public static final float WORLD_WIDTH = 800f;
    public static final float WORLD_HEIGHT = 600f;
    
    public GameState() {
        this.players = new ConcurrentHashMap<>();
        this.bullets = new ConcurrentHashMap<>();
        this.timestamp = System.currentTimeMillis();
        this.nextBulletId = 0;
        this.sequenceNumber = 0;
    }
    
    public GameState(GameState other) {
        this.players = new ConcurrentHashMap<>();
        for (Map.Entry<Integer, Player> entry : other.players.entrySet()) {
            this.players.put(entry.getKey(), new Player(entry.getValue()));
        }
        this.bullets = new ConcurrentHashMap<>();
        for (Map.Entry<Integer, Bullet> entry : other.bullets.entrySet()) {
            this.bullets.put(entry.getKey(), new Bullet(entry.getValue()));
        }
        this.timestamp = other.timestamp;
        this.nextBulletId = other.nextBulletId;
        this.sequenceNumber = other.sequenceNumber;
    }
    
    public void update(float deltaTime) {
        // Update all players
        for (Player player : players.values()) {
            if (player.isAlive()) {
                player.update(deltaTime);
                
                // Keep players in bounds (updated for new player size)
                if (player.getX() < 0) player.setX(0);
                if (player.getX() > WORLD_WIDTH - 45) player.setX(WORLD_WIDTH - 45); // Updated from 30 to 45
                if (player.getY() < 0) player.setY(0);
                if (player.getY() > WORLD_HEIGHT - 45) player.setY(WORLD_HEIGHT - 45); // Updated from 30 to 45
            }
        }
        
        // Update all bullets
        for (Bullet bullet : bullets.values()) {
            bullet.update(deltaTime);
            
            // Remove bullets that are out of bounds or inactive
            if (!bullet.isActive() || 
                bullet.getX() < -10 || bullet.getX() > WORLD_WIDTH + 10 ||
                bullet.getY() < -10 || bullet.getY() > WORLD_HEIGHT + 10) {
                bullets.remove(bullet.getId());
            }
        }
        
        // Check bullet-player collisions
        checkCollisions();
        
        timestamp = System.currentTimeMillis();
    }
    
    private void checkCollisions() {
        for (Bullet bullet : bullets.values()) {
            if (!bullet.isActive()) continue;
            
            for (Player player : players.values()) {
                if (bullet.checkCollision(player)) {
                    player.takeDamage(bullet.getDamage());
                    bullet.deactivate();
                    
                    // If player died, respawn after delay
                    if (!player.isAlive()) {
                        // Simple respawn logic with updated player size
                        float respawnX = (float)(Math.random() * (WORLD_WIDTH - 45));
                        float respawnY = (float)(Math.random() * (WORLD_HEIGHT - 45));
                        player.respawn(respawnX, respawnY);
                    }
                    break;
                }
            }
        }
    }
    
    // Getters and setters
    public Map<Integer, Player> getPlayers() { return players; }
    public Map<Integer, Bullet> getBullets() { return bullets; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    public int getNextBulletId() { return nextBulletId++; }
    
    public int getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(int sequenceNumber) { this.sequenceNumber = sequenceNumber; }
    public int getNextSequenceNumber() { return ++sequenceNumber; }
    
    public void addPlayer(int playerId, Player player) {
        player.setId(playerId);
        players.put(playerId, player);
    }
    
    public void removePlayer(int playerId) {
        players.remove(playerId);
    }
    
    public void addBullet(int bulletId, Bullet bullet) {
        bullet.setId(bulletId);
        bullets.put(bulletId, bullet);
    }
    
    public void removeBullet(int bulletId) {
        bullets.remove(bulletId);
    }
    
    public Player getPlayer(int playerId) {
        return players.get(playerId);
    }
    
    public Bullet getBullet(int bulletId) {
        return bullets.get(bulletId);
    }
    
    public boolean hasPlayer(int playerId) {
        return players.containsKey(playerId);
    }
    
    public int getPlayerCount() {
        return players.size();
    }
}
