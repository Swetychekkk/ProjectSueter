package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class Lighting {
    private static final float SPAWN_DELAY = 0.2f;
    private static final float APPEAR_TIME = 0.16f;
    private static final float FLICKER_TIME = 0.15f;
    private static final float LIFETIME = 1.2f;

    private static final float HITBOX_INSET = 0.12f;

    private final Texture texture;
    private final float scale;
    private final float offsetX;
    private final float offsetY;

    private float damage;
    private boolean piercing = true;

    private boolean active = false;
    private float age = 0f;
    private float x;
    private float y;
    private boolean flipX = false;
    private float drawX, drawY, drawWidth, drawHeight, alpha;
    private boolean flickerFlipY;

    private final Rectangle bounds = new Rectangle();
    private final Array<Enemy> hitEnemies = new Array<>();

    public Lighting(String texturePath, float scale, float offsetX, float offsetY) {
        this(texturePath, scale, offsetX, offsetY, 60f);
    }

    public Lighting(String texturePath, float scale, float offsetX, float offsetY, float damage) {
        this.texture = new Texture(texturePath);
        this.scale = scale;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.damage = damage;
    }
    public void spawn(float characterX, float characterY, boolean flipX) {
        this.flipX = flipX;
        this.x = flipX ? characterX - offsetX : characterX + offsetX;
        this.y = characterY + offsetY;
        this.age = -SPAWN_DELAY;
        this.active = true;
        this.hitEnemies.clear();
    }

    public boolean isActive() {
        return active;
    }

    public void update(float delta) {
        if (!active) return;

        age += delta;
        if (age >= LIFETIME) {
            active = false;
            hitEnemies.clear();
        }
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public boolean isPiercing() {
        return piercing;
    }

    public void setPiercing(boolean piercing) {
        this.piercing = piercing;
    }
    public boolean attemptToDamage(Enemy enemy) {
        if (enemy == null || enemy.isDead()) return false;
        if (!canHit(enemy)) return false;
        if (!getBounds().overlaps(enemy.getBounds())) return false;
        hitEnemies.add(enemy);
        return true;
    }
    public boolean canHit(Enemy enemy) {
        return active
            && age >= 0f
            && !hitEnemies.contains(enemy, true);
    }
    public Rectangle getBounds() {
        visualUpd();
        float insetX = drawWidth * HITBOX_INSET;
        float insetY = drawHeight * HITBOX_INSET;
        return bounds.set(drawX + insetX, drawY + insetY,
            drawWidth - insetX * 2f, drawHeight - insetY * 2f);
    }

    public void draw(Batch batch) {
        visualUpd();
        if (!active || age < 0f) return;

        batch.setColor(1f, 1f, 1f, alpha);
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
    private void visualUpd() {
        if (!active || age < 0f) {
            drawX = 0f;
            drawY = 0f;
            drawWidth = 0f;
            drawHeight = 0f;
            alpha = 0f;
            flickerFlipY = false;
            return;
        }

        float fullWidth = texture.getWidth() * scale;
        float fullHeight = texture.getHeight() * scale;
        float t = Math.min(1f, age / APPEAR_TIME);
        float ease = 1f - (1f - t) * (1f - t);
        float grow = 0.3f + 0.7f * ease;

        drawWidth = fullWidth * grow;
        drawHeight = fullHeight * grow;
        drawX = flipX ? x + (fullWidth - drawWidth) : x;
        drawY = y + (fullHeight - drawHeight) / 2f;

        alpha = ease;
        flickerFlipY = ((int) (age / FLICKER_TIME) & 1) == 1;
    }

    public void dispose() {
        texture.dispose();
    }
}
