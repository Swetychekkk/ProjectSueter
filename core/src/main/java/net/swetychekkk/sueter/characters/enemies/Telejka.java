package net.swetychekkk.sueter.characters.enemies;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import net.swetychekkk.sueter.assets.Animations;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;
import net.swetychekkk.sueter.suetergame;

/**
 * Тележка: стоит на месте, пока игрок далеко.
 * Как только игрок попадает в радиус — едет в его сторону до края экрана
 * и наносит урон при столкновении.
 */
public class Telejka extends Enemy {
    private static final float DETECT_RADIUS = 360f;
    private static final float CHARGE_SPEED = 420f;
    private static final float CHARGE_COOLDOWN = 1.2f;
    /** В этом радиусе от тележки нажатие Space считается уворотом. */
    private static final float DODGE_RADIUS = 220f;
    /** Сколько времени действует уворот после нажатия. */
    private static final float DODGE_TIME = 0.35f;

    private float cooldownTimer = 0f;
    private float chargeDirection = 1f;
    private float dodgeTimer = 0f;
    private boolean hitThisCharge = false;
    private boolean hasDetectedPlayer = false;

    public Telejka(float x, float y) {
        super(x, y, 180f,
            Animations.load("cart_ss.png", 77, 77, 4, 0.15f),
            20f, 0.3f, 60f);

        attackDamage = 65f;
        attackRange = 60f;
    }

    @Override
    public void updateCombat(net.swetychekkk.sueter.characters.Character target, float delta) {
        if (isDummy) return;

        if (isDead() || target == null || target.isDead()) {
            if (isAttacking()) {
                endAttack();
            }
            return;
        }
        if (dodgeTimer > 0f) {
            dodgeTimer = Math.max(0f, dodgeTimer - delta);
        }

        // уворот срабатывает только по нажатию (не по удержанию) и только рядом с тележкой
        if (dodgeTimer <= 0f
            && isInDodgeRange(target)
            && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            dodgeTimer = DODGE_TIME;
        }

        if (cooldownTimer > 0f) {
            cooldownTimer = Math.max(0f, cooldownTimer - delta);
        }
        if (isAttacking()) {
            if (!hitThisCharge && isInAttackRange(target)) {
                hitThisCharge = true; // этот рывок больше не может ударить

                if (dodgeTimer > 0f) {
                    dodgeTimer = 0f; // уворот потрачен
                } else {
                    attack(target);
                }
            }
            return;
        }
        if (!hasDetectedPlayer && isInRadius(target)) {
            hasDetectedPlayer = true;
        }

        if (hasDetectedPlayer && cooldownTimer <= 0f) {
            chargeDirection = target.getCenterX() >= getCenterX() ? 1f : -1f;
            faceDirection(chargeDirection);
            hitThisCharge = false;
            beginAttack();
        }
    }
    @Override
    public void move(net.swetychekkk.sueter.characters.Character character, float delta) {
        if (isDummy) {
            isIdle = true;
            return;
        }

        if (!isAttacking()) {
            isIdle = true;
            return;
        }
        isIdle = false;
        float nextX = position.x + chargeDirection * CHARGE_SPEED * delta;
        float minX = 0f;
        float maxX = suetergame.SCR_WIDTH - getWidth();
        if (nextX <= minX || nextX >= maxX) {
            nextX = Math.max(minX, Math.min(maxX, nextX));
            setPosition(nextX, position.y);
            endAttack();
            cooldownTimer = CHARGE_COOLDOWN;
            isIdle = true;
            return;
        }

        setPosition(nextX, position.y);
    }

    private boolean isInRadius(net.swetychekkk.sueter.characters.Character target) {
        float dx = target.getCenterX() - getCenterX();
        float dy = target.getCenterY() - getCenterY();
        return dx * dx + dy * dy <= DETECT_RADIUS * DETECT_RADIUS;
    }
    private boolean isInDodgeRange(Character target) {
        float dx = target.getCenterX() - getCenterX();
        float dy = target.getCenterY() - getCenterY();
        return dx * dx + dy * dy <= DODGE_RADIUS * DODGE_RADIUS;
    }
}
