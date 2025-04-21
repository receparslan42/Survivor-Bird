package com.recep.survivorBird;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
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
    // Fonts
    BitmapFont scoreFont;
    BitmapFont startFont;
    BitmapFont gameOverFont;
    BitmapFont endScoreFont;
    BitmapFont restartFont;
    // Game variables
    float elapsed;
    float screenWidth;
    float screenHeight;
    int gameState;
    int score;
    boolean isScored;

    // Background variables
    TextureRegion background;
    Animation<TextureRegion> backgroundAnimation;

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

        // Initialize fonts
        scoreFont = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);
        scoreFont.setColor(Color.WHITE);
        scoreFont.getData().setScale(2);
        startFont = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);
        startFont.setColor(Color.BLUE);
        startFont.getData().setScale(3);
        gameOverFont = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);
        gameOverFont.setColor(Color.RED);
        gameOverFont.getData().setScale(3);
        endScoreFont = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);
        endScoreFont.setColor(Color.BLACK);
        endScoreFont.getData().setScale(2.2f);
        restartFont = new BitmapFont(Gdx.files.internal("fonts/Roboto.fnt"), Gdx.files.internal("fonts/Roboto.png"), false);
        restartFont.setColor(Color.WHITE);
        restartFont.getData().setScale(2.2f);

        // Initialize game variables
        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        gameState = 0;
        score = 0;
        isScored = false;

        // Initialize background
        backgroundAnimation = GifDecoder.loadGIFAnimation(Animation.PlayMode.LOOP, Gdx.files.internal("Background.gif").read());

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
        elapsed += Gdx.graphics.getDeltaTime();
        Gdx.gl.glClearColor(1, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Set background
        background = backgroundAnimation.getKeyFrame(elapsed * 0.4f + enemySpeed * 1.2f);

        // Set character
        character = characterAnimation.getKeyFrame(elapsed);
        characterWidth = character.getRegionWidth() / screenWidth * 1200;
        characterHeight = character.getRegionHeight() / screenHeight * 1200;

        // Set enemy
        enemy = enemyAnimation.getKeyFrame(elapsed);
        enemyWidth = enemy.getRegionWidth() / screenWidth * 1300;
        enemyHeight = enemy.getRegionHeight() / screenHeight * 1300;

        // Draw frame
        batch.begin();
        batch.draw(background, 0, 0, screenWidth, screenHeight);

        // Draw character
        batch.draw(character, characterX, characterY, characterWidth, characterHeight);
        characterCircle = new Circle(characterX + characterWidth / 2, characterY + characterHeight / 2, characterWidth / 2);

        // Game started
        if (gameState == 1) {
            // Draw score
            scoreFont.draw(batch, "Score: " + score, 20, screenHeight - 20);

            // Move character
            if (Gdx.input.isTouched()) {
                // Jump
                if (characterSpeed > gravity * 2)
                    characterSpeed -= gravity * 2;
                if (characterY <= screenHeight - characterHeight)
                    characterY += screenHeight * 0.01f;
            } else {
                // Fall
                if (characterY > 0) {
                    // Decrease character speed
                    characterSpeed += gravity;
                    characterY -= characterSpeed;
                } else {
                    // End game
                    gameState = 2;
                    endScoreFont.draw(batch, "Your Score: " + score, (screenWidth - 758.99994f) / 2, (screenHeight + 83.6f) / 2 + 150);
                    gameOverFont.draw(batch, "Game Over", (screenWidth - 780) / 2, (screenHeight + 114) / 2);
                    restartFont.draw(batch, "Tap To Restart", (screenWidth - 761.19995f) / 2, (screenHeight + 83.6f) / 2 - 150);
                }
            }

            // Draw enemy
            for (int i = 0; i < enemyCounter; i++) {
                batch.draw(enemy, enemyX, enemyY[i], enemyWidth, enemyHeight);
                enemyCircles[i] = new Circle(enemyX + enemyWidth / 2, enemyY[i] + enemyHeight / 2, enemyHeight / 2);
            }

            // Move enemy
            enemyX -= enemySpeed;
            if (enemySpeed < 40)
                enemySpeed *= 1.001f;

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
                    endScoreFont.draw(batch, "Your Score: " + score, (screenWidth - 758.99994f) / 2, (screenHeight + 83.6f) / 2 + 150);
                    gameOverFont.draw(batch, "Game Over", (screenWidth - 780) / 2, (screenHeight + 114) / 2);
                    restartFont.draw(batch, "Tap To Restart", (screenWidth - 761.19995f) / 2, (screenHeight + 83.6f) / 2 - 150);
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
                Random random = new Random();
                for (int i = 0; i < enemyCounter; i++)
                    enemyY[i] = screenHeight / enemyCounter * i + random.nextInt((int) (screenHeight / enemyCounter - enemyHeight));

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
                Random random = new Random();
                for (int i = 0; i < enemyCounter; i++)
                    enemyY[i] = screenHeight / enemyCounter * i + random.nextInt((int) (screenHeight / enemyCounter - enemyHeight));
            }

            // Draw start screen
            startFont.draw(batch, "Tap To Start", (screenWidth - 867) / 2, (screenHeight + 114) / 2);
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
                score = 0;
                isScored = false;
            } else {
                // Draw end screen
                endScoreFont.draw(batch, "Your Score: " + score, (screenWidth - 758.99994f) / 2, (screenHeight + 83.6f) / 2 + 150);
                gameOverFont.draw(batch, "Game Over", (screenWidth - 780) / 2, (screenHeight + 114) / 2);
                restartFont.draw(batch, "Tap To Restart", (screenWidth - 761.19995f) / 2, (screenHeight + 83.6f) / 2 - 150);
            }
        }
        batch.end();
    }
}
