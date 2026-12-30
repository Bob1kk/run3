package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class PowerUps {

    public enum Type {
        PROJECTILE_SPEED,
        HEALTH_UP,
        SPEED_UP,
        ATTACK_SPEED
    }

    private static final Random random = new Random();

    private final Type type;
    private final Texture texture;
    private final float x;
    private float y;
    private final int width;
    private final int height;

    public PowerUps(float x, float y) {
        this(randomType(), x, y);
    }

    public PowerUps(float x, float y, boolean fromBoss) {
        this(fromBoss ? randomBossType() : randomType(), x, y);
    }

    public PowerUps(Type type, float x, float y) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = GameSettings.POWER_UP_SIZE;
        this.height = GameSettings.POWER_UP_SIZE;
        this.texture = new Texture(getTexturePath(type));
    }

    private static Type randomType() {
        int roll = random.nextInt(100);
        if (roll < 45) {
            return Type.PROJECTILE_SPEED;
        }
        if (roll < 75) {
            return Type.HEALTH_UP;
        }
        return Type.SPEED_UP;
    }

    private static Type randomBossType() {
        int roll = random.nextInt(100);
        if (roll < 65) {
            return Type.PROJECTILE_SPEED;
        }
        if (roll < 85) {
            return Type.HEALTH_UP;
        }
        return Type.SPEED_UP;
    }

    private static String getTexturePath(Type type) {
        switch (type) {
            case PROJECTILE_SPEED:
                return GameResources.POWERUP_PROJECTILE_SPEED_IMG_PATH;
            case HEALTH_UP:
                return GameResources.POWERUP_HEALTH_UP_IMG_PATH;
            case ATTACK_SPEED:
                return GameResources.POWERUP_ATTACK_SPEED_IMG_PATH;
            default:
                return GameResources.POWERUP_SPEED_UP_IMG_PATH;
        }
    }

    public void update(float delta) {
        y -= GameSettings.POWER_UP_FALL_SPEED * delta;
    }

    public boolean isCollectedBy(ShipObject ship) {
        float pickupPadding = 25f;
        float shipLeft = ship.getX() - ship.width / 2f - pickupPadding;
        float shipRight = ship.getX() + ship.width / 2f + pickupPadding;
        float shipBottom = ship.getY() - ship.height / 2f - pickupPadding;
        float shipTop = ship.getY() + ship.height / 2f + pickupPadding;

        float left = x - width / 2f;
        float right = x + width / 2f;
        float bottom = y - height / 2f;
        float top = y + height / 2f;

        return right >= shipLeft && left <= shipRight && top >= shipBottom && bottom <= shipTop;
    }

    public void apply(ShipObject ship) {
        switch (type) {
            case PROJECTILE_SPEED:
                GameSettings.BULLET_VELOCITY += GameSettings.BULLET_VELOCITY_STEP;
                GameSettings.SHOOTING_COOL_DOWN = Math.max(
                        GameSettings.MIN_SHOOTING_COOL_DOWN,
                        GameSettings.SHOOTING_COOL_DOWN - GameSettings.SHOOTING_COOLDOWN_STEP
                );
                break;
            case HEALTH_UP:
                ship.addLife();
                break;
            case SPEED_UP:
                GameSettings.SHIP_FORCE_RATIO += GameSettings.SHIP_FORCE_RATIO_STEP;
                break;
            case ATTACK_SPEED:
                GameSettings.MIN_SHOOTING_COOL_DOWN = Math.max(
                        100,
                        GameSettings.MIN_SHOOTING_COOL_DOWN - GameSettings.RED_ATTACK_SPEED_LIMIT_STEP
                );
                break;
        }
    }

    public boolean isOutOfScreen() {
        return y + height / 2f < 0;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x - width / 2f, y - height / 2f, width, height);
    }

    public void dispose() {
        texture.dispose();
    }
}
