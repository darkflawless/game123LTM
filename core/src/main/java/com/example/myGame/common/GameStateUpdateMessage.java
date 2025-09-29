package com.example.myGame.common;

/**
 * Message sent from server to clients with game state updates
 */
public class GameStateUpdateMessage extends NetworkMessage {
    private GameState gameState;
    
    public GameStateUpdateMessage() {
        super(MessageType.GAME_STATE_UPDATE);
    }
    
    public GameStateUpdateMessage(GameState gameState) {
        super(MessageType.GAME_STATE_UPDATE);
        this.gameState = gameState;
    }
    
    public GameState getGameState() { return gameState; }
    public void setGameState(GameState gameState) { this.gameState = gameState; }
}
