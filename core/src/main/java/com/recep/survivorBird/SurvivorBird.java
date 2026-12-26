package com.recep.survivorBird;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.TextureData;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Circle;

import java.util.Random;

public class SurvivorBird extends ApplicationAdapter {

    // Physics variables
    final float gravity = 0.1f;
    // Graphics variables
    SpriteBatch batch;
    BitmapFont font;
    // Game variables
    float elapsed;
    float screenWidth;
    float screenHeight;
    int gameState;
    int score;
    boolean isScored;

    // Background variables
    Texture background;
    Animation<TextureData> backgroundAnimation;

    // Character variables
    TextureRegion character;
    Animation<TextureRegion> characterAnimation;
    Circle characterCircle;
    float characterX;
    float characterY;
    float characterWidth;
    float characterHeight;
    float characterSpeed;

    // Enemy variables
    final Random random = new Random();
    TextureRegion enemy;
    Animation<TextureRegion> enemyAnimation;
    Circle[] enemyCircles;
    float enemyX;
    float[] enemyY;
    float enemyWidth;
    float enemyHeight;
    float enemySpeed;
    int enemyCounter;

    @Override
    public void create() {
        // Initialize graphics
        batch = new SpriteBatch();

        // Initialize font
        font = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);

        // Initialize game variables
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        gameState = 0;
        score = 0;
        isScored = false;

        // Initialize background
        backgroundAnimation = GifDecoder.loadOpaqueFrames(Animation.PlayMode.LOOP, Gdx.files.internal("Background.gif").read());
        background = new Texture(backgroundAnimation.getKeyFrame(0));

        // Initialize character
        characterAnimation = GifDecoder.loadGIFAnimation(Animation.PlayMode.LOOP, Gdx.files.internal("Character.gif").read());
        characterCircle = new Circle();
        characterX = screenWidth / 10;
        characterY = screenHeight / 2;
        characterSpeed = 0;

