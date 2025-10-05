package com.example.myGame.server;

import com.example.myGame.common.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.Map;

/**
 * Game Server - handles all game logic and client connections via UDP
 * Implements authoritative server architecture
 */

public class GameServer {
    private static final int PORT = 12345;
    private static final int MAX_PLAYERS = 4;
    private static final float TICK_RATE = 60.0f; // Server updates per second
    private static final float TICK_INTERVAL = 1.0f / TICK_RATE;
    
    private DatagramSocket socket;
    private GameState gameState;
    private Map<Integer, ClientInfo> clients;
    private boolean running;
    private int nextPlayerId;
    
    // DEMO: Controller để demo State Sync vs Input Sync
    private NetworkingDemoController demoController;
    
    // Threading
    private ExecutorService executor;
    private ScheduledExecutorService scheduler;
    
    public GameServer() {
        this.gameState = new GameState();
        this.clients = new ConcurrentHashMap<>();
        this.nextPlayerId = 1;
        this.executor = Executors.newCachedThreadPool();
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.demoController = new NetworkingDemoController();
        
        // In hướng dẫn demo khi khởi động
        printDemoInstructions();
    }
    
    public void start() {
        try {
            socket = new DatagramSocket(PORT);
            running = true;
            
            System.out.println("Game Server started on port " + PORT);
            System.out.println("Waiting for players...");
            
            // Start game loop
            scheduler.scheduleAtFixedRate(this::gameLoop, 0, 
                (long)(TICK_INTERVAL * 1000), TimeUnit.MILLISECONDS);
            
            // Start listening for client messages
            executor.submit(this::listenForClients);
            
        } catch (SocketException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }
    
    private void listenForClients() {
        byte[] buffer = new byte[1024];
        
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                // Process message in separate thread
                executor.submit(() -> processClientMessage(packet));
                
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error receiving packet: " + e.getMessage());
                }
            }
        }
    }
    
    private void processClientMessage(DatagramPacket packet) {
        try {
            NetworkMessage message = NetworkMessage.deserialize(packet.getData());
            InetAddress clientAddress = packet.getAddress();
            int clientPort = packet.getPort();
            
            switch (message.getType()) {
                case PLAYER_JOIN:
                    handlePlayerJoin((PlayerJoinMessage) message, clientAddress, clientPort);
                    break;
                    
                case PLAYER_INPUT:
                    handlePlayerInput((PlayerInputMessage) message, clientAddress, clientPort);
                    break;
                    
                case PLAYER_LEAVE:
                    handlePlayerLeave((PlayerLeaveMessage) message);
                    break;
                    
                case PING:
                    handlePing((PingMessage) message, clientAddress, clientPort);
                    break;
                    
                default:
                    System.out.println("Unknown message type: " + message.getType());
            }
            
        } catch (Exception e) {
            System.err.println("Error processing client message: " + e.getMessage());
        }
    }
    
    private void handlePlayerJoin(PlayerJoinMessage message, InetAddress address, int port) {
        if (clients.size() >= MAX_PLAYERS) {
            System.out.println("Server full, rejecting player");
            return;
        }
        
        int playerId = nextPlayerId++;
        ClientInfo clientInfo = new ClientInfo(playerId, address, port);
        clients.put(playerId, clientInfo);
        
        // Create new player
        Player newPlayer = new Player();
        // Updated spawn bounds for larger player (45x45 instead of 30x30)
        newPlayer.setX((float)(Math.random() * (GameState.WORLD_WIDTH - 45)));
        newPlayer.setY((float)(Math.random() * (GameState.WORLD_HEIGHT - 45)));
        gameState.addPlayer(playerId, newPlayer);
        
        System.out.println("Player " + playerId + " joined from " + address + ":" + port);
        
        // Send initial game state to new player
        sendGameStateToClient(clientInfo);
    }
    
    private void handlePlayerInput(PlayerInputMessage message, InetAddress address, int port) {
        int playerId = message.getPlayerId();
        ClientInfo clientInfo = clients.get(playerId);
        
        if (clientInfo == null) {
            System.out.println("Received input from unknown player: " + playerId);
            return;
        }
        
        // Update client info
        clientInfo.setLastSeen(System.currentTimeMillis());
        
        Player player = gameState.getPlayer(playerId);
        if (player == null || !player.isAlive()) return;
        
        // Process movement input
        float velocityX = 0, velocityY = 0;
        if (message.isMoveLeft()) velocityX -= player.getSpeed();
        if (message.isMoveRight()) velocityX += player.getSpeed();
        if (message.isMoveUp()) velocityY += player.getSpeed();
        if (message.isMoveDown()) velocityY -= player.getSpeed();
        
        player.setVelocityX(velocityX);
        player.setVelocityY(velocityY);
        
        // Process shooting
        if (message.isShooting()) {
            handlePlayerShooting(player, message.getMouseX(), message.getMouseY());
        }
    }
    
    private void handlePlayerShooting(Player player, float mouseX, float mouseY) {
        // Calculate shooting direction (updated for larger player size)
        float dirX = mouseX - (player.getX() + 22.5f); // 22.5 is half of 45 (new player size)
        float dirY = mouseY - (player.getY() + 22.5f);
        
        // Create bullet
        Bullet bullet = new Bullet();
        bullet.setOwnerId(player.getId());
        bullet.setX(player.getX() + 22.5f); // Center bullet spawn
        bullet.setY(player.getY() + 22.5f);
        bullet.setDirection(dirX, dirY);
        
        int bulletId = gameState.getNextBulletId();
        gameState.addBullet(bulletId, bullet);
    }
    
    private void handlePlayerLeave(PlayerLeaveMessage message) {
        int playerId = message.getPlayerId();
        clients.remove(playerId);
        gameState.removePlayer(playerId);
        System.out.println("Player " + playerId + " left the game");
    }
    
    private void handlePing(PingMessage message, InetAddress address, int port) {
        PongMessage pong = new PongMessage(message.getTimestamp());
        sendMessageToClient(pong, address, port);
    }
    
    private void gameLoop() {
        // Update game state
        gameState.update(TICK_INTERVAL);
        
        // DEMO: Process tick với demo controller
        demoController.processTick(gameState, true);
        
        // Send game state to all clients
        broadcastGameState();
        
        // Clean up disconnected clients
        cleanupDisconnectedClients();
    }
    
    private void broadcastGameState() {
        GameStateUpdateMessage message = new GameStateUpdateMessage(gameState);
        message.setSequenceNumber(gameState.getNextSequenceNumber());
        
        for (ClientInfo client : clients.values()) {
            sendMessageToClient(message, client.getAddress(), client.getPort());
        }
    }
    
    private void sendGameStateToClient(ClientInfo client) {
        GameStateUpdateMessage message = new GameStateUpdateMessage(gameState);
        sendMessageToClient(message, client.getAddress(), client.getPort());
    }
    
    private void sendMessageToClient(NetworkMessage message, InetAddress address, int port) {
        try {
            byte[] data = message.serialize();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("Error sending message to client: " + e.getMessage());
        }
    }
    
    private void cleanupDisconnectedClients() {
        long currentTime = System.currentTimeMillis();
        long timeout = 10000; // 10 seconds timeout
        
        clients.entrySet().removeIf(entry -> {
            ClientInfo client = entry.getValue();
            if (currentTime - client.getLastSeen() > timeout) {
                int playerId = entry.getKey();
                gameState.removePlayer(playerId);
                System.out.println("Player " + playerId + " timed out");
                return true;
            }
            return false;
        });
    }
    
    public void stop() {
        running = false;
        if (socket != null) {
            socket.close();
        }
        executor.shutdown();
        scheduler.shutdown();
        System.out.println("Server stopped");
    }
    
    public static void main(String[] args) {
        GameServer server = new GameServer();
        server.start();
        
        // Keep server running
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            server.stop();
        }
    }
    
    /**
     * In hướng dẫn demo cho bài thuyết trình
     */
    private void printDemoInstructions() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎓 DEMO NETWORKING CONCEPTS - STATE SYNC vs INPUT SYNC");
        System.out.println("=".repeat(80));
        System.out.println("📋 MỤC ĐÍCH:");
        System.out.println("   • So sánh 2 phương pháp networking trong game multiplayer");
        System.out.println("   • Minh họa ưu nhược điểm của từng cách tiếp cận");
        System.out.println("   • Demo tình huống desync và cách phát hiện");
        System.out.println();
        demoController.printControls();
        demoController.printModeComparison();
        System.out.println("🚀 Server đã sẵn sàng cho demo!");
        System.out.println("=".repeat(80));
    }
}
