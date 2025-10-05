package com.example.myGame.client;

import com.example.myGame.common.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

/**
 * Game Client - handles networking and client-side prediction/interpolation
 * Demonstrates prediction, reconciliation, and interpolation
 */
public class GameClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;
    private static final float CLIENT_UPDATE_RATE = 60.0f;
    private static final float CLIENT_UPDATE_INTERVAL = 1.0f / CLIENT_UPDATE_RATE;
    
    // DEMO: Artificial network delay simulation
    private static final int ARTIFICIAL_DELAY_MS = 100; // 100ms delay for demo
    private boolean simulateNetworkDelay = true;
    
    private DatagramSocket socket;
    private InetAddress serverAddress;
    private GameState gameState;
    private GameState predictedState; // For client-side prediction
    private int playerId;
    private boolean connected;
    private boolean running;
    
    // DEMO: Controller để demo networking concepts
    private NetworkingDemoController demoController;
    
    // Input handling
    private volatile boolean moveLeft, moveRight, moveUp, moveDown, shooting;
    private volatile float mouseX, mouseY;
    
    // Networking
    private ExecutorService executor;
    private ScheduledExecutorService scheduler;
    private long lastInputSent;
    private int inputSequenceNumber;
    
    // For reconciliation and interpolation
    private GameState[] stateBuffer; // Buffer of past states
    private int bufferSize = 60; // 1 second at 60fps
    private int bufferIndex = 0;
    
    public GameClient() {
        this.gameState = new GameState();
        this.predictedState = new GameState();
        this.connected = false;
        this.running = false;
        this.inputSequenceNumber = 0;
        this.executor = Executors.newCachedThreadPool();
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.demoController = new NetworkingDemoController(); // Initialize demo controller
        
        // Initialize state buffer for interpolation
        this.stateBuffer = new GameState[bufferSize];
        for (int i = 0; i < bufferSize; i++) {
            stateBuffer[i] = new GameState();
        }
    }
    
    public boolean connect() {
        try {
            socket = new DatagramSocket();
            serverAddress = InetAddress.getByName(SERVER_HOST);
            
            // Send join request
            PlayerJoinMessage joinMessage = new PlayerJoinMessage();
            joinMessage.setPlayerName("Player_" + System.currentTimeMillis());
            sendMessage(joinMessage);
            
            running = true;
            
            // Start listening for server messages
            executor.submit(this::listenForServerMessages);
            
            // Start client update loop
            scheduler.scheduleAtFixedRate(this::clientUpdate, 0,
                (long)(CLIENT_UPDATE_INTERVAL * 1000), TimeUnit.MILLISECONDS);
            
            System.out.println("Connecting to server at " + SERVER_HOST + ":" + SERVER_PORT);
            return true;
            
        } catch (Exception e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }
    
    private void listenForServerMessages() {
        byte[] buffer = new byte[4096];
        
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                
                // Create a new byte array with the actual packet length
                byte[] actualData = new byte[packet.getLength()];
                System.arraycopy(packet.getData(), 0, actualData, 0, packet.getLength());
                
                NetworkMessage message = NetworkMessage.deserialize(actualData);
                if (message != null) {
                    processServerMessage(message);
                } else {
                    System.err.println("Received null message from server");
                }
                
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error receiving server message: " + e.getMessage());
                }
            } catch (ClassNotFoundException e) {
                System.err.println("Unknown message type from server: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Error processing server message: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void processServerMessage(NetworkMessage message) {
        switch (message.getType()) {
            case GAME_STATE_UPDATE:
                handleGameStateUpdate((GameStateUpdateMessage) message);
                break;
                
            case PONG:
                handlePong((PongMessage) message);
                break;
                
            default:
                System.out.println("Unknown server message: " + message.getType());
        }
    }
    
    private void handleGameStateUpdate(GameStateUpdateMessage message) {
        GameState newState = message.getGameState();
        
        // If we don't have a player ID yet, find ours (newest player)
        if (playerId == 0 && !newState.getPlayers().isEmpty()) {
            // Assume we are the player with the highest ID (last joined)
            for (Player player : newState.getPlayers().values()) {
                if (player.getId() > playerId) {
                    playerId = player.getId();
                }
            }
        }
        
        if (!connected && newState.hasPlayer(playerId)) {
            connected = true;
            System.out.println("Connected to server! Player ID: " + playerId);
            
            // Initialize predicted state with our player
            Player serverPlayer = newState.getPlayer(playerId);
            if (serverPlayer != null) {
                predictedState.addPlayer(playerId, new Player(serverPlayer));
            }
        }
        
        // Update game state
        gameState = new GameState(newState);
        
        // Store in buffer for interpolation
        stateBuffer[bufferIndex] = new GameState(newState);
        bufferIndex = (bufferIndex + 1) % bufferSize;
        
        // Perform reconciliation if this is our player
        if (newState.hasPlayer(playerId)) {
            performReconciliation(newState);
        }
    }
    
    private void performReconciliation(GameState serverState) {
        // RECONCILIATION: Compare server state with our prediction
        Player serverPlayer = serverState.getPlayer(playerId);
        Player predictedPlayer = predictedState.getPlayer(playerId);
        
        if (serverPlayer != null && predictedPlayer != null) {
            float positionError = Math.abs(serverPlayer.getX() - predictedPlayer.getX()) +
                                Math.abs(serverPlayer.getY() - predictedPlayer.getY());
            
            if (positionError > 5.0f) { // Threshold for correction
                System.out.println("Reconciliation: Position error = " + positionError);
                
                // Correct our predicted state
                predictedPlayer.setX(serverPlayer.getX());
                predictedPlayer.setY(serverPlayer.getY());
                predictedPlayer.setVelocityX(serverPlayer.getVelocityX());
                predictedPlayer.setVelocityY(serverPlayer.getVelocityY());
            }
        }
    }
    
    private void handlePong(PongMessage message) {
        long roundTripTime = System.currentTimeMillis() - message.getOriginalTimestamp();
        System.out.println("Ping: " + roundTripTime + "ms");
    }
    
    private void clientUpdate() {
        if (!connected) return;
        
        // DEMO: Process tick với demo controller
        if (gameState != null) {
            demoController.processTick(gameState, false);
        }
        
        // Send input to server
        sendInputToServer();
        
        // CLIENT-SIDE PREDICTION: Update our predicted state
        performClientPrediction();
        
        // INTERPOLATION: Smooth rendering between server updates
        performInterpolation();
    }
    
    private void sendInputToServer() {
        long currentTime = System.currentTimeMillis();
        
        // Send input at regular intervals
        if (currentTime - lastInputSent > 16) { // ~60fps
            PlayerInputMessage inputMessage = new PlayerInputMessage();
            inputMessage.setPlayerId(playerId);
            inputMessage.setMoveLeft(moveLeft);
            inputMessage.setMoveRight(moveRight);
            inputMessage.setMoveUp(moveUp);
            inputMessage.setMoveDown(moveDown);
            inputMessage.setShooting(shooting);
            inputMessage.setMouseX(mouseX);
            inputMessage.setMouseY(mouseY);
            inputMessage.setSequenceNumber(++inputSequenceNumber);
            
            sendMessage(inputMessage);
            lastInputSent = currentTime;
        }
    }
    
    private void performClientPrediction() {
        // PREDICTION: Simulate player movement locally for immediate response
        Player player = predictedState.getPlayer(playerId);
        if (player == null) return;
        
        float deltaTime = CLIENT_UPDATE_INTERVAL;
        
        // Apply input immediately (prediction)
        float velocityX = 0, velocityY = 0;
        if (moveLeft) velocityX -= player.getSpeed();
        if (moveRight) velocityX += player.getSpeed();
        if (moveUp) velocityY += player.getSpeed();
        if (moveDown) velocityY -= player.getSpeed();
        
        player.setVelocityX(velocityX);
        player.setVelocityY(velocityY);
        
        // Update predicted position
        player.update(deltaTime);
        
        // Keep in bounds (updated for new player size)
        if (player.getX() < 0) player.setX(0);
        if (player.getX() > GameState.WORLD_WIDTH - 45) player.setX(GameState.WORLD_WIDTH - 45);
        if (player.getY() < 0) player.setY(0);
        if (player.getY() > GameState.WORLD_HEIGHT - 45) player.setY(GameState.WORLD_HEIGHT - 45);
    }
    
    private void performInterpolation() {
        // INTERPOLATION: Smooth movement of other players
        long renderTime = System.currentTimeMillis() - 100; // Render 100ms in the past
        
        // Find two states to interpolate between
        GameState state1 = null, state2 = null;
        
        for (int i = 0; i < bufferSize; i++) {
            GameState state = stateBuffer[i];
            if (state.getTimestamp() <= renderTime) {
                if (state1 == null || state.getTimestamp() > state1.getTimestamp()) {
                    state1 = state;
                }
            }
            if (state.getTimestamp() >= renderTime) {
                if (state2 == null || state.getTimestamp() < state2.getTimestamp()) {
                    state2 = state;
                }
            }
        }
        
        // Interpolate between states
        if (state1 != null && state2 != null && state1 != state2) {
            float alpha = (float)(renderTime - state1.getTimestamp()) / 
                         (float)(state2.getTimestamp() - state1.getTimestamp());
            
            // Interpolate other players' positions
            for (Player player1 : state1.getPlayers().values()) {
                if (player1.getId() == playerId) continue; // Don't interpolate our own player
                
                Player player2 = state2.getPlayer(player1.getId());
                if (player2 != null) {
                    Player currentPlayer = gameState.getPlayer(player1.getId());
                    if (currentPlayer != null) {
                        // Linear interpolation
                        float interpX = player1.getX() + alpha * (player2.getX() - player1.getX());
                        float interpY = player1.getY() + alpha * (player2.getY() - player1.getY());
                        
                        currentPlayer.setInterpolatedX(interpX);
                        currentPlayer.setInterpolatedY(interpY);
                    }
                }
            }
        }
    }
    
    private void sendMessage(NetworkMessage message) {
        try {
            // DEMO: Artificial delay to simulate network latency
            if (simulateNetworkDelay && ARTIFICIAL_DELAY_MS > 0) {
                // Use scheduler to delay the message
                scheduler.schedule(() -> {
                    try {
                        byte[] data = message.serialize();
                        DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, SERVER_PORT);
                        socket.send(packet);
                    } catch (IOException e) {
                        System.err.println("Error sending delayed message: " + e.getMessage());
                    }
                }, ARTIFICIAL_DELAY_MS, TimeUnit.MILLISECONDS);
            } else {
                // Send immediately (no delay)
                byte[] data = message.serialize();
                DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, SERVER_PORT);
                socket.send(packet);
            }
        } catch (IOException e) {
            System.err.println("Error sending message to server: " + e.getMessage());
        }
    }
    
    // Input methods
    public void setMoveLeft(boolean moveLeft) { this.moveLeft = moveLeft; }
    public void setMoveRight(boolean moveRight) { this.moveRight = moveRight; }
    public void setMoveUp(boolean moveUp) { this.moveUp = moveUp; }
    public void setMoveDown(boolean moveDown) { this.moveDown = moveDown; }
    public void setShooting(boolean shooting) { this.shooting = shooting; }
    public void setMousePosition(float x, float y) { this.mouseX = x; this.mouseY = y; }
    
    // Getters
    public GameState getGameState() { return gameState; }
    public GameState getPredictedState() { return predictedState; }
    public boolean isConnected() { return connected; }
    
    // DEMO: Network delay simulation controls
    public void toggleNetworkDelay() {
        simulateNetworkDelay = !simulateNetworkDelay;
        System.out.println("Network delay simulation: " + (simulateNetworkDelay ? "ON (" + ARTIFICIAL_DELAY_MS + "ms)" : "OFF"));
    }
    
    public boolean isNetworkDelayEnabled() {
        return simulateNetworkDelay;
    }
    
    public int getArtificialDelayMs() {
        return ARTIFICIAL_DELAY_MS;
    }
    public int getPlayerId() { return playerId; }
    
    public void disconnect() {
        if (connected) {
            PlayerLeaveMessage leaveMessage = new PlayerLeaveMessage();
            leaveMessage.setPlayerId(playerId);
            sendMessage(leaveMessage);
        }
        
        running = false;
        connected = false;
        
        if (socket != null) {
            socket.close();
        }
        
        executor.shutdown();
        scheduler.shutdown();
        
        System.out.println("Disconnected from server");
    }
}
