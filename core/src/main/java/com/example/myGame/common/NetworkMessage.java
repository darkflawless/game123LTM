package com.example.myGame.common;

import java.io.*;

/**
 * Base class for all network messages sent via UDP
 */
public abstract class NetworkMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum MessageType {
        PLAYER_INPUT,
        PLAYER_UPDATE,
        GAME_STATE_UPDATE,
        BULLET_FIRED,
        PLAYER_JOIN,
        PLAYER_LEAVE,
        PING,
        PONG
    }
    
    protected MessageType type;
    protected long timestamp;
    protected int sequenceNumber;
    
    public NetworkMessage(MessageType type) {
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Serialize message to byte array for UDP transmission
    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);
        oos.writeObject(this);
        oos.close();
        return baos.toByteArray();
    }
    
    // Deserialize message from byte array
    public static NetworkMessage deserialize(byte[] data) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        ObjectInputStream ois = new ObjectInputStream(bais);
        NetworkMessage message = (NetworkMessage) ois.readObject();
        ois.close();
        return message;
    }
    
    // Getters and setters
    public MessageType getType() { return type; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public int getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(int sequenceNumber) { this.sequenceNumber = sequenceNumber; }
}
