package net.swetychekkk.sueter.characters;

import net.swetychekkk.sueter.assets.Animations;

/**
 * Тестовый NPC. Пока использует спрайт-лист игрока (walking_spritesheet.png, 64x64),
 * позже достаточно заменить путь/кадры в super(...) на свои.
 */
public class Boynextdoor extends Enemy {
    /** Зазор между NPC и игроком, когда NPC уже остановился. */
    private static final float STOP_GAP = 1f;
    private boolean hasTarget;

    public Boynextdoor(float x, float y) {
        super(x, y, 400f,
            // анимация-ссылка задаётся здесь, в конструкторе наследника
            Animations.load("boynextdoor_walk.png", 64, 64, 17, 0.15f),
            20f, 0.3f, 60f);
    }

    @Override
    public void move(Character character, float delta) {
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
            hasTarget=true;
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
