package com.example.myGame.common;

/**
 * Message for player joining the game
 */
public class PlayerJoinMessage extends NetworkMessage {
    private int playerId;
    private String playerName;
    
    public PlayerJoinMessage() {
        super(MessageType.PLAYER_JOIN);
    }
    
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
}
