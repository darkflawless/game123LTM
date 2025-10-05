package com.example.myGame.common;

import java.io.Serializable;

/**
 * Bullet entity - shared between client and server
 */
public class Bullet implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int ownerId; // ID of player who shot this bullet
    private float x, y;
    private float velocityX, velocityY;
    private float speed;
    private int damage;
    private boolean active;
    private long creationTime;
    private float lifeTime; // How long bullet lives (seconds)
    
    public Bullet() {
        this.speed = 400f;
        this.damage = 8; 
        this.active = true;
        this.lifeTime = 3.0f; // 3 seconds
        this.creationTime = System.currentTimeMillis();
    }
    
    public Bullet(Bullet other) {
        this.id = other.id;
        this.ownerId = other.ownerId;
        this.x = other.x;
        this.y = other.y;
        this.velocityX = other.velocityX;
        this.velocityY = other.velocityY;
        this.speed = other.speed;
        this.damage = other.damage;
        this.active = other.active;
        this.creationTime = other.creationTime;
        this.lifeTime = other.lifeTime;
    }
    
    public void update(float deltaTime) {
        if (!active) return;
        
        // Move bullet
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;
        
        // Check if bullet should expire
        float age = (System.currentTimeMillis() - creationTime) / 1000.0f;
        if (age > lifeTime) {
            active = false;
        }
    }
    
    public void setDirection(float dirX, float dirY) {
        // Normalize direction and apply speed
        float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        if (length > 0) {
            velocityX = (dirX / length) * speed;
            velocityY = (dirY / length) * speed;
        }
    }
    
    public boolean checkCollision(Player player) {
        if (!active || player.getId() == ownerId || !player.isAlive()) {
            return false;
        }
        
        // Simple rectangle collision (updated for larger player size)
        float playerSize = 45f; // Updated from 30f to 45f
        float bulletSize = 5f;
        
        return x < player.getX() + playerSize &&
               x + bulletSize > player.getX() &&
               y < player.getY() + playerSize &&
               y + bulletSize > player.getY();
    }
    
    public void deactivate() {
        active = false;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    
    public float getX() { return x; }
    public void setX(float x) { this.x = x; }
    
    public float getY() { return y; }
    public void setY(float y) { this.y = y; }
    
    public float getVelocityX() { return velocityX; }
    public void setVelocityX(float velocityX) { this.velocityX = velocityX; }
    
    public float getVelocityY() { return velocityY; }
    public void setVelocityY(float velocityY) { this.velocityY = velocityY; }
    
    public float getSpeed() { return speed; }
    public int getDamage() { return damage; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public long getCreationTime() { return creationTime; }
    public float getLifeTime() { return lifeTime; }
}
