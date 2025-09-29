package com.example.myGame.server;

import java.net.InetAddress;

/**
 * Information about connected client
 */
public class ClientInfo {
    private int playerId;
    private InetAddress address;
    private int port;
    private long lastSeen;
    private long ping; // Round trip time in milliseconds
    
    public ClientInfo(int playerId, InetAddress address, int port) {
        this.playerId = playerId;
        this.address = address;
        this.port = port;
        this.lastSeen = System.currentTimeMillis();
        this.ping = 0;
    }
    
    // Getters and setters
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    
    public InetAddress getAddress() { return address; }
    public void setAddress(InetAddress address) { this.address = address; }
    
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    
    public long getLastSeen() { return lastSeen; }
    public void setLastSeen(long lastSeen) { this.lastSeen = lastSeen; }
    
    public long getPing() { return ping; }
    public void setPing(long ping) { this.ping = ping; }
    
    @Override
    public String toString() {
        return "ClientInfo{" +
                "playerId=" + playerId +
                ", address=" + address +
                ", port=" + port +
                ", ping=" + ping + "ms" +
                '}';
    }
}
