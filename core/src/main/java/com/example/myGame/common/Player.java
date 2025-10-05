package com.example.myGame.common;

import java.io.Serializable;

/**
 * Player entity - shared between client and server
 */

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private float x, y;
    private float velocityX, velocityY;
    private int health;
    private int maxHealth;
    private float speed;
    private boolean alive;
    private long lastUpdateTime;
    
    // For prediction and interpolation
    private float predictedX, predictedY;
    private float interpolatedX, interpolatedY;
    
    public Player() {
        this.maxHealth = 100; // Increased from 100 to 150
        this.health = maxHealth;
        this.speed = 200f;
        this.alive = true;
        this.lastUpdateTime = System.currentTimeMillis();
    }
    
    public Player(Player other) {
        this.id = other.id;
        this.x = other.x;
        this.y = other.y;
        this.velocityX = other.velocityX;
        this.velocityY = other.velocityY;
        this.health = other.health;
        this.maxHealth = other.maxHealth;
        this.speed = other.speed;
        this.alive = other.alive;
        this.lastUpdateTime = other.lastUpdateTime;
        this.predictedX = other.predictedX;
        this.predictedY = other.predictedY;
        this.interpolatedX = other.interpolatedX;
        this.interpolatedY = other.interpolatedY;
    }
    
    public void update(float deltaTime) {
        // Basic movement update
        x += velocityX * deltaTime;
        y += velocityY * deltaTime;
        
        // Update prediction
        predictedX = x + velocityX * deltaTime;
        predictedY = y + velocityY * deltaTime;
        
        // // Health regeneration (0.5 HP per second, only if alive and not at max health)
        // if (alive && health < maxHealth) {
        //     health += (int)(deltaTime * 60 * 0.5f); // 0.5 HP per second at 60 FPS
        //     if (health > maxHealth) {
        //         health = maxHealth;
        //     }
        // }
        
        lastUpdateTime = System.currentTimeMillis();
    }
    
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            alive = false;
        }
    }
    
    public void respawn(float spawnX, float spawnY) {
        x = spawnX;
        y = spawnY;
        health = maxHealth;
        alive = true;
        velocityX = 0;
        velocityY = 0;
    }
    
    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public float getX() { return x; }
    public void setX(float x) { this.x = x; }
    
    public float getY() { return y; }
    public void setY(float y) { this.y = y; }
    
    public float getVelocityX() { return velocityX; }
    public void setVelocityX(float velocityX) { this.velocityX = velocityX; }
    
    public float getVelocityY() { return velocityY; }
    public void setVelocityY(float velocityY) { this.velocityY = velocityY; }
    
    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = health; }
    
    public int getMaxHealth() { return maxHealth; }
    public float getSpeed() { return speed; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    
    public long getLastUpdateTime() { return lastUpdateTime; }
    public void setLastUpdateTime(long time) { this.lastUpdateTime = time; }
    
    // For prediction and interpolation
    public float getPredictedX() { return predictedX; }
    public void setPredictedX(float predictedX) { this.predictedX = predictedX; }
    
    public float getPredictedY() { return predictedY; }
    public void setPredictedY(float predictedY) { this.predictedY = predictedY; }
    
    public float getInterpolatedX() { return interpolatedX; }
    public void setInterpolatedX(float interpolatedX) { this.interpolatedX = interpolatedX; }
    
    public float getInterpolatedY() { return interpolatedY; }
    public void setInterpolatedY(float interpolatedY) { this.interpolatedY = interpolatedY; }
}
