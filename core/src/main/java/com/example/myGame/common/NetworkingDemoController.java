package com.example.myGame.common;

/**
 * Controller để demo và so sánh 2 chế độ networking
 * Dùng cho bài thuyết trình về State Sync vs Input Sync
 */
public class NetworkingDemoController {
    private NetworkingMode currentMode;
    // Tạm thời comment validator để tránh compile error
    // private GameStateValidator validator;
    private int tickCount = 0;
    private boolean enableDesyncTest = false; // Cố tình tạo desync để demo
    
    // Demo tracking
    private StringBuilder demoLog;
    private boolean isRecording = false;
    
    public NetworkingDemoController() {
        this.currentMode = NetworkingMode.STATE_SYNC; // Mặc định chế độ State Sync
        // this.validator = new GameStateValidator();
        this.demoLog = new StringBuilder();
    }
    
    /**
     * Chuyển đổi chế độ demo
     */
    public void switchMode() {
        if (currentMode == NetworkingMode.STATE_SYNC) {
            currentMode = NetworkingMode.INPUT_SYNC;
            logDemo("MODE SWITCH: State Sync -> Input Sync");
            logDemo("NOTE: Clients will now calculate logic from received input");
        } else {
            currentMode = NetworkingMode.STATE_SYNC;
            logDemo("MODE SWITCH: Input Sync -> State Sync");
            logDemo("NOTE: Server will calculate and send state to clients");
        }
    }
    
    /**
     * Bật/tắt test desync (cố tình tạo lỗi để demo)
     */
    public void toggleDesyncTest() {
        enableDesyncTest = !enableDesyncTest;
        if (enableDesyncTest) {
            logDemo("WARNING: DESYNC TEST ENABLED - Artificial sync errors for demo");
        } else {
            logDemo("SUCCESS: DESYNC TEST DISABLED - Normal logic will run");
        }
    }
    
    /**
     * Xử lý tick game với chế độ hiện tại
     */
    public void processTick(GameState gameState, boolean isServer) {
        tickCount++;
        
        // Validate state theo chế độ
        if (currentMode == NetworkingMode.INPUT_SYNC) {
            // Trong chế độ Input Sync, cần kiểm tra desync nghiêm ngặt hơn
            String checksum = calculateSimpleChecksum(gameState);
            logDemo(String.format("Tick %d [%s]: Checksum = %s", 
                tickCount, 
                isServer ? "SERVER" : "CLIENT", 
                checksum.substring(0, 8) + "..."));
            
            // Nếu đang test desync, cố tình làm sai
            if (enableDesyncTest && !isServer && tickCount % 30 == 0) {
                introduceDesync(gameState);
            }
        } else {
            // Chế độ State Sync: server là nguồn truth, ít cần kiểm tra
            if (isServer && tickCount % 60 == 0) {
                logDemo(String.format("Tick %d [SERVER]: Broadcasting state...", tickCount));
            }
        }
        
        // Tạm thời comment validator call
        // validator.validateState(gameState, isServer);
    }
    
    /**
     * Cố tình tạo desync để demo (chỉ dùng cho mục đích minh họa)
     */
    private void introduceDesync(GameState gameState) {
        // Thêm sai lệch floating point nhỏ vào vị trí player đầu tiên
        Player firstPlayer = gameState.getPlayers().values().iterator().next();
        if (firstPlayer != null) {
            float currentX = firstPlayer.getX();
            firstPlayer.setX(currentX + 0.00001f); // Sai lệch rất nhỏ
            logDemo("❌ DEMO DESYNC: Thêm sai lệch +0.00001f vào player position");
        }
    }
    
