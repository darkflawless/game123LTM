package com.example.myGame.common;

/**
 * Enum định nghĩa các chế độ networking để demo
 * Dùng để minh họa sự khác biệt giữa State Sync và Input Sync
 */
public enum NetworkingMode {
    /**
     * Chế độ STATE SYNC (Authoritative Server)
     * - Client gửi yêu cầu (input) lên server
     * - Server xử lý logic và tính toán state mới
     * - Server gửi TOÀN BỘ STATE về tất cả client
     * - Ưu điểm: Ít desync, server làm chủ
     * - Nhược điểm: Tốn băng thông
     */
    STATE_SYNC,
    
    /**
     * Chế độ INPUT SYNC (Deterministic)
     * - Client gửi input lên server và các client khác
     * - MỖI CLIENT TỰ TÍNH logic từ input nhận được
     * - Yêu cầu logic hoàn toàn deterministic
     * - Ưu điểm: Tiết kiệm băng thông
     * - Nhược điểm: Dễ bị desync nếu logic không đồng nhất
     */
    INPUT_SYNC
}