package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;

import net.swetychekkk.sueter.elements.Button;
import net.swetychekkk.sueter.elements.Fonts;
import net.swetychekkk.sueter.suetergame;

public class ScreenMenu implements Screen {
    suetergame suetergame;
    Button playButton;
    Texture backgroundTexture;
    public ScreenMenu(suetergame suetergame) {
        this.suetergame = suetergame;
    }
    @Override
    public void show() {
        playButton = new Button(net.swetychekkk.sueter.suetergame.SCR_WIDTH/2-165,100f, suetergame.camera, Fonts.button);
        playButton.setWH(330, 77);
        backgroundTexture = new Texture("backgrounds/mainmenu.png");
    }

    @Override
    public void render(float delta) {
        suetergame.batch.begin();
        suetergame.batch.draw(backgroundTexture, 0,0, net.swetychekkk.sueter.suetergame.SCR_WIDTH, net.swetychekkk.sueter.suetergame.SCR_HEIGHT);
        playButton.Draw(suetergame.batch);
        playButton.drawText(suetergame.batch, "Start new game", Color.WHITE);

        if (playButton.isTouched()) {
            suetergame.setScreenTo(new ScreenGame(suetergame));
        }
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
}
