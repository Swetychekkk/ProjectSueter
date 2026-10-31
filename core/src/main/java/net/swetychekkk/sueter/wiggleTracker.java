package net.swetychekkk.sueter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import net.swetychekkk.sueter.elements.ProgressBar;

public class wiggleTracker {
    private float CHARGE_PER_PIXEL;
    private float DECAY_PER_SECOND;
    private float MOVE_THRESHOLD;
    private float lastMouseX, lastMouseY;
    private boolean pressFlag = false;
    private boolean canPress;
    public boolean isCharging;

    public wiggleTracker(float CHARGE_PER_PIXEL, float DECAY_PER_SECOND, float MOVE_THRESHOLD) {
        this.CHARGE_PER_PIXEL = 0.00002f;
        this.DECAY_PER_SECOND = 0.03f;
        this.MOVE_THRESHOLD = 2f;
        this.canPress = true;
    }

    public void updateProgress(float delta, ProgressBar progressBar) {
        boolean pressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);

        if (pressed && canPress) {
            float mx = Gdx.input.getX();
            float my = Gdx.input.getY();

            if (pressFlag) {
                float dx = mx - lastMouseX;
                float dy = my - lastMouseY;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);

                if (distance > MOVE_THRESHOLD) {
                    progressBar.progress += distance * CHARGE_PER_PIXEL;
                    isCharging = true;
                }
            }
            lastMouseX = mx;
            lastMouseY = my;
        } else {
            progressBar.progress -= DECAY_PER_SECOND * delta;
            isCharging = false;
        }
        if (progressBar.progress < 0.8f) {
            canPress=true;
        }

        progressBar.progress = Math.max(0f, Math.min(1f, progressBar.progress));
        pressFlag = pressed;

        if (progressBar.progress >= 1f) {
            Gdx.app.log("suetergame", "Charged!" + String.valueOf(progressBar.progress));
            canPress = false;
        }
    }
}
