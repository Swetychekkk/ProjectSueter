package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

import net.swetychekkk.sueter.suetergame;

public class ScreenGame implements Screen {
    suetergame suetergame;
    private Texture whitePixel;
    private BitmapFont font;

    private float progress = 0f;
    // сколько заряда даёт 1 пиксель движения мыши
    private static final float CHARGE_PER_PIXEL = 0.00005f;
    private static final float DECAY_PER_SECOND = 0.0125f;
    private static final float MOVE_THRESHOLD = 2f;
    private float lastMouseX, lastMouseY;
    private boolean wasPressed = false;
    private static final float BAR_X = 660f;
    private static final float BAR_Y = 500f;
    private static final float BAR_W = 600f;
    private static final float BAR_H = 40f;

    public ScreenGame(suetergame suetergame) {
        this.suetergame = suetergame;
    }

    @Override
    public void show() {

    }

    @Override
    public void render(float delta) {

    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }
}
