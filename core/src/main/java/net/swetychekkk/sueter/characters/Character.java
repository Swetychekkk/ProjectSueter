package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import net.swetychekkk.sueter.screens.ScreenGame;

public class Character {
    Texture standingTexture;
    Texture walkSheet;
    Animation<TextureRegion> walkAnimation;
    Texture chargingSheet;
    Animation<TextureRegion> chargingAnimation;
    Texture lightningSheet;
    Animation<TextureRegion> lightningAnimation;
    float walkStateTime = 0f;    // таймер ходьбы
    float chargeStateTime = 0f;  // таймер зарядки, отдельный чтобы анимации не сбивали друг друга
    float lightningStateTime = 0f; // таймер анимации молнии
    boolean isLightning = false;   // играет ли сейчас анимация запуска молнии

    protected float maxHealth = 300f;
    protected float health;
    public float speed = 200f;

    private enum AnimState { IDLE, WALK, CHARGE }
    private AnimState animState = AnimState.IDLE; // какая анимация играет сейчас
    int sizeModify = 3;
    float x = 0;
    float y = 140;
    boolean flipX = false;
    private boolean isMoving;
    public boolean canMove = true;

    public Character() {
        standingTexture = new Texture("charright.png");
        walkSheet = new Texture("walking_spritesheet.png");
        TextureRegion[][] tmp = TextureRegion.split(walkSheet, 64, 64); // спрайтшит 256x128 -> кадры 64x64 (4 столбца x 2 ряда)
        TextureRegion[] frames = new TextureRegion[8]; // 8 кадров
        int index = 0;
        for (int i = 0; i < 2; i++) {      // 2 ряда
            for (int j = 0; j < 4; j++) {  // 4 столбца
                frames[index++] = tmp[i][j];
            }
        }

        health = maxHealth;

        walkAnimation = new Animation<>(0.15f, frames);

        // зарядка: 17 кадров, лист 256x320 -> кадры 64x64, сетка 4 столбца x 5 рядов
        chargingSheet = new Texture("charging_spritesheet.png");
        TextureRegion[][] chargingTmp = TextureRegion.split(chargingSheet, 64, 64);
        TextureRegion[] chargingFrames = new TextureRegion[17]; // 17 кадров
        int chargingIndex = 0;
        for (int i = 0; i < chargingTmp.length && chargingIndex < 17; i++) {      // ряды
            for (int j = 0; j < chargingTmp[i].length && chargingIndex < 17; j++) { // столбцы
                chargingFrames[chargingIndex++] = chargingTmp[i][j];
            }
        }

        chargingAnimation = new Animation<>(0.15f, chargingFrames);

        // запуск молнии: 17 кадров, лист 256x320 -> кадры 64x64, сетка 4 столбца x 5 рядов
        lightningSheet = new Texture("lighting-sprite.png");
        TextureRegion[][] lightningTmp = TextureRegion.split(lightningSheet, 64, 64);
        TextureRegion[] lightningFrames = new TextureRegion[17]; // 17 кадров
        int lightningIndex = 0;
        for (int i = 0; i < lightningTmp.length && lightningIndex < 17; i++) {      // ряды
            for (int j = 0; j < lightningTmp[i].length && lightningIndex < 17; j++) { // столбцы
                lightningFrames[lightningIndex++] = lightningTmp[i][j];
            }
        }

        // проигрываем один раз, без зацикливания
        lightningAnimation = new Animation<>(0.07f, lightningFrames);
        lightningAnimation.setPlayMode(Animation.PlayMode.NORMAL);
    }

    public float getMaxHealth() {
        return maxHealth;
    }
    public float getHealth() {
        return health;
    }

    /** Запускает анимацию молнии с первого кадра. */
    public void startLightning() {
        isLightning = true;
        lightningStateTime = 0f;
    }

