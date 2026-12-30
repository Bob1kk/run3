package ru.samsung.gamestudio;

public class GameDifficulty {

    private static final int FIRST_LEVEL_SCORE = 200;
    private static final int FIRST_LEVEL_STEP = 300;
    private static final int LEVEL_STEP_INCREASE = 100;
    private static final long BASE_TRASH_SPAWN_COOLDOWN = 2000;
    private static final long TRASH_COOLDOWN_STEP = 110;
    private static final long MIN_TRASH_SPAWN_COOLDOWN = 500;
    private static final float BASE_POWER_UP_CHANCE = 0.30f;
    private static final float POWER_UP_CHANCE_STEP = 0.04f;
    private static final float MAX_POWER_UP_DROP_CHANCE = 0.4f;
    private static final int MINI_BOSS_START_LEVEL = 2;
    private static final float MINI_BOSS_BASE_CHANCE = 0.05f;
    private static final float MINI_BOSS_CHANCE_STEP = 0.015f;
    private static final float RED_MINI_BOSS_CHANCE = 0.3f;
    private static final float BOSS_POWER_UP_DROP_MULTIPLIER = 3f;

    private int score;
    private int level;

    public void update(int score) {
        this.score = Math.max(0, score);
        int currentLevel = 0;
        int nextThreshold = FIRST_LEVEL_SCORE;
        int thresholdStep = FIRST_LEVEL_STEP;
        while (this.score >= nextThreshold) {
            currentLevel += 1;
            nextThreshold += thresholdStep;
            thresholdStep += LEVEL_STEP_INCREASE;
        }
        this.level = currentLevel;
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public long getTrashSpawnCooldown() {
        return Math.max(
                MIN_TRASH_SPAWN_COOLDOWN,
                BASE_TRASH_SPAWN_COOLDOWN - level * TRASH_COOLDOWN_STEP
        );
    }

    public float getPowerUpDropChance() {
        return Math.min(
                MAX_POWER_UP_DROP_CHANCE,
                BASE_POWER_UP_CHANCE + level * POWER_UP_CHANCE_STEP
        );
    }

    public float getMiniBossChance() {
        if (level < MINI_BOSS_START_LEVEL) {
            return 0f;
        }
        return MINI_BOSS_BASE_CHANCE + (level - MINI_BOSS_START_LEVEL) * MINI_BOSS_CHANCE_STEP;
    }

    public boolean shouldSpawnRedMiniBoss() {
        return Math.random() < RED_MINI_BOSS_CHANCE;
    }

    public float getBossPowerUpDropChance() {
        return Math.min(
                MAX_POWER_UP_DROP_CHANCE,
                getPowerUpDropChance() * BOSS_POWER_UP_DROP_MULTIPLIER
        );
    }
}