        // Initialize enemy
        enemyAnimation = GifDecoder.loadGIFAnimation(Animation.PlayMode.LOOP, Gdx.files.internal("Enemy.gif").read());
        enemySpeed = 5;
        enemyX = screenWidth;
        enemyCounter = 1;
        enemyY = new float[enemyCounter];
        enemyCircles = new Circle[enemyCounter];
    }

    @Override
    public void render() {
        // Calculate elapsed time
        float deltaTime = Gdx.graphics.getDeltaTime();
        elapsed += deltaTime;

        // Speeds are in pixels per frame at 60 FPS, so scale them by the time that has passed.
        // The limit keeps a long pause between frames from moving objects through each other.
        float step = Math.min(deltaTime, 0.05f) * 60;

        Gdx.gl.glClearColor(1, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Set background
        TextureData backgroundFrame = backgroundAnimation.getKeyFrame(elapsed * 0.4f + enemySpeed * 1.2f);
        if (background.getTextureData() != backgroundFrame)
            background.load(backgroundFrame);

        // Below 1080p, keep the proportions of a 1080p screen. Otherwise, the bird cannot fit between the enemies.
        float scale = Math.min(1, (float) Math.pow(screenHeight / 1080, 2));

        // Set character
        character = characterAnimation.getKeyFrame(elapsed);
        characterWidth = character.getRegionWidth() / screenWidth * 1200 * scale;
        characterHeight = character.getRegionHeight() / screenHeight * 1200 * scale;

        // Set enemy
        enemy = enemyAnimation.getKeyFrame(elapsed);
        enemyWidth = enemy.getRegionWidth() / screenWidth * 1300 * scale;
        enemyHeight = enemy.getRegionHeight() / screenHeight * 1300 * scale;

        // Draw frame
        batch.begin();
        batch.draw(background, 0, 0, screenWidth, screenHeight);

        // Draw character
        batch.draw(character, characterX, characterY, characterWidth, characterHeight);
        characterCircle = new Circle(characterX + characterWidth / 2, characterY + characterHeight / 2, characterWidth / 2);

        // Game started
        if (gameState == 1) {
            // Draw score, away from the camera cutout
            drawText("Score: " + score, Color.WHITE, 2, Gdx.graphics.getSafeInsetLeft() + 20, screenHeight - 20);

            // Move character
            if (Gdx.input.isTouched()) {
                // Jump
                if (characterSpeed > gravity * 2)
                    characterSpeed = Math.max(0, characterSpeed - gravity * 2 * step);
                if (characterY <= screenHeight - characterHeight)
                    characterY += screenHeight * 0.01f * step;
            } else {
                // Fall
                if (characterY > 0) {
                    // Decrease character speed
                    characterSpeed += gravity * step;
                    characterY -= characterSpeed * step;
                } else {
                    // End game
                    gameState = 2;
                    drawEndScreen();
                }
            }

            // Draw enemy
            for (int i = 0; i < enemyCounter; i++) {
                batch.draw(enemy, enemyX, enemyY[i], enemyWidth, enemyHeight);
                enemyCircles[i] = new Circle(enemyX + enemyWidth / 2, enemyY[i] + enemyHeight / 2, enemyHeight / 2);
            }

            // Move enemy
            enemyX -= enemySpeed * step;
            if (enemySpeed < 40)
                enemySpeed *= (float) Math.pow(1.001f, step);

            // Increase score
            if (characterX > enemyX && !isScored) {
                score++;
                isScored = true;
            }

            // Check collision
            for (int i = 0; i < enemyCounter; i++) {
                if (characterCircle.overlaps(enemyCircles[i])) {
                    // End game
                    gameState = 2;
                    drawEndScreen();
                }
            }

            // Delete old enemies and draw new ones
            if (enemyX < 0 - enemyHeight) {
                // Increase enemy counter
                if (enemySpeed > 30 && enemyCounter < 5) {
                    enemyCounter++;
                    enemyY = new float[enemyCounter];
                    enemyCircles = new Circle[enemyCounter];
                    enemySpeed = 5;
                }

                // Draw new enemies
                placeEnemies();

                // Reset enemies' position
                enemyX = screenWidth;

                // Reset score
                isScored = false;
            }
        } else if (gameState == 0) {
            // Game not started
            if (Gdx.input.justTouched()) {
                // Start game
                gameState = 1;

                // Draw first enemies
                placeEnemies();
            }

            // Draw start screen
            drawText("Tap To Start", Color.BLUE, 3, (screenWidth - 867) / 2, (screenHeight + 114) / 2);
        } else {
            // Game over
            if (Gdx.input.justTouched()) {
                // Restart game
                gameState = 1;

                // Reset game
                characterY = screenHeight / 2;
                characterSpeed = 0;
                enemySpeed = 5;
                enemyCircles = new Circle[enemyCounter];
                enemyCounter = 1;
                enemyX = screenWidth;
                enemyY = new float[enemyCounter];
                placeEnemies();
                score = 0;
                isScored = false;
            } else {
                // Draw end screen
                drawEndScreen();
            }
        }
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        background.dispose();
        for (TextureData frame : backgroundAnimation.getKeyFrames())
            frame.consumePixmap().dispose();
        disposeAnimation(characterAnimation);
        disposeAnimation(enemyAnimation);
    }

    // All frames of a bird or enemy animation share one texture, which does not dispose the pixmap it was created from.
    private void disposeAnimation(Animation<TextureRegion> animation) {
        Texture texture = animation.getKeyFrame(0).getTexture();
        Pixmap pixmap = texture.getTextureData().consumePixmap();
        texture.dispose();
        pixmap.dispose();
    }

    // Puts each enemy at a random height inside its own horizontal slot.
    private void placeEnemies() {
        float slotHeight = screenHeight / enemyCounter;
        // nextInt throws an exception if an enemy is taller than its slot and the bound is not positive.
        int bound = Math.max(1, (int) (slotHeight - enemyHeight));
        for (int i = 0; i < enemyCounter; i++)
            enemyY[i] = slotHeight * i + random.nextInt(bound);
    }

    private void drawText(String text, Color color, float scale, float x, float y) {
        font.setColor(color);
        font.getData().setScale(scale);
        font.draw(batch, text, x, y);
    }

    private void drawEndScreen() {
        drawText("Your Score: " + score, Color.BLACK, 2.2f, (screenWidth - 758.99994f) / 2, (screenHeight + 83.6f) / 2 + 150);
        drawText("Game Over", Color.RED, 3, (screenWidth - 780) / 2, (screenHeight + 114) / 2);
        drawText("Tap To Restart", Color.WHITE, 2.2f, (screenWidth - 761.19995f) / 2, (screenHeight + 83.6f) / 2 - 150);
    }
}
