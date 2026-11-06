package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

/**
 * Снаряд — в текущей игре это молния, которую выпускает персонаж.
 *
 * Появление: снаряд плавно "вырастает" от персонажа (масштаб 0.3 -> 1)
 * и одновременно проявляется (прозрачность 0 -> 1).
 *
 * Idle: пока снаряд жив, он мерцает, отражаясь по Y (простой двухкадровый эффект).
 *
 * Попадания: у снаряда есть хитбокс, и он запоминает врагов, которых уже задел,
 * поэтому один и тот же враг не получает урон каждый кадр, пока снаряд лежит на нём.
 */
public class Projectile {
    private static final float SPAWN_DELAY = 0.2f;   // пауза, пока персонаж замахивается
    private static final float APPEAR_TIME = 0.16f;  // длительность появления
    private static final float FLICKER_TIME = 0.15f; // период мерцания (mirror по Y)
    private static final float LIFETIME = 1.2f;      // сколько живёт снаряд

    /** Насколько хитбокс меньше картинки с каждой стороны (0 — ровно по картинке). */
    private static final float HITBOX_INSET = 0.12f;

    private final Texture texture;
    private final float scale;
    private final float offsetX;
    private final float offsetY;

    private float damage;
    private boolean piercing = true; // пробивает ли снаряд всех врагов на пути

    private boolean active = false;
    private float age = 0f;
    private float x;
    private float y;
    private boolean flipX = false;

    // Геометрия текущего кадра. Считается из age, чтобы draw() и getBounds() совпадали.
    private float drawX, drawY, drawWidth, drawHeight, alpha;
    private boolean flickerFlipY;

    private final Rectangle bounds = new Rectangle();
    private final Array<Enemy> hitEnemies = new Array<>();

    public Projectile(String texturePath, float scale, float offsetX, float offsetY) {
        this(texturePath, scale, offsetX, offsetY, 60f);
    }

    public Projectile(String texturePath, float scale, float offsetX, float offsetY, float damage) {
        this.texture = new Texture(texturePath);
        this.scale = scale;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.damage = damage;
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
        this.hitEnemies.clear();
    }

    public boolean isActive() {
        return active;
    }

    public void update(float delta) {
        if (!active) return;

        age += delta;
        if (age >= LIFETIME) {
            deactivate();
        }
    }

    /** Гасит снаряд досрочно (например, если он не пробивающий и уже попал). */
    public void deactivate() {
        active = false;
        hitEnemies.clear();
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

    /**
     * Пытается нанести этому врагу урон от снаряда.
     * Возвращает true, если попадание засчитано (враг ещё не был задет этим снарядом).
     */
    public boolean tryHit(Enemy enemy) {
        if (enemy == null || enemy.isDead()) return false;
        if (!canHit(enemy)) return false;
        if (!getBounds().overlaps(enemy.getBounds())) return false;

        hitEnemies.add(enemy);
        return true;
    }

    /** Может ли этот снаряд вообще задеть врага (живой, уже вылетел, ещё не бил его). */
    public boolean canHit(Enemy enemy) {
        return active
            && age >= 0f
            && !hitEnemies.contains(enemy, true);
    }

    /** Хитбокс снаряда в мировых координатах. Возвращается общий объект — не сохранять ссылку. */
    public Rectangle getBounds() {
        computeGeometry();
        float insetX = drawWidth * HITBOX_INSET;
        float insetY = drawHeight * HITBOX_INSET;
        return bounds.set(drawX + insetX, drawY + insetY,
            drawWidth - insetX * 2f, drawHeight - insetY * 2f);
    }

    public void draw(Batch batch) {
        computeGeometry();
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

    /** Пересчитывает положение/размер так, как снаряд будет нарисован в этом кадре. */
    private void computeGeometry() {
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

        // появление: масштаб и прозрачность растут от 0 до 1 (ease out)
        float t = Math.min(1f, age / APPEAR_TIME);
        float ease = 1f - (1f - t) * (1f - t);
        float grow = 0.3f + 0.7f * ease;

        drawWidth = fullWidth * grow;
        drawHeight = fullHeight * grow;

        // растём "от персонажа": для левого направления фиксируем правый край
        drawX = flipX ? x + (fullWidth - drawWidth) : x;
        drawY = y + (fullHeight - drawHeight) / 2f;

        alpha = ease;

        // idle-мерцание: каждый FLICKER_TIME отражаем снаряд по Y
        flickerFlipY = ((int) (age / FLICKER_TIME) & 1) == 1;
    }

    public void dispose() {
        texture.dispose();
    }
}
