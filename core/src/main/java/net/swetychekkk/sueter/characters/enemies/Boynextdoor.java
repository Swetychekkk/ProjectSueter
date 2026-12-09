package net.swetychekkk.sueter.characters.enemies;

import com.badlogic.gdx.graphics.g2d.Animation;

import net.swetychekkk.sueter.assets.Animations;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;

public class Boynextdoor extends Enemy {
    private static final float STOP_GAP = 1f;
    private static final float KICK_FRAME_DURATION = 0.12f;
    private static final int KICK_HIT_FRAME = 4;
    private static final float ATTACK_WINDUP = KICK_FRAME_DURATION * KICK_HIT_FRAME; // ~0.48 сек
    private static final float ATTACK_CD = 0.6f;
    private static final float HIT_COOLDOWN = 1.37f;

    private boolean hasTarget;
    private float windupTimer = 0f;
    private float cooldownTimer = 0f;

    public Boynextdoor(float x, float y) {
        super(x, y, 700f,
            Animations.load("boynextdoor_walk.png", 64, 64, 17, 0.15f), 20f, 0.3f, 60f, Animations.load("bnd_kick.png", 64, 64, 8, KICK_FRAME_DURATION, Animation.PlayMode.NORMAL));

        attackDamage = 50f;
        attackRange = 24f;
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

        if (cooldownTimer > 0f) {
            cooldownTimer = Math.max(0f, cooldownTimer - delta);
        }

        if (windupTimer > 0f) {
            windupTimer -= delta;
            if (windupTimer <= 0f) {
                windupTimer = 0f;
                if (isInAttackRange(target)) {
                    attack(target);
                }
                cooldownTimer = ATTACK_CD;
            }
            return;
        }

        if (isAttacking()) {
            if (isAttackAnimationFinished()) {
                endAttack();
            } else {
                return;
            }
        }

        if (cooldownTimer <= 0f && isInAttackRange(target)) {
            faceTarget(target);
            beginAttack();
            windupTimer = ATTACK_WINDUP;
        }
    }


    @Override
    protected void onAttackInterrupted() {
        super.onAttackInterrupted();
        windupTimer = 0f;
    }

    @Override
    protected void onHit(float damage) {
        windupTimer = 0f;
        cooldownTimer = Math.max(cooldownTimer, HIT_COOLDOWN);
    }

    @Override
    public void move(Character character, float delta) {
        if (isDummy) {
            isIdle = true;
            return;
        }

        if (isAttacking()) {
            isIdle = true;
            return;
        }

        float playerCenterX = character.getX() + character.getWidth() / 2f;
        float enemyCenterX = position.x + getWidth() / 2f;

        float playerBodyHalf = character.getBodyWidth() / 2f;
        float enemyBodyHalf = getBodyWidth() / 2f;

        float stopCenterX;
        if (enemyCenterX < playerCenterX) {
            stopCenterX = playerCenterX - playerBodyHalf - enemyBodyHalf - STOP_GAP; // слева от игрока
        } else {
            stopCenterX = playerCenterX + playerBodyHalf + enemyBodyHalf + STOP_GAP; // справа от игрока
        }

        float stopX = stopCenterX - getWidth() / 2f;

        float dx = stopX - position.x;
        float dy = character.getY() - position.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance <= 1f) {
            this.isIdle = true;
            return;
        } else if (distance <= 300f && !hasTarget) {
            hasTarget = true;
        }

        float speedPerFrame = Math.min(speed * delta, distance); 
        float nx = dx / distance;
        float ny = dy / distance;

        faceDirection(playerCenterX - enemyCenterX); // смотрим на игрока
        if (hasTarget) {
            this.isIdle = false;
            setPosition(position.x + nx * speedPerFrame, position.y + ny * speedPerFrame);
        }
    }
}