    public boolean isLightningPlaying() {
        return isLightning;
    }
    public void Draw(Batch batch, float delta, ScreenGame screenGame) {
        // 0. пока играет запуск молнии - показываем только эту анимацию
        if (isLightning) {
            LightningAnimation(batch);
            return;
        }

        // 1. решаем, какая анимация должна играть сейчас
        AnimState newState;
        if (isMoving) {
            newState = AnimState.WALK;
        } else if (screenGame.wiggleTracker.isCharging) {
            newState = AnimState.CHARGE;
        } else {
            newState = AnimState.IDLE;
        }

        // 2. состояние сменилось (анимацию прервали) -> начинаем её с нуля
        if (newState != animState) {
            animState = newState;
            walkStateTime = 0f;
            chargeStateTime = 0f;
        }

        if (isMoving) {
            walkStateTime += Gdx.graphics.getDeltaTime();
            TextureRegion currentFrame = walkAnimation.getKeyFrame(walkStateTime, true);

            TextureRegion frameToDraw = new TextureRegion(currentFrame);
            frameToDraw.flip(flipX, false);

            batch.draw(frameToDraw, x, y,
                frameToDraw.getRegionWidth()  * sizeModify,
                frameToDraw.getRegionHeight() * sizeModify);
        } else if (screenGame.wiggleTracker.isCharging) {
            ChargeAnimation(batch);
        } else {
            TextureRegion idle = walkAnimation.getKeyFrame(0f);
            TextureRegion toDraw = new TextureRegion(idle);
            toDraw.flip(flipX, false);
            batch.draw(toDraw, x, y,
                toDraw.getRegionWidth()  * sizeModify,
                toDraw.getRegionHeight() * sizeModify);
//            batch.draw(
//                standingTexture,
//                x, y,
//                standingTexture.getWidth() * sizeModify,
//                standingTexture.getHeight() * sizeModify,
//                0, 0,
//                standingTexture.getWidth(),
//                standingTexture.getHeight(),
//                flipX, false
//            );
        }
    }

    public void ChargeAnimation(Batch batch) {
        chargeStateTime += Gdx.graphics.getDeltaTime();
        TextureRegion currentFrame = chargingAnimation.getKeyFrame(chargeStateTime, true);

        TextureRegion frameToDraw = new TextureRegion(currentFrame);
        frameToDraw.flip(flipX, false);

        batch.draw(frameToDraw, x, y,
            frameToDraw.getRegionWidth()  * sizeModify,
            frameToDraw.getRegionHeight() * sizeModify);
    }

    public void LightningAnimation(Batch batch) {
        lightningStateTime += Gdx.graphics.getDeltaTime();
        TextureRegion currentFrame = lightningAnimation.getKeyFrame(lightningStateTime, false);

        TextureRegion frameToDraw = new TextureRegion(currentFrame);
        frameToDraw.flip(flipX, false);

        batch.draw(frameToDraw, x, y,
            frameToDraw.getRegionWidth()  * sizeModify,
            frameToDraw.getRegionHeight() * sizeModify);

        // анимация проиграна до конца -> возвращаемся к обычному состоянию
        if (lightningAnimation.isAnimationFinished(lightningStateTime)) {
            isLightning = false;
            lightningStateTime = 0f;
        }
    }

    public void RecalcMoves(int SCREEN_WIDTH, int SCREEN_HEIGHT, float delta, boolean direction, boolean moving) {
        // во время запуска молнии персонаж стоит на месте
        if (isLightning) {
            isMoving = false;
            return;
        }

        isMoving = false;
        if (canMove && moving) {
            if (direction && x + 64 * 2 < SCREEN_WIDTH) {
                moveForward(delta);
            } else if (!direction && x + 42 > 0) {
                moveBackward(delta);
            }
        }
    }

    public void moveForward(float delta) {
        if (canMove) {
            isMoving = true;
            x += speed * delta;
            flipX = false;
        }
    }
    public void moveBackward(float delta) {
        if (canMove) {
            isMoving = true;
            x -= speed * delta;
            flipX = true;
        }
    }

    public float getX() {return x;}

    public float getY() {return y;}

    /** Ширина персонажа в мировых координатах — нужна NPC, чтобы держать дистанцию. */
    public float getWidth() {
        return walkAnimation.getKeyFrame(0f).getRegionWidth() * sizeModify;
    }

    public float getHeight() {
        return walkAnimation.getKeyFrame(0f).getRegionHeight() * sizeModify;
    }

    /**
     * Доля ширины кадра, которую занимает видимое тело (без прозрачных полей).
     * Нужна NPC, чтобы держать дистанцию по видимым краям, а не по пустым полям спрайта.
     */
    private static final float BODY_WIDTH_FACTOR = 0.45f;

    public float getBodyWidth() {
        return getWidth() * BODY_WIDTH_FACTOR;
    }

    public boolean isFlipX() {return flipX;}

    public void dispose() {
        standingTexture.dispose();
        walkSheet.dispose();
        chargingSheet.dispose();
        lightningSheet.dispose();
    }
}
