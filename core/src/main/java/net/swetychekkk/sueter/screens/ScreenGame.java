package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.ScreenUtils;

import net.swetychekkk.sueter.elements.Character;
import net.swetychekkk.sueter.elements.ProgressBar;
import net.swetychekkk.sueter.suetergame;
import net.swetychekkk.sueter.wiggleTracker;

public class ScreenGame implements Screen {
    suetergame suetergame;
    wiggleTracker wiggleTracker;
    ProgressBar progressBar;
    Character character = new Character();

    private float progress = 0f;

    public ScreenGame(suetergame suetergame) {
        this.suetergame = suetergame;
    }

    @Override
    public void show() {
        wiggleTracker = new wiggleTracker(0.00002f, 0.03f, 2f);
        progressBar = new ProgressBar(300f, 500f, 600f, 40f);
    }

    @Override
    public void render(float delta) {

        wiggleTracker.updateProgress(delta, progressBar);

        character.RecalcMoves(net.swetychekkk.sueter.suetergame.SCR_WIDTH, net.swetychekkk.sueter.suetergame.SCR_HEIGHT, delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        suetergame.batch.begin();
        progressBar.Draw(suetergame.batch);
        character.Draw(suetergame.batch);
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
