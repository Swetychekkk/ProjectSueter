package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.elements.ProgressBar;
import net.swetychekkk.sueter.suetergame;
import net.swetychekkk.sueter.wiggleTracker;

public class ScreenGame implements Screen {
    suetergame suetergame;
    public wiggleTracker wiggleTracker;
    ProgressBar progressBar;
    Character character = new Character();
    Texture backgroundTexture;
    Texture lightingTexture;
    private float lightningTimer = 0f;
    private static final float LIGHTNING_DURATION = 1.5f;

    private float progress = 0f;

    public ScreenGame(suetergame suetergame) {
        this.suetergame = suetergame;
    }

    @Override
    public void show() {
        wiggleTracker = new wiggleTracker(0.00002f, 0.03f, 2f);
        progressBar = new ProgressBar(10f, 10f, 300f, 35f);
        backgroundTexture = new Texture("background.jpg");
        lightingTexture = new Texture("lighting.png");
    }

    @Override
    public void render(float delta) {

        wiggleTracker.updateProgress(delta, progressBar);

        character.RecalcMoves(net.swetychekkk.sueter.suetergame.SCR_WIDTH, net.swetychekkk.sueter.suetergame.SCR_HEIGHT, delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        suetergame.batch.begin();

        suetergame.batch.draw(backgroundTexture, 0, 0, net.swetychekkk.sueter.suetergame.SCR_WIDTH, net.swetychekkk.sueter.suetergame.SCR_HEIGHT);
        character.canMove = !wiggleTracker.isCharging;

        boolean isLaunching = Gdx.input.isKeyPressed(Input.Keys.E);
        if (isLaunching && progressBar.progress >= 0.5f) {
            progressBar.progress -= 0.5f;
            lightningTimer = LIGHTNING_DURATION; // запускаем таймер
        }

        if (lightningTimer > 0f) {
            suetergame.batch.draw(
                lightingTexture,
                character.getX() + 64*3/3*2.3f,
                character.getY() + 64*3 / 3,
                lightingTexture.getWidth()*3,
                lightingTexture.getHeight()*3
            );
            lightningTimer -= delta;
        }

        progressBar.Draw(suetergame.batch);

        character.Draw(suetergame.batch, delta, this);
        suetergame.batch.end();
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



    private void drawProgressBar() {
        // фон бара

        // заливка
        // цвет плавно от красного к зелёному по мере заряда


        // рамка (4 полоски)
//        suetergame.batch.setColor(Color.WHITE);
//        float t = 3f; // толщина
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y,             BAR_W, t); // низ
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y + BAR_H - t, BAR_W, t); // верх
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y,             t,     BAR_H); // лево
//        suetergame.batch.draw(whitePixel, BAR_X + BAR_W - t, BAR_Y,             t,     BAR_H); // право

        // текст
//        font.setColor(Color.WHITE);
//        font.draw(suetergame.batch, "Зажми ЛКМ и подвигай мышью", BAR_X, BAR_Y + BAR_H + 50);
//        font.draw(suetergame.batch, String.format("%d%%", (int)(progress * 100f)), BAR_X, BAR_Y - 20);
    }
}
