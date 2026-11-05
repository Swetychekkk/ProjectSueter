package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

import net.swetychekkk.sueter.characters.Boynextdoor;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;
import net.swetychekkk.sueter.characters.Projectile;
import net.swetychekkk.sueter.elements.Button;
import net.swetychekkk.sueter.elements.Fonts;
import net.swetychekkk.sueter.elements.ProgressBar;
import net.swetychekkk.sueter.elements.UiHandler;
import net.swetychekkk.sueter.suetergame;
import net.swetychekkk.sueter.wiggleTracker;

public class ScreenGame implements Screen {
    suetergame suetergame;
    public wiggleTracker wiggleTracker;
    UiHandler uiHandler;
    Character character = new Character();
    Texture backgroundTexture;
    Enemy boynextdoor;
    Projectile lightningBolt;
    int SCR_HEIGHT = net.swetychekkk.sueter.suetergame.SCR_HEIGHT;
    int SCR_WIDTH = net.swetychekkk.sueter.suetergame.SCR_WIDTH;
    private boolean lightningKeyWasDown = false;

    private float progress = 0f;

    public ScreenGame(suetergame suetergame) {
        this.suetergame = suetergame;
    }

    @Override
    public void show() {
        Fonts.load();
        wiggleTracker = new wiggleTracker(0.00002f, 0.03f, 2f);
        uiHandler = new UiHandler(SCR_WIDTH, SCR_HEIGHT, suetergame);
        backgroundTexture = new Texture("background.jpg");
        lightningBolt = new Projectile("lighting.png", 3f, 64 * 3 / 3 * 2.3f, 64 * 3 / 3);

        boynextdoor = new Boynextdoor(0,140);
    }

    @Override
    public void render(float delta) {

        wiggleTracker.updateProgress(delta, uiHandler.progressBar);


        lightningBolt.update(delta);
        uiHandler.healthBar.progress = 1f/character.getMaxHealth()* character.getHealth();

        character.canMove = !wiggleTracker.isCharging;

        boolean moveLeftPressed = uiHandler.leftButton.isTouched() || Gdx.input.isKeyPressed(Input.Keys.A);
        boolean moveRightPressed = uiHandler.rightButton.isTouched() || Gdx.input.isKeyPressed(Input.Keys.D);;

        character.RecalcMoves(SCR_WIDTH, SCR_HEIGHT, delta, moveRightPressed, (moveLeftPressed||moveRightPressed));

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        suetergame.batch.begin();
        suetergame.batch.draw(backgroundTexture, 0, 0, net.swetychekkk.sueter.suetergame.SCR_WIDTH, net.swetychekkk.sueter.suetergame.SCR_HEIGHT);
        uiHandler.Draw();
        boynextdoor.move(character, delta);
        boynextdoor.draw(suetergame.batch);

        boolean isLaunching = Gdx.input.isKeyPressed(Input.Keys.E) || uiHandler.lightButton.isTouched();
        if (isLaunching && !lightningKeyWasDown && !lightningBolt.isActive() && uiHandler.progressBar.progress >= 0.3f) {
            uiHandler.progressBar.progress -= 0.3f;
            character.startLightning(); // запускаем анимацию каста
            lightningBolt.spawn(character.getX(), character.getY(), character.isFlipX()); // и выпускаем молнию
        }
        lightningKeyWasDown = isLaunching;


        character.Draw(suetergame.batch, delta, this);
        lightningBolt.draw(suetergame.batch); // молния поверх персонажа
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
        lightningBolt.dispose();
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
