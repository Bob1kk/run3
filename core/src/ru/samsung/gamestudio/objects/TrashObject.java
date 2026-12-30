package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    public enum Type {
        NORMAL,
        BLUE,
        RED,
        SUPER_BOSS
    }

    private static final int paddingHorizontal = 30;
    private static final int HP_BAR_WIDTH = 110;
    private static final int HP_BAR_HEIGHT = 34;
    private static final int HP_BAR_OFFSET_Y = 8;
    private static final int SUPER_HP_BAR_WIDTH = 360;
    private static final int SUPER_HP_BAR_HEIGHT = 110;
    private static final int SUPER_HP_BAR_OFFSET_Y = 12;
    private static final int HP_BAR_SOURCE_WIDTH = 117;
    private static final int HP_BAR_SOURCE_HEIGHT = 36;
    private static final int HP_BAR_INNER_OFFSET = 5;
    private static final int HP_BAR_INNER_WIDTH = 107;
    private static final int HP_BAR_INNER_HEIGHT = 26;
    private static final Random random = new Random();

    private final Type type;
    private final int maxLives;
    private int livesLeft;
    private Texture hpBarTexture;
    private Texture superBarBgTexture;
    private Texture superBarFillTexture;

    public TrashObject(int width, int height, String texturePath, World world) {
        this(width, height, texturePath, world, Type.NORMAL, 0);
    }

    public TrashObject(int width, int height, String texturePath, World world, Type type) {
        this(width, height, texturePath, world, type, 0);
    }

    private static int getSpawnX(int width, Type type) {
        if (type == Type.SUPER_BOSS) {
            return GameSettings.SCREEN_WIDTH / 2;
        }
        return width / 2 + paddingHorizontal
                + random.nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width));
    }

    public TrashObject(int width, int height, String texturePath, World world, Type type, int difficultyLevel) {
        super(
                texturePath,
                getSpawnX(width, type),
                GameSettings.SCREEN_HEIGHT + height / 2,
                width, height,
                GameSettings.TRASH_BIT,
                world
        );

        if (type == Type.SUPER_BOSS) {
            body.setType(BodyDef.BodyType.KinematicBody);
        } else if (type == Type.RED) {
            body.getFixtureList().first().setDensity(1.0f);
            body.resetMassData();
        }

        float velocity = type == Type.SUPER_BOSS
                ? GameSettings.SUPER_BOSS_VELOCITY
                : GameSettings.TRASH_VELOCITY;
        body.setLinearVelocity(new Vector2(0, -velocity));

        this.type = type;
        if (type == Type.BLUE) {
            this.maxLives = 2;
        } else if (type == Type.RED) {
            this.maxLives = 3;
        } else if (type == Type.SUPER_BOSS) {
            this.maxLives = GameSettings.SUPER_BOSS_BASE_HP + difficultyLevel;
        } else {
            this.maxLives = 1;
        }
        this.livesLeft = maxLives;

        if (isMiniBoss()) {
            hpBarTexture = new Texture(getHpBarPath());
        }
        if (isSuperBoss()) {
            superBarBgTexture = new Texture(GameResources.HP_BAR_SUPER_BG_IMG_PATH);
            superBarFillTexture = new Texture(GameResources.HP_BAR_SUPER_FILL_IMG_PATH);
        }
    }

    public boolean isMiniBoss() {
        return type == Type.BLUE || type == Type.RED;
    }

    public boolean isSuperBoss() {
        return type == Type.SUPER_BOSS;
    }

    public boolean isRedMiniBoss() {
        return type == Type.RED;
    }

    public boolean isBoss() {
        return isMiniBoss() || isSuperBoss();
    }

    public int getScoreReward() {
        if (type == Type.BLUE) {
            return 200;
        }
        if (type == Type.RED) {
            return 400;
        }
        if (type == Type.SUPER_BOSS) {
            return 1000;
        }
        return 100;
    }

    private String getHpBarPath() {
        if (type == Type.BLUE) {
            return livesLeft >= 2
                    ? GameResources.HP_BAR_FULL_IMG_PATH
                    : GameResources.HP_BAR_HALF_IMG_PATH;
        }
        if (livesLeft >= 3) {
            return GameResources.HP_BAR_FULL_IMG_PATH;
        }
        if (livesLeft == 2) {
            return GameResources.HP_BAR_TWO_THIRDS_IMG_PATH;
        }
        return GameResources.HP_BAR_ONE_THIRD_IMG_PATH;
    }

    private void updateHpBarTexture() {
        Texture oldTexture = hpBarTexture;
        hpBarTexture = new Texture(getHpBarPath());
        if (oldTexture != null) {
            oldTexture.dispose();
        }
    }

    private void drawSuperBossBar(SpriteBatch batch) {
        float barX = getX() - SUPER_HP_BAR_WIDTH / 2f;
        float barY = getY() + height / 2f + SUPER_HP_BAR_OFFSET_Y;
        batch.draw(superBarBgTexture, barX, barY, SUPER_HP_BAR_WIDTH, SUPER_HP_BAR_HEIGHT);

        float scaleX = (float) SUPER_HP_BAR_WIDTH / HP_BAR_SOURCE_WIDTH;
        float scaleY = (float) SUPER_HP_BAR_HEIGHT / HP_BAR_SOURCE_HEIGHT;
        float fillX = barX + HP_BAR_INNER_OFFSET * scaleX;
        float fillY = barY + HP_BAR_INNER_OFFSET * scaleY;
        float fillHeight = HP_BAR_INNER_HEIGHT * scaleY;
        float maxFillWidth = HP_BAR_INNER_WIDTH * scaleX;
        float fillWidth = maxFillWidth * livesLeft / maxLives;

        batch.draw(superBarFillTexture, fillX, fillY, fillWidth, fillHeight);
    }

    @Override
    public void draw(SpriteBatch batch) {
        super.draw(batch);
        if (livesLeft <= 0) {
            return;
        }
        if (isSuperBoss()) {
            drawSuperBossBar(batch);
        } else if (isMiniBoss() && hpBarTexture != null) {
            batch.draw(
                    hpBarTexture,
                    getX() - HP_BAR_WIDTH / 2f,
                    getY() + height / 2f + HP_BAR_OFFSET_Y,
                    HP_BAR_WIDTH,
                    HP_BAR_HEIGHT
            );
        }
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        if (livesLeft <= 0) {
            return;
        }
        livesLeft -= 1;
        if (isMiniBoss() && livesLeft > 0) {
            updateHpBarTexture();
        }
    }

    public void dispose() {
        if (hpBarTexture != null) {
            hpBarTexture.dispose();
        }
        if (superBarBgTexture != null) {
            superBarBgTexture.dispose();
        }
        if (superBarFillTexture != null) {
            superBarFillTexture.dispose();
        }
    }
}
