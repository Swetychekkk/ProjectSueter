package net.swetychekkk.sueter;

import com.badlogic.gdx.Gdx;

import net.swetychekkk.sueter.elements.ProgressBar;
import net.swetychekkk.sueter.elements.UiHandler;

public class wiggleTracker {
    /** Сколько ещё держим состояние "заряжается" после последнего движения пальца. */
    private static final float CHARGE_HOLD_TIME = 0.2f;

    private float CHARGE_PER_PIXEL;
    private float DECAY_PER_SECOND;
    private float MOVE_THRESHOLD;
    private float lastMouseX, lastMouseY;
    private boolean pressFlag = false;
    private boolean canPress;
    private float chargeHoldTimer = 0f;
    private int chargePointer = -1; // палец, которым сейчас "накручиваем" заряд (-1 = нет)
    public boolean isCharging;

    public wiggleTracker(float CHARGE_PER_PIXEL, float DECAY_PER_SECOND, float MOVE_THRESHOLD) {
        this.CHARGE_PER_PIXEL = 0.00006f;
        this.DECAY_PER_SECOND = 0.02f;
        this.MOVE_THRESHOLD = 10f;
        this.canPress = true;
    }

    public void updateProgress(float delta, ProgressBar progressBar, UiHandler ui) {
        // если палец, которым заряжали, отпущен - забываем его
        if (chargePointer != -1 && !Gdx.input.isTouched(chargePointer)) {
            releasePointer();
        }

        // ищем палец, который нажат по свободному месту, а не по кнопкам джойстика
        if (chargePointer == -1 && canPress) {
            for (int pointer = 0; pointer < Gdx.input.getMaxPointers(); pointer++) {
                if (!Gdx.input.isTouched(pointer)) continue;
                if (ui.isTouchOnUi(pointer)) continue;

                chargePointer = pointer;
                pressFlag = false;
                break;
            }
        }

        boolean chargingNow = false;

        if (chargePointer != -1 && canPress) {
            float mx = Gdx.input.getX(chargePointer);
            float my = Gdx.input.getY(chargePointer);

            if (pressFlag) {
                float dx = mx - lastMouseX;
                float dy = my - lastMouseY;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);

                if (distance > MOVE_THRESHOLD) {
                    progressBar.progress += distance * CHARGE_PER_PIXEL;
                    chargingNow = true;
                    chargeHoldTimer = CHARGE_HOLD_TIME;
                }
            }
            lastMouseX = mx;
            lastMouseY = my;
            pressFlag = true;
        } else {
            // заряд тратится, когда мы не крутим заряд (в т.ч. когда жмём кнопки джойстика)
            progressBar.progress -= DECAY_PER_SECOND * delta;
        }

        // Держим "заряжается" ещё чуть-чуть после последнего движения.
        // Без этого isCharging мигает каждый кадр (порог MOVE_THRESHOLD),
        // из-за чего анимация зарядки постоянно сбрасывается на первый кадр.
        if (chargingNow) {
            isCharging = true;
        } else if (chargeHoldTimer > 0f) {
            chargeHoldTimer = Math.max(0f, chargeHoldTimer - delta);
            isCharging = true;
        } else {
            isCharging = false;
        }

        if (progressBar.progress < 0.8f) {
            canPress = true;
        }

        progressBar.progress = Math.max(0f, Math.min(1f, progressBar.progress));

        if (progressBar.progress >= 1f) {
            Gdx.app.log("suetergame", "Charged!" + String.valueOf(progressBar.progress));
            canPress = false;
        }
    }

    private void releasePointer() {
        chargePointer = -1;
        pressFlag = false;
        chargeHoldTimer = 0f;
        isCharging = false;
    }
}
