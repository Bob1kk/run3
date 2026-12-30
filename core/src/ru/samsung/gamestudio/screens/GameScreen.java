package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.*;
import ru.samsung.gamestudio.components.*;
import ru.samsung.gamestudio.managers.ContactManager;
import ru.samsung.gamestudio.managers.MemoryManager;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.ExplosionObject;
import ru.samsung.gamestudio.objects.PowerUps;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter {

    private MyGdxGame myGdxGame;
    GameSession gameSession;
    ShipObject shipObject;

    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    ArrayList<ExplosionObject> explosions;
    ArrayList<PowerUps> powerUps;

    ExplosionObject shipExplosion;
    boolean shipDestroyed;

    ContactManager contactManager;

    // PLAY state UI
    MovingBackgroundView backgroundView;
    ImageView topBlackoutView;
    LiveView liveView;
    TextView scoreTextView;
    ButtonView pauseButton;

    // PAUSED state UI
    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;

    // ENDED state UI
    TextView recordsTextView;
    RecordsListView recordsListView;
    ButtonView homeButton2;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();

        contactManager = new ContactManager(myGdxGame.world);

        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        explosions = new ArrayList<>();
        powerUps = new ArrayList<>();

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        pauseButton = new ButtonView(
                605, 1200,
                46, 54,
                GameResources.PAUSE_IMG_PATH
        );

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 282, 842, "Pause");
        homeButton = new ButtonView(
                138, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );
        continueButton = new ButtonView(
                393, 695,
                200, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Continue"
        );

        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 206, 842, "Last records");
        homeButton2 = new ButtonView(
                280, 365,
                160, 70,
                myGdxGame.commonBlackFont,
                GameResources.BUTTON_SHORT_BG_IMG_PATH,
                "Home"
        );

    }

    @Override
    public void show() {
        restartGame();
    }

    @Override
    public void hide() {
        myGdxGame.audioManager.stopEngineSound();
    }

    @Override
    public void render(float delta) {

        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            shipObject.startFrame();
            if (!shipObject.isAlive() && !shipDestroyed) {
                shipDestroyed = true;
                myGdxGame.audioManager.stopEngineSound();
                shipExplosion = new ExplosionObject(
                        GameResources.SHIP_EXPLOSION_IMG_PATH,
                        19,
                        shipObject.getX(), shipObject.getY(),
                        GameSettings.SHIP_EXPLOSION_SIZE, GameSettings.SHIP_EXPLOSION_SIZE
                );
                explosions.add(shipExplosion);
            }

            if (!shipDestroyed) {
                boolean superBossAlive = hasSuperBoss();
                if (!superBossAlive && gameSession.shouldSpawnSuperBoss()) {
                    clearTrash();
                    TrashObject superBoss = new TrashObject(
                            GameSettings.SUPER_BOSS_WIDTH, GameSettings.SUPER_BOSS_HEIGHT,
                            GameResources.TRASH_YELLOW_IMG_PATH,
                            myGdxGame.world,
                            TrashObject.Type.SUPER_BOSS,
                            gameSession.getDifficulty().getLevel()
                    );
                    trashArray.add(superBoss);
                } else if (!superBossAlive && gameSession.shouldSpawnTrash()) {
                    TrashObject.Type trashType = TrashObject.Type.NORMAL;
                    String trashTexturePath = GameResources.TRASH_IMG_PATH;

                    GameDifficulty difficulty = gameSession.getDifficulty();
                    if (Math.random() < difficulty.getMiniBossChance()) {
                        if (difficulty.shouldSpawnRedMiniBoss()) {
                            trashType = TrashObject.Type.RED;
                            trashTexturePath = GameResources.TRASH_RED_IMG_PATH;
                        } else {
                            trashType = TrashObject.Type.BLUE;
                            trashTexturePath = GameResources.TRASH_BLUE_IMG_PATH;
                        }
                    }

                    TrashObject trashObject = new TrashObject(
                            GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                            trashTexturePath,
                            myGdxGame.world,
                            trashType
                    );
                    trashArray.add(trashObject);
                }
            }

            if (!shipDestroyed && shipObject.needToShoot()) {
                BulletObject laserBullet = new BulletObject(
                        shipObject.getX(), shipObject.getY() + shipObject.height / 2,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        GameResources.BULLET_IMG_PATH,
                        myGdxGame.world
                );
                bulletArray.add(laserBullet);
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.shootSound.play();
            }

            updateTrash();
            updateBullets();
            updateExplosions(delta);
            updatePowerUps(delta);
            backgroundView.move();
            gameSession.updateScore();
            scoreTextView.setText("Score: " + gameSession.getScore());
            liveView.setLeftLives(shipObject.getLiveLeft());

            myGdxGame.stepWorld();

            if (shipDestroyed && shipExplosion == null) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case PLAYING:
                    if (!shipDestroyed && pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                        myGdxGame.audioManager.pauseEngineSound();
                    }
                    if (!shipDestroyed) {
                        shipObject.move(myGdxGame.touch);
                    }
                    break;

                case PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                        myGdxGame.audioManager.resumeEngineSound();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;

                case ENDED:

                    if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
            }

        }
    }

    private void draw() {

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) trash.draw(myGdxGame.batch);
        if (!shipDestroyed) shipObject.draw(myGdxGame.batch);
        for (BulletObject bullet : bulletArray) bullet.draw(myGdxGame.batch);
        for (PowerUps powerUp : powerUps) powerUp.draw(myGdxGame.batch);
        for (ExplosionObject explosion : explosions) explosion.draw(myGdxGame.batch);
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            homeButton2.draw(myGdxGame.batch);
        }

        myGdxGame.batch.end();

    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject trash = trashArray.get(i);
            boolean hasToBeDestroyed = !trash.isAlive() || !trash.isInFrame();

            if (!trash.isAlive()) {
                gameSession.destructionRegistration(trash.getScoreReward());
                int explosionSize = trash.isSuperBoss()
                        ? GameSettings.SUPER_BOSS_EXPLOSION_SIZE
                        : GameSettings.TRASH_EXPLOSION_SIZE;
                explosions.add(new ExplosionObject(
                        GameResources.TRASH_EXPLOSION_IMG_PATH,
                        16,
                        trash.getX(), trash.getY(),
                        explosionSize, explosionSize
                ));
                float dropChance = trash.isBoss()
                        ? gameSession.getDifficulty().getBossPowerUpDropChance()
                        : gameSession.getDifficulty().getPowerUpDropChance();
                if (trash.isSuperBoss()) {
                    powerUps.add(new PowerUps(
                            PowerUps.Type.ATTACK_SPEED,
                            trash.getX(),
                            trash.getY()
                    ));
                } else if (trash.isRedMiniBoss() || Math.random() < dropChance) {
                    powerUps.add(new PowerUps(trash.getX(), trash.getY(), trash.isBoss()));
                }
                if (myGdxGame.audioManager.isSoundOn) myGdxGame.audioManager.explosionSound.play(0.2f);
            } else if (!trash.isInFrame() && !shipDestroyed) {
                shipObject.missedTrashDamage();
            }

            if (hasToBeDestroyed) {
                trash.dispose();
                myGdxGame.world.destroyBody(trash.body);
                trashArray.remove(i--);
            }
        }
    }

    private boolean hasSuperBoss() {
        for (TrashObject trash : trashArray) {
            if (trash.isSuperBoss() && trash.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private void clearTrash() {
        for (int i = trashArray.size() - 1; i >= 0; i--) {
            TrashObject trash = trashArray.get(i);
            trash.dispose();
            myGdxGame.world.destroyBody(trash.body);
            trashArray.remove(i);
        }
    }

    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    private void updateExplosions(float delta) {
        for (int i = explosions.size() - 1; i >= 0; i--) {
            ExplosionObject explosion = explosions.get(i);
            explosion.update(delta);

            if (explosion.isFinished()) {
                explosion.dispose();
                explosions.remove(i);
                if (explosion == shipExplosion) {
                    shipExplosion = null;
                }
            }
        }
    }

    private void updatePowerUps(float delta) {
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUps powerUp = powerUps.get(i);
            powerUp.update(delta);

            if (!shipDestroyed && powerUp.isCollectedBy(shipObject)) {
                powerUp.apply(shipObject);
                if (myGdxGame.audioManager.isSoundOn) {
                    myGdxGame.audioManager.powerUpSound.play(0.8f);
                }
                powerUp.dispose();
                powerUps.remove(i);
            } else if (powerUp.isOutOfScreen()) {
                powerUp.dispose();
                powerUps.remove(i);
            }
        }
    }

    private void restartGame() {

        myGdxGame.audioManager.stopEngineSound();

        for (ExplosionObject explosion : explosions) {
            explosion.dispose();
        }
        explosions.clear();
        for (PowerUps powerUp : powerUps) {
            powerUp.dispose();
        }
        powerUps.clear();
        GameSettings.resetPowerUpStats();
        shipExplosion = null;
        shipDestroyed = false;

        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject trash = trashArray.get(i);
            trash.dispose();
            myGdxGame.world.destroyBody(trash.body);
            trashArray.remove(i--);
        }

        if (shipObject != null) {
            myGdxGame.world.destroyBody(shipObject.body);
            shipObject.dispose();
        }

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        bulletArray.clear();
        gameSession.startGame();
        myGdxGame.audioManager.startEngineSound();
    }

}
