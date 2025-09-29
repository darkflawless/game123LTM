# Game Bắn Súng Mạng - Networking Concepts Demo

## Tổng Quan
Đây là một game bắn súng 2D đơn giản được thiết kế để minh họa 3 khái niệm quan trọng trong game networking:

1. **PREDICTION** (Dự đoán) - Client-side prediction cho phản hồi tức thì
2. **RECONCILIATION** (Hòa giải) - Sửa chữa sự khác biệt giữa client và server
3. **INTERPOLATION** (Nội suy) - Làm mượt chuyển động của các player khác

## Cấu Trúc Dự Án

```
core/src/main/java/com/example/myGame/
├── common/                 # Shared code giữa client và server
│   ├── GameState.java     # Trạng thái game chung
│   ├── Player.java        # Entity người chơi
│   ├── Bullet.java        # Entity đạn
│   ├── NetworkMessage.java # Base class cho messages
│   ├── PlayerInputMessage.java
│   ├── GameStateUpdateMessage.java
│   ├── PlayerJoinMessage.java
│   ├── PlayerLeaveMessage.java
│   ├── PingMessage.java
│   └── PongMessage.java
├── server/                # Server code
│   ├── GameServer.java    # Main server logic
│   └── ClientInfo.java    # Client connection info
├── client/                # Client networking code
│   └── GameClient.java    # Client networking logic
├── ShootingGame.java      # LibGDX game client
└── MainGame.java          # Original demo (có thể xóa)
```

## Cách Chạy Game

### 1. Chạy Server
```bash
# Compile và chạy server
./gradlew build
java -cp core/build/classes/java/main com.example.myGame.server.GameServer
```

### 2. Chạy Client(s)
```bash
# Chạy client LibGDX
./gradlew lwjgl3:run
```

Hoặc từ IDE:
- Chạy `GameServer.main()` để start server
- Chạy `Lwjgl3Launcher.main()` để start client

## Networking Concepts Được Minh Họa

### 1. PREDICTION (Dự đoán)
- **Màu xanh lá**: Vị trí dự đoán của player
- Client ngay lập tức cập nhật vị trí player khi nhận input
- Không cần chờ server phản hồi → phản hồi tức thì
- Toggle: Phím F1

### 2. RECONCILIATION (Hòa giải)
- Tự động so sánh vị trí dự đoán với server
- Nếu sai lệch > 5 pixels → sửa chữa vị trí
- Console sẽ hiển thị "Reconciliation: Position error = X"
- Đảm bảo client không "drift" khỏi server state

### 3. INTERPOLATION (Nội suy)
- **Màu vàng**: Vị trí nội suy của players khác
- Render players ở vị trí 100ms trong quá khứ
- Làm mượt chuyển động giữa các server updates
- Toggle: Phím F2

## Controls

- **WASD**: Di chuyển
- **Mouse**: Ngắm và bắn
- **F1**: Toggle prediction visualization
- **F2**: Toggle interpolation visualization  
- **F3**: Toggle debug info

## Màu Sắc

- **Xanh dương**: Player của bạn (server position)
- **Xanh lá**: Client prediction (F1)
- **Đỏ**: Players khác (server position)
- **Vàng**: Interpolated position (F2)
- **Trắng**: Đạn

## Network Protocol

- **Protocol**: UDP
- **Port**: 12345
- **Server**: localhost
- **Tick Rate**: 60 FPS
- **Client Update**: 60 FPS

## Các Message Types

1. `PLAYER_JOIN` - Client kết nối
2. `PLAYER_INPUT` - Input từ client
3. `GAME_STATE_UPDATE` - Server gửi game state
4. `PLAYER_LEAVE` - Client disconnect
5. `PING/PONG` - Đo latency

## Tính Năng Game

- Tối đa 4 players
- Health system (100 HP)
- Bullet collision detection
- Auto respawn khi chết
- Real-time multiplayer

## Debugging

Server console sẽ hiển thị:
- Player connections/disconnections
- Reconciliation events
- Network errors

Client console sẽ hiển thị:
- Connection status
- Ping times
- Toggle states

## Mở Rộng

Có thể thêm:
- Lag compensation
- Delta compression
- Client-side hit detection
- Spectator mode
- Replay system

## Troubleshooting

1. **Server không start**: Kiểm tra port 12345 có bị chiếm không
2. **Client không connect**: Đảm bảo server đang chạy trước
3. **Lag cao**: Chạy server và client trên cùng máy để test
4. **Reconciliation liên tục**: Có thể do network jitter

## Technical Notes

- Server là authoritative (quyết định cuối cùng)
- Client chỉ dự đoán, server validate
- State synchronization mỗi 16ms (~60 FPS)
- Bullet physics chạy trên server
- Collision detection server-side only
