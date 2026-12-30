package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {

    private static final int SHIP_FIRE_CELL_WIDTH = 64;
    private static final int SHIP_FIRE_CELL_HEIGHT = 128;
    private static final int SHIP_FIRE_FRAMES = 24;
    private static final float SHIP_FIRE_FRAME_DURATION = 0.04f;
    private static final long HIT_INVULNERABILITY_MS = 2000;

    long lastShotTime;
    long lastHitTime = -HIT_INVULNERABILITY_MS;
    int livesLeft;
    private boolean hitThisFrame;

    private final Texture shipFireTexture;
    private final Animation<TextureRegion> shipFireAnimation;
    private float shipFireStateTime = 0f;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = GameSettings.SHIP_START_LIVES;

        shipFireTexture = new Texture(GameResources.SHIP_FIRE_IMG_PATH);
        TextureRegion[][] fireGrid = TextureRegion.split(
                shipFireTexture,
                SHIP_FIRE_CELL_WIDTH,
                SHIP_FIRE_CELL_HEIGHT
        );

        TextureRegion[] fireFrames = new TextureRegion[SHIP_FIRE_FRAMES];
        int index = 0;
        for (int row = 0; row < fireGrid.length; row++) {
            for (int col = 0; col < fireGrid[row].length; col++) {
                if (index < SHIP_FIRE_FRAMES) {
                    fireFrames[index++] = fireGrid[row][col];
                }
            }
        }

        shipFireAnimation = new Animation<>(SHIP_FIRE_FRAME_DURATION, fireFrames);
        shipFireAnimation.setPlayMode(Animation.PlayMode.LOOP);
    }

    public int getLiveLeft() {
        return livesLeft;
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();

        shipFireStateTime += Gdx.graphics.getDeltaTime();
        TextureRegion fireFrame = shipFireAnimation.getKeyFrame(shipFireStateTime);

        float fireX = getX() - GameSettings.SHIP_FIRE_WIDTH / 2f;
        float fireY = getY() - height / 2f
                - GameSettings.SHIP_FIRE_HEIGHT
                + GameSettings.SHIP_FIRE_OVERLAP;

        batch.draw(fireFrame,
                fireX,
                fireY,
                GameSettings.SHIP_FIRE_WIDTH,
                GameSettings.SHIP_FIRE_HEIGHT);

        super.draw(batch);
    }

    public void move(Vector3 vector3) {
        body.applyForceToCenter(new Vector2(
                        (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                        (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO),
                true
        );
    }

    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT - height / 2f)) {
            setY((int) (GameSettings.SCREEN_HEIGHT - height / 2f));
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
        if (getX() < width / 2f) {
            setX(width / 2);
        }
        if (getX() > GameSettings.SCREEN_WIDTH - width / 2f) {
            setX(GameSettings.SCREEN_WIDTH - width / 2);
        }
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    public void startFrame() {
        hitThisFrame = false;
    }

    @Override
    public void hit() {
        takeDamage(1);
    }

    public void takeDamage(int damage) {
        long now = TimeUtils.millis();
        if (hitThisFrame || livesLeft <= 0 || now - lastHitTime < HIT_INVULNERABILITY_MS) {
            return;
        }
        livesLeft = Math.max(0, livesLeft - damage);
        lastHitTime = now;
        hitThisFrame = true;
    }

    public void kill() {
        livesLeft = 0;
    }

    public void missedTrashDamage() {
        if (livesLeft <= 0) {
            return;
        }
        livesLeft = Math.max(0, livesLeft - 1);
        lastHitTime = TimeUtils.millis();
        hitThisFrame = true;
    }

    public void addLife() {
        if (livesLeft < GameSettings.SHIP_MAX_LIVES) {
            livesLeft += 1;
        }
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public void dispose() {
        shipFireTexture.dispose();
    }
}