    /**
     * So sánh checksum giữa server và client
     */
    public boolean compareWithServer(String serverChecksum, String clientChecksum, int tick) {
        boolean isMatch = serverChecksum.equals(clientChecksum);
        
        if (!isMatch) {
            logDemo("ALERT: DESYNC DETECTED at tick " + tick);
            logDemo("   Server checksum: " + serverChecksum.substring(0, 16) + "...");
            logDemo("   Client checksum: " + clientChecksum.substring(0, 16) + "...");
            logDemo("   => This proves Input Sync is prone to desync!");
        } else if (currentMode == NetworkingMode.INPUT_SYNC) {
            logDemo("SUCCESS: Tick " + tick + " - Server-Client perfectly synchronized");
        }
        
        return isMatch;
    }
    
    /**
     * Ghi log demo để hiển thị trong console
     */
    private void logDemo(String message) {
        String timestamp = String.format("[%02d:%02d]", tickCount / 60, tickCount % 60);
        String fullMessage = timestamp + " " + message;
        
        System.out.println(fullMessage);
        
        if (isRecording) {
            demoLog.append(fullMessage).append("\n");
        }
    }
    
    /**
     * Bắt đầu/dừng ghi log demo
     */
    public void toggleRecording() {
        isRecording = !isRecording;
        if (isRecording) {
            demoLog.setLength(0); // Clear log
            logDemo("📹 BẮT ĐẦU GHI LOG DEMO");
        } else {
            logDemo("⏹️ DỪNG GHI LOG DEMO");
        }
    }
    
    /**
     * In bảng so sánh 2 chế độ
     */
    public void printModeComparison() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("📊 SO SÁNH CHẾ ĐỘ NETWORKING");
        System.out.println("=".repeat(70));
        System.out.println("│ Tiêu chí          │ State Sync        │ Input Sync        │");
        System.out.println("├──────────────────┼──────────────────┼──────────────────┤");
        System.out.println("│ Băng thông        │ Cao (gửi state)  │ Thấp (gửi input) │");
        System.out.println("│ Khả năng desync   │ Thấp             │ Cao               │");
        System.out.println("│ Logic yêu cầu     │ Bình thường       │ Deterministic     │");
        System.out.println("│ Authoritative     │ Server quyết định │ Client tự tính    │");
        System.out.println("│ Phù hợp cho       │ MMO, Casual game  │ RTS, Fighting     │");
        System.out.println("=".repeat(70));
        System.out.println("🎯 CHẾ ĐỘ HIỆN TẠI: " + getModeDescription());
        System.out.println();
    }
    
    /**
     * Lấy mô tả chế độ hiện tại
     */
    public String getModeDescription() {
        switch (currentMode) {
            case STATE_SYNC:
                return "STATE SYNC - Server làm chủ, gửi state về client";
            case INPUT_SYNC:
                return "INPUT SYNC - Client tự tính logic từ input";
            default:
                return "UNKNOWN";
        }
    }
    
    /**
     * In hướng dẫn điều khiển demo
     */
    public void printControls() {
        System.out.println("\nDEMO CONTROLS:");
        System.out.println("  F5 - Switch mode (State Sync <-> Input Sync)");
        System.out.println("  F6 - Toggle Desync Test");
        System.out.println("  F7 - Record/stop demo log");
        System.out.println("  F8 - Compare 2 modes");
        System.out.println("  H  - Show this help");
        System.out.println();
    }
    
    /**
     * Tính checksum đơn giản cho demo
     */
    private String calculateSimpleChecksum(GameState gameState) {
        int hash = 0;
        // Hash tất cả player positions
        for (Player player : gameState.getPlayers().values()) {
            hash += (int)(player.getX() * 1000) + (int)(player.getY() * 1000);
            hash += player.getHealth();
        }
        // Hash bullets
        hash += gameState.getBullets().size();
        return String.format("%08X", hash);
    }
    
    // Getters
    public NetworkingMode getCurrentMode() { return currentMode; }
    public boolean isDesyncTestEnabled() { return enableDesyncTest; }
    public String getDemoLog() { return demoLog.toString(); }
    public int getTickCount() { return tickCount; }
}