package com.example.myGame.common;

/**
 * Message sent from client to server with player input
 */
public class PlayerInputMessage extends NetworkMessage {
    private int playerId;
    private boolean moveLeft, moveRight, moveUp, moveDown;
    private boolean shooting;
    private float mouseX, mouseY; // For shooting direction
    
    public PlayerInputMessage() {
        super(MessageType.PLAYER_INPUT);
    }
    
    // Getters and setters
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    
    public boolean isMoveLeft() { return moveLeft; }
    public void setMoveLeft(boolean moveLeft) { this.moveLeft = moveLeft; }
    
    public boolean isMoveRight() { return moveRight; }
    public void setMoveRight(boolean moveRight) { this.moveRight = moveRight; }
    
    public boolean isMoveUp() { return moveUp; }
    public void setMoveUp(boolean moveUp) { this.moveUp = moveUp; }
    
    public boolean isMoveDown() { return moveDown; }
    public void setMoveDown(boolean moveDown) { this.moveDown = moveDown; }
    
    public boolean isShooting() { return shooting; }
    public void setShooting(boolean shooting) { this.shooting = shooting; }
    
    public float getMouseX() { return mouseX; }
    public void setMouseX(float mouseX) { this.mouseX = mouseX; }
    
    public float getMouseY() { return mouseY; }
    public void setMouseY(float mouseY) { this.mouseY = mouseY; }
}
