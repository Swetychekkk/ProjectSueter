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
    float FADE_TIMER = 0;
    int TextureID = 0;
    float faderate = 1;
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
        if (FADE_TIMER <= 200) {
            suetergame.batch.draw(backgroundTexture, 0,0, net.swetychekkk.sueter.suetergame.SCR_WIDTH*faderate, net.swetychekkk.sueter.suetergame.SCR_HEIGHT*faderate);
            faderate += 0.01*delta;
            FADE_TIMER += 20*delta;
        } else {
            FADE_TIMER = 0;
            faderate=1;
            switch (TextureID) {
                case 0: {backgroundTexture = new Texture("backgrounds/winter.png"); TextureID=1; break;}
                case 1: {backgroundTexture = new Texture("backgrounds/mainmenu.png"); TextureID = 0; break;}
            }
        }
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
