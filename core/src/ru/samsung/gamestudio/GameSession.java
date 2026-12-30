package ru.samsung.gamestudio;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.managers.MemoryManager;

import java.util.ArrayList;


public class GameSession {

    private static final int SUPER_BOSS_SCORE_STEP = 5000;

    public GameState state;
    long nextTrashSpawnTime;
    long sessionStartTime;
    long pauseStartTime;
    private int score;
    private int nextSuperBossScore;
    private int destructionScore;
    int destructedTrashNumber;
    private final GameDifficulty difficulty = new GameDifficulty();

    public GameSession() {
    }

    public void startGame() {
        state = GameState.PLAYING;
        score = 0;
        destructionScore = 0;
        destructedTrashNumber = 0;
        sessionStartTime = TimeUtils.millis();
        difficulty.update(score);
        nextTrashSpawnTime = sessionStartTime + difficulty.getTrashSpawnCooldown();
        nextSuperBossScore = SUPER_BOSS_SCORE_STEP;
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        pauseStartTime = TimeUtils.millis();
    }

    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - pauseStartTime;
    }

    public void endGame() {
        updateScore();
        state = GameState.ENDED;
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }
        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore()) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    public void destructionRegistration(int reward) {
        destructedTrashNumber += 1;
        destructionScore += reward;
    }

    public void updateScore() {
        score = (int) ((TimeUtils.millis() - sessionStartTime) / 500) + destructionScore;
        difficulty.update(score);
    }

    public int getScore() {
        return score;
    }

    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            nextTrashSpawnTime = TimeUtils.millis() + difficulty.getTrashSpawnCooldown();
            return true;
        }
        return false;
    }

    public GameDifficulty getDifficulty() {
        return difficulty;
    }

    public boolean shouldSpawnSuperBoss() {
        if (score >= nextSuperBossScore) {
            while (score >= nextSuperBossScore) {
                nextSuperBossScore += SUPER_BOSS_SCORE_STEP;
            }
            return true;
        }
        return false;
    }
}
