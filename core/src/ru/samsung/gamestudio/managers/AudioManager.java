package ru.samsung.gamestudio.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import ru.samsung.gamestudio.GameResources;

public class AudioManager {

    public boolean isSoundOn;
    public boolean isMusicOn;

    public Music backgroundMusic;
    public Sound shootSound;
    public Sound explosionSound;
    public Sound engineSound;
    public Sound powerUpSound;

    private long engineSoundId = -1;

    public AudioManager() {
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(GameResources.BACKGROUND_MUSIC_PATH));
        shootSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.SHOOT_SOUND_PATH));
        explosionSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.DESTROY_SOUND_PATH));
        engineSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.ENGINE_SOUND_PATH));
        powerUpSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.POWERUP_SOUND_PATH));

        backgroundMusic.setVolume(0.2f);
        backgroundMusic.setLooping(true);

        updateSoundFlag();
        updateMusicFlag();
    }

    public void updateSoundFlag() {
        isSoundOn = MemoryManager.loadIsSoundOn();
        if (!isSoundOn) {
            stopEngineSound();
        }
    }

    public void updateMusicFlag() {
        isMusicOn = MemoryManager.loadIsMusicOn();

        if (isMusicOn) backgroundMusic.play();
        else backgroundMusic.stop();
    }

    public void startEngineSound() {
        if (isSoundOn && engineSoundId == -1) {
            engineSoundId = engineSound.loop(0.7f);
        }
    }

    public void stopEngineSound() {
        if (engineSoundId != -1) {
            engineSound.stop(engineSoundId);
            engineSoundId = -1;
        }
    }

    public void pauseEngineSound() {
        if (engineSoundId != -1) {
            engineSound.pause(engineSoundId);
        }
    }

    public void resumeEngineSound() {
        if (engineSoundId != -1) {
            engineSound.resume(engineSoundId);
        }
    }

}
