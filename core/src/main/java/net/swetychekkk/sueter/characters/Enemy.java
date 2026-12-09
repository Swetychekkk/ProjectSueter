package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Enemy {
    private static final float HIT_FLASH_TIME = 0.12f;

    protected final float maxHealth;
    protected final float healTime;
    protected final float healCoeff;

    protected Vector2 position;
    protected float health;
    protected float speed;

    /** Базовая анимация ходьбы. Приходит из конструктора наследника. */
    protected final Animation<TextureRegion> walkAnimation;
    protected float walkStateTime = 0f;
    /** Куда смотрит NPC: true — влево, false — вправо. */
    public boolean flipX = false;

    /** Во сколько раз растягивается кадр при отрисовке (и, соответственно, хитбокс). */
    protected float drawScale = 3f;

    private final float frameWidth;
    private final float frameHeight;

    private final Rectangle bounds = new Rectangle();
    private final Color tint = new Color(Color.WHITE);

    private float healTimer = 0f;
    private float hitFlashTimer = 0f;
    private boolean dead = false;
    protected boolean isIdle = true;
    protected boolean isDummy = false;

    public void setDummy(boolean dummy) {
        isDummy = dummy;
        if (dummy) {
            isIdle = true;
            if (isAttacking()) {
                onAttackInterrupted();
            }
        }
    }

    public boolean isDummy() {
        return isDummy;
    }

    // --- общие параметры атаки (наследник настраивает под себя) ---
    protected float attackDamage = 25f;
    protected float attackRange = 24f;      // запас дистанции сверх касания телами

    // --- шаблон анимации атаки (необязательный) ---
    /** Анимация удара. Если null — враг бьёт без своей анимации. */
    protected Animation<TextureRegion> attackAnimation;
    protected float attackStateTime = 0f;
    private boolean attacking = false;

    public Enemy(float x, float y, float maxHealth, Animation<TextureRegion> walkAnimation,
                 float healthTime, float healCoeff, float speed) {
        this(x, y, maxHealth, walkAnimation, healthTime, healCoeff, speed, null);
    }

    /**
     * @param attackAnimation анимация удара (PlayMode.NORMAL), может быть null
     */
    public Enemy(float x, float y, float maxHealth, Animation<TextureRegion> walkAnimation,
                 float healthTime, float healCoeff, float speed,
                 Animation<TextureRegion> attackAnimation) {
        this.position = new Vector2(x, y);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.walkAnimation = walkAnimation;
        this.attackAnimation = attackAnimation;
        this.healTime = healthTime;
        this.healCoeff = healCoeff;
        this.speed = speed;

        TextureRegion firstFrame = walkAnimation.getKeyFrame(0f);
        this.frameWidth = firstFrame.getRegionWidth();
        this.frameHeight = firstFrame.getRegionHeight();
    }

    /**
     * Наносит урон. Возвращает фактически нанесённый урон
     * (0, если враг уже мёртв или урон неположительный).
     */
    public float takeDamage(float damage) {
        if (dead || damage <= 0f) return 0f;

        float healthBefore = health;
        health = Math.max(0f, health - damage);
        healTimer = 0f;          // получение урона сбрасывает накопление регенерации
        hitFlashTimer = HIT_FLASH_TIME;

        // получение урона прерывает атаку
        if (attacking) {
            onAttackInterrupted();
        }
        onHit(damage);

        if (health <= 0f) {
            dead = true;
        }

        return healthBefore - health;
    }

    /**
     * Тик врага: двигает кадр анимации и обновляет эффекты.
     * Если переопределяешь в наследнике — вызывай super.update(delta).
     */
    public void update(float delta) {
        walkStateTime += delta;

        if (hitFlashTimer > 0f) {
            hitFlashTimer = Math.max(0f, hitFlashTimer - delta);
        }

        updateAttackAnimation(delta);
    }

    // ==================== шаблоны атак ====================

    /**
     * Начать атаку: включает состояние атаки и запускает её анимацию.
     * Вызывает наследник, когда решит, что пора бить.
     */
    protected void beginAttack() {
        attacking = true;
        attackStateTime = 0f;
    }

    /** Завершить или прервать атаку. */
    protected void endAttack() {
        attacking = false;
        attackStateTime = 0f;
    }

    /** Идёт ли сейчас атака (по ней наследник может запрещать движение). */
    public boolean isAttacking() {
        return attacking;
    }

    /** Тик анимации атаки. Вызывается автоматически из {@link #update(float)}. */
    protected void updateAttackAnimation(float delta) {
        if (!attacking || attackAnimation == null) {
            return;
        }
        attackStateTime += delta;
        if (attackAnimation.isAnimationFinished(attackStateTime)) {
            attackStateTime = attackAnimation.getAnimationDuration(); // держим последний кадр
        }
    }

    /** Доиграла ли анимация атаки (true, если анимации нет). */
    protected boolean isAttackAnimationFinished() {
        return attackAnimation == null || attackAnimation.isAnimationFinished(attackStateTime);
    }

    /** Шаблон «снять хп»: общий для всех типов атак. */
    protected void dealDamage(Character target) {
        if (target != null && !target.isDead()) {
            target.takeDamage(attackDamage);
        }
    }

    /**
     * Базовая атака — снять хп.
     * Наследник переопределяет под свой тип: таран, плевок, рывок и т.д.
     */
    protected void attack(Character target) {
        dealDamage(target);
    }

    /**
     * Хук прерывания атаки уроном.
     * База просто останавливает анимацию; наследник сбрасывает свои таймеры.
     */
    protected void onAttackInterrupted() {
        endAttack();
    }

    /**
     * Хук: по врагу прошёл урон.
     * Наследник может наложить оглушение, отброс, сброс своих атак и т.п.
     * По умолчанию ничего не делает.
     */
    protected void onHit(float damage) {
    }

    /** Повернуться к цели. */
    protected void faceTarget(Character target) {
        if (target != null) {
            faceDirection(target.getCenterX() - getCenterX());
        }
    }

    /** Механика боя — своя у каждого типа врага. */
    public abstract void updateCombat(Character target, float delta);

    /** Дотягивается ли враг до цели (по центрам тел, без прозрачных полей). */
    protected boolean isInAttackRange(Character target) {
        float dx = target.getCenterX() - getCenterX();
        float dy = target.getCenterY() - getCenterY();
        float reach = getBodyWidth() / 2f + target.getBodyWidth() / 2f + attackRange;
        return dx * dx + dy * dy <= reach * reach;
    }

    public boolean isDead() {
        return dead;
    }

    public boolean isAlive() {
        return !dead;
    }

    public float getHealth() {
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    /** 0..1 — удобно для полоски здоровья над врагом. */
    public float getHealthPercent() {
        return maxHealth <= 0f ? 0f : health / maxHealth;
    }

    /**
     * Цвет отрисовки. При получении урона на пару кадров становится красноватым.
     * В конце draw() не забудь вернуть {@code batch.setColor(Color.WHITE)}.
     */
    public Color getTint() {
        return hitFlashTimer > 0f ? tint.set(1f, 0.35f, 0.35f, 1f) : tint.set(Color.WHITE);
    }

    /**
     * Рисует текущий кадр базовой анимации.
     * Направление влево/вправо задаётся через {@link #flipX} или {@link #faceDirection(float)}.
     */
    public void draw(Batch batch) {
        TextureRegion frame;
        if (attacking && attackAnimation != null) {
            frame = attackAnimation.getKeyFrame(attackStateTime);
        } else if (isIdle) {
            frame = walkAnimation.getKeyFrame(0, false);
        } else {
            frame = walkAnimation.getKeyFrame(walkStateTime, true);
        }

        float width = getWidth();
        float height = getHeight();

        batch.setColor(getTint());
        batch.draw(frame.getTexture(),
            position.x, position.y, width, height,
            frame.getRegionX(), frame.getRegionY(), frame.getRegionWidth(), frame.getRegionHeight(),
            flipX, false);
        batch.setColor(Color.WHITE);
    }

    /** Разворачивает NPC в сторону направления движения по X. */
    protected void faceDirection(float dx) {
        if (dx > 0f) {
            flipX = false;
        } else if (dx < 0f) {
            flipX = true;
        }
    }

    public boolean isFlipX() {
        return flipX;
    }

    public void setFlipX(boolean flipX) {
        this.flipX = flipX;
    }

    /** Хитбокс врага в мировых координатах. Возвращается общий объект — не сохранять ссылку. */
    public Rectangle getBounds() {
        return bounds.set(position.x, position.y, getWidth(), getHeight());
    }

    public float getWidth() {
        return frameWidth * drawScale;
    }

    public float getHeight() {
        return frameHeight * drawScale;
    }

    /**
     * Доля ширины кадра, которую занимает видимое тело (без прозрачных полей).
     * У спрайтов часто куча пустого места по краям — если NPC останавливается
     * по полной ширине кадра, он стоит слишком далеко от игрока.
     */
    protected float bodyWidthFactor = 0.45f;

    /** Ширина видимой части спрайта — по ней NPC держит дистанцию. */
    public float getBodyWidth() {
        return getWidth() * bodyWidthFactor;
    }

    public float getX() {
        return position.x;
    }

    public float getY() {
        return position.y;
    }

    public float getCenterX() {
        return position.x + getWidth() / 2f;
    }

    public float getCenterY() {
        return position.y + getHeight() / 2f;
    }

    protected void setPosition(float x, float y) {
        this.position.x = x;
        this.position.y = y;
    }

    public void heal(float delta) {

        if (dead) {
            return;
        }

        if (health >= maxHealth) {
            return;
        }

        healTimer += delta;

        if (healTimer >= healTime) {

            health += maxHealth * healCoeff;

            if (health > maxHealth) {
                health = maxHealth;
            }

            healTimer -= healTime;
        }
    }

    /**
     * Текстуры анимаций общие и живут в {@link net.swetychekkk.sueter.assets.Animations},
     * поэтому здесь освобождать нечего. Метод оставлен для будущих ресурсов наследников.
     */
    public void dispose() {
    }

    /** Логика перемещения — своя у каждого наследника. */
    public abstract void move(Character character, float delta);
}
