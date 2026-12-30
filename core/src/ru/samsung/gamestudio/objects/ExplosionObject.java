package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class ExplosionObject {

    private static final int CELL_SIZE = 128;
    private static final float FRAME_DURATION = 0.04f;

    private final Animation<TextureRegion> animation;
    private final Texture texture;
    private final float x;
    private final float y;
    private final int width;
    private final int height;
    private float stateTime = 0f;

    public ExplosionObject(String texturePath, int frameCount, float x, float y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        texture = new Texture(texturePath);
        TextureRegion[][] grid = TextureRegion.split(texture, CELL_SIZE, CELL_SIZE);

        TextureRegion[] frames = new TextureRegion[frameCount];
        int index = 0;
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                if (index < frameCount) {
                    frames[index++] = grid[row][col];
                }
            }
        }

        animation = new Animation<>(FRAME_DURATION, frames);
        animation.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public void update(float delta) {
        stateTime += delta;
    }

    public boolean isFinished() {
        return animation.isAnimationFinished(stateTime);
    }

    public void draw(SpriteBatch batch) {
        TextureRegion currentFrame = animation.getKeyFrame(stateTime);
        batch.draw(currentFrame,
                x - width / 2f,
                y - height / 2f,
                width,
                height);
    }

    public void dispose() {
        texture.dispose();
    }
}
