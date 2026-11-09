package net.swetychekkk.sueter.characters.enemies;

import com.badlogic.gdx.graphics.g2d.Animation;

import net.swetychekkk.sueter.assets.Animations;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;

/**
 * Обычный NPC: подходит к игроку и бьёт ногой.
 * Механика боя (замах + кулдаун) живёт здесь, а в Enemy остаются общие шаблоны:
 * снять хп, проиграть анимацию атаки, прервать атаку.
 */
public class Boynextdoor extends Enemy {
    /** Зазор между NPC и игроком, когда NPC уже остановился. */
    private static final float STOP_GAP = 1f;

    // Тайминги удара привязаны к кадрам bnd_kick.png:
    // 8 кадров, удар (нога вперёд) начинается на 5-м кадре (индекс 4).
    private static final float KICK_FRAME_DURATION = 0.12f;
    private static final int KICK_HIT_FRAME = 4;
    private static final float ATTACK_WINDUP = KICK_FRAME_DURATION * KICK_HIT_FRAME; // ~0.48 сек
    private static final float ATTACK_COOLDOWN = 0.6f; // пауза после удара
    /** Пауза после попадания игрока: короткое "отключение" NPC. */
    private static final float HIT_COOLDOWN = 1.67f;

    private boolean hasTarget;
    private float windupTimer = 0f;
    private float cooldownTimer = 0f;

    public Boynextdoor(float x, float y) {
        super(x, y, 400f,
            // анимация-ссылка задаётся здесь, в конструкторе наследника
            Animations.load("boynextdoor_walk.png", 64, 64, 17, 0.15f),
            20f, 0.3f, 60f,
            // анимация удара: 8 кадров 64x64, играет один раз
            Animations.load("bnd_kick.png", 64, 64, 8, KICK_FRAME_DURATION, Animation.PlayMode.NORMAL));

        attackDamage = 25f;
        attackRange = 24f;
    }

    /**
     * Механика боя обычного NPC:
     * дотянулся → замах → удар → ждём, пока доиграет анимация → кулдаун.
     */
    @Override
    public void updateCombat(net.swetychekkk.sueter.characters.Character target, float delta) {
        if (isDead() || target == null || target.isDead()) {
            if (isAttacking()) {
                endAttack();
            }
            return;
        }

        if (cooldownTimer > 0f) {
            cooldownTimer = Math.max(0f, cooldownTimer - delta);
        }

        // замах: удар проходит в конце, поэтому отойти ещё можно
        if (windupTimer > 0f) {
            windupTimer -= delta;
            if (windupTimer <= 0f) {
                windupTimer = 0f;
                if (isInAttackRange(target)) {
                    attack(target);
                }
                cooldownTimer = ATTACK_COOLDOWN;
            }
            return;
        }

        // начатую атаку не перебиваем, пока не доиграет анимация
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

    /** Удар молнией сбивает замах и анимацию. */
    @Override
    protected void onAttackInterrupted() {
        super.onAttackInterrupted();
        windupTimer = 0f;
    }

    /** Попадание по NPC: короткое "отключение" — не атакует HIT_COOLDOWN секунд. */
    @Override
    protected void onHit(float damage) {
        windupTimer = 0f;
        cooldownTimer = Math.max(cooldownTimer, HIT_COOLDOWN);
    }

    @Override
    public void move(Character character, float delta) {
        // на время удара NPC стоит на месте
        if (isAttacking()) {
            isIdle = true;
            return;
        }

        float playerCenterX = character.getX() + character.getWidth() / 2f;
        float enemyCenterX = position.x + getWidth() / 2f;

        // с какой стороны NPC сейчас находится — с той и встаём рядом с игроком
        float playerBodyHalf = character.getBodyWidth() / 2f;
        float enemyBodyHalf = getBodyWidth() / 2f;

        // сначала считаем, где должен оказаться ЦЕНТР кадра NPC
        float stopCenterX;
        if (enemyCenterX < playerCenterX) {
            stopCenterX = playerCenterX - playerBodyHalf - enemyBodyHalf - STOP_GAP; // слева от игрока
        } else {
            stopCenterX = playerCenterX + playerBodyHalf + enemyBodyHalf + STOP_GAP; // справа от игрока
        }

        // переводим центр кадра в левый край (position.x)
        float stopX = stopCenterX - getWidth() / 2f;

        float dx = stopX - position.x;
        float dy = character.getY() - position.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        // уже стоим на месте — не дёргаемся
        if (distance <= 1f) {
            this.isIdle = true;
            return;
        } else if (distance <= 300f && !hasTarget) {
            hasTarget = true;
        }

        float speedPerFrame = Math.min(speed * delta, distance); // не проскакиваем точку остановки
        float nx = dx / distance;
        float ny = dy / distance;

        faceDirection(playerCenterX - enemyCenterX); // смотрим на игрока
        if (hasTarget) {
            this.isIdle = false;
            setPosition(position.x + nx * speedPerFrame, position.y + ny * speedPerFrame);
        }
    }
}
