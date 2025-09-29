package com.example.myGame.common;

/**
 * Ping message for latency measurement
 */
public class PingMessage extends NetworkMessage {
    public PingMessage() {
        super(MessageType.PING);
    }
}
