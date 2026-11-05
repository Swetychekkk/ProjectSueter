package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

/**
 * Снаряд — в текущей игре это молния, которую выпускает персонаж.
 *
 * Появление: снаряд плавно "вырастает" от персонажа (масштаб 0.3 -> 1)
 * и одновременно проявляется (прозрачность 0 -> 1).
 *
 * Idle: пока снаряд жив, он мерцает, отражаясь по Y (простой двухкадровый эффект).
 */
public class Projectile {
    private static final float SPAWN_DELAY = 0.2f;   // пауза, пока персонаж замахивается
    private static final float APPEAR_TIME = 0.16f;  // длительность появления
    private static final float FLICKER_TIME = 0.15f; // период мерцания (mirror по Y)
    private static final float LIFETIME = 1.2f;      // сколько живёт снаряд

    private final Texture texture;
    private final float scale;
    private final float offsetX;
    private final float offsetY;

    private boolean active = false;
    private float age = 0f;
    private float x;
    private float y;
    private boolean flipX = false;

    public Projectile(String texturePath, float scale, float offsetX, float offsetY) {
        this.texture = new Texture(texturePath);
        this.scale = scale;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    /**
     * Запускает снаряд из точки персонажа.
     *
     * @param characterX координата персонажа по X
     * @param characterY координата персонажа по Y
     * @param flipX      смотрит ли персонаж влево (снаряд появится слева)
     */
    public void spawn(float characterX, float characterY, boolean flipX) {
        this.flipX = flipX;
        this.x = flipX ? characterX - offsetX : characterX + offsetX;
        this.y = characterY + offsetY;
        this.age = -SPAWN_DELAY;
        this.active = true;
    }

    public boolean isActive() {
        return active;
    }

    public void update(float delta) {
        if (!active) return;

        age += delta;
        if (age >= LIFETIME) {
            active = false;
        }
    }

    public void draw(Batch batch) {
        if (!active || age < 0f) return;

        float fullWidth = texture.getWidth() * scale;
        float fullHeight = texture.getHeight() * scale;

        // появление: масштаб и прозрачность растут от 0 до 1 (ease out)
        float t = Math.min(1f, age / APPEAR_TIME);
        float ease = 1f - (1f - t) * (1f - t);
        float grow = 0.3f + 0.7f * ease;

        float drawWidth = fullWidth * grow;
        float drawHeight = fullHeight * grow;

        // растём "от персонажа": для левого направления фиксируем правый край
        float drawX = flipX ? x + (fullWidth - drawWidth) : x;
        float drawY = y + (fullHeight - drawHeight) / 2f;

        // idle-мерцание: каждый FLICKER_TIME отражаем снаряд по Y
        boolean flickerFlipY = ((int) (age / FLICKER_TIME) & 1) == 1;

        batch.setColor(1f, 1f, 1f, ease);
        batch.draw(
            texture,
            drawX, drawY,
            drawWidth, drawHeight,
            0, 0,
            texture.getWidth(), texture.getHeight(),
            flipX, flickerFlipY
        );
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        texture.dispose();
    }
}
