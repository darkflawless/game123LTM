package com.example.myGame;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MainGame extends ApplicationAdapter {
    SpriteBatch batch;
    BitmapFont font;
    ShapeRenderer shapeRenderer;
    OrthographicCamera camera;

    // Game objects
    Vector2 playerPosition;
    Vector2 playerVelocity;
    float playerSize = 30f;

    // Game state
    boolean isJumping = false;
    float gravity = -500f;
    float jumpSpeed = 300f;
    float groundLevel = 100f;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setColor(Color.WHITE);
        font.getData().setScale(2f);

        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, 640, 480);

        // Initialize player
        playerPosition = new Vector2(100, groundLevel);
        playerVelocity = new Vector2(0, 0);
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();

        // Handle input
        handleInput();

        // Update game logic
        updatePlayer(deltaTime);

        // Clear screen
        Gdx.gl.glClearColor(0.2f, 0.3f, 0.8f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        // Draw shapes
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Draw ground
        shapeRenderer.setColor(0.2f, 0.8f, 0.2f, 1);
        shapeRenderer.rect(0, 0, 640, groundLevel);

        // Draw player
        shapeRenderer.setColor(1, 0.5f, 0.2f, 1);
        shapeRenderer.rect(playerPosition.x, playerPosition.y, playerSize, playerSize);

        shapeRenderer.end();

        // Draw text
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.draw(batch, "LibGDX Example Game", 10, 460);
        font.draw(batch, "Use SPACE to jump, A/D to move", 10, 430);
        font.draw(batch, "FPS: " + Gdx.graphics.getFramesPerSecond(), 10, 400);
        font.draw(batch, "Player X: " + (int)playerPosition.x + " Y: " + (int)playerPosition.y, 10, 370);
        batch.end();
    }

    private void handleInput() {
        // Movement
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            playerPosition.x -= 200 * Gdx.graphics.getDeltaTime();
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            playerPosition.x += 200 * Gdx.graphics.getDeltaTime();
        }

        // Jumping
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && !isJumping) {
            playerVelocity.y = jumpSpeed;
            isJumping = true;
        }

        // Keep player on screen
        if (playerPosition.x < 0) playerPosition.x = 0;
        if (playerPosition.x > 640 - playerSize) playerPosition.x = 640 - playerSize;
    }

    private void updatePlayer(float deltaTime) {
        // Apply gravity
        if (isJumping) {
            playerVelocity.y += gravity * deltaTime;
            playerPosition.y += playerVelocity.y * deltaTime;

            // Check if landed
            if (playerPosition.y <= groundLevel) {
                playerPosition.y = groundLevel;
                playerVelocity.y = 0;
                isJumping = false;
            }
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapeRenderer.dispose();
    }
}
