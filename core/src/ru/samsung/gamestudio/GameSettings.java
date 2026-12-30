package ru.samsung.gamestudio;

public class GameSettings {

    // Device settings

    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    // Physics settings

    public static final float STEP_TIME = 1f / 60f;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;
    public static final float SCALE = 0.05f;

    public static final float BASE_SHIP_FORCE_RATIO = 8;
    public static final float SHIP_FORCE_RATIO_STEP = 0.25f;
    public static float SHIP_FORCE_RATIO = BASE_SHIP_FORCE_RATIO;

    public static float TRASH_VELOCITY = 20;
    public static final int BASE_SHOOTING_COOL_DOWN = 850; // in [ms] - milliseconds
    public static final int SHOOTING_COOLDOWN_STEP = 40;
    public static final int RED_ATTACK_SPEED_LIMIT_STEP = 100;
    public static final int BASE_MIN_SHOOTING_COOL_DOWN = 500;
    public static int MIN_SHOOTING_COOL_DOWN = BASE_MIN_SHOOTING_COOL_DOWN;
    public static int SHOOTING_COOL_DOWN = BASE_SHOOTING_COOL_DOWN; // in [ms] - milliseconds

    public static final int BASE_BULLET_VELOCITY = 200; // in [m/s] - meter per second
    public static final int BULLET_VELOCITY_STEP = 6;
    public static int BULLET_VELOCITY = BASE_BULLET_VELOCITY;

    public static final int SUPER_BOSS_BASE_HP = 6;
    public static final int SUPER_BOSS_WIDTH = 680;
    public static final int SUPER_BOSS_HEIGHT = 380;
    public static final float SUPER_BOSS_VELOCITY = 7f;
    public static final int SUPER_BOSS_EXPLOSION_SIZE = 500;

    public static final int SHIP_START_LIVES = 3;
    public static final int SHIP_MAX_LIVES = 5;
    public static final int POWER_UP_SIZE = 60;
    public static final float POWER_UP_FALL_SPEED = 240f;

    public static final short TRASH_BIT = 2;
    public static final short SHIP_BIT = 4;
    public static final short BULLET_BIT = 8;

    // Object sizes

    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;
    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;
    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;

    public static final int SHIP_FIRE_WIDTH = 64;
    public static final int SHIP_FIRE_HEIGHT = 128;
    public static final int SHIP_FIRE_OVERLAP = 15;

    public static final int SHIP_EXPLOSION_SIZE = 220;
    public static final int TRASH_EXPLOSION_SIZE = 150;

    public static void resetPowerUpStats() {
        SHIP_FORCE_RATIO = BASE_SHIP_FORCE_RATIO;
        BULLET_VELOCITY = BASE_BULLET_VELOCITY;
        SHOOTING_COOL_DOWN = BASE_SHOOTING_COOL_DOWN;
        MIN_SHOOTING_COOL_DOWN = BASE_MIN_SHOOTING_COOL_DOWN;
    }

}
