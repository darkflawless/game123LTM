package com.example.myGame.common;

/**
 * Pong response message
 */
public class PongMessage extends NetworkMessage {
    private long originalTimestamp;
    
    public PongMessage() {
        super(MessageType.PONG);
    }
    
    public PongMessage(long originalTimestamp) {
        super(MessageType.PONG);
        this.originalTimestamp = originalTimestamp;
    }
    
    public long getOriginalTimestamp() { return originalTimestamp; }
    public void setOriginalTimestamp(long originalTimestamp) { this.originalTimestamp = originalTimestamp; }
}
