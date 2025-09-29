package com.example.myGame.common;

/**
 * Message for player leaving the game
 */
public class PlayerLeaveMessage extends NetworkMessage {
    private int playerId;
    
    public PlayerLeaveMessage() {
        super(MessageType.PLAYER_LEAVE);
    }
    
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
}
