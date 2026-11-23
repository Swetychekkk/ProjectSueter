package net.swetychekkk.sueter;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

import net.swetychekkk.sueter.elements.Fonts;
import net.swetychekkk.sueter.screens.ScreenGame;
import net.swetychekkk.sueter.screens.ScreenMenu;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class suetergame extends Game {
    public SpriteBatch batch;
    public OrthographicCamera camera;
    private Texture image;
    public ScreenGame screenGame;
    public ScreenMenu screenMenu;

    public static final int SCR_WIDTH = 1280;
    public static final int SCR_HEIGHT = 720;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCR_WIDTH, SCR_HEIGHT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        Fonts.load();
        screenGame = new ScreenGame(this);
        screenMenu = new ScreenMenu(this);
        setScreen(screenMenu);
    }

    @Override
    public void render() {
        super.render();
    }
    public void setScreenTo(Screen screen) {
        setScreen(screen);
    }

    @Override
    public void dispose() {
        if (screen != null) {
            screen.dispose();
        }
        super.dispose();
        batch.dispose();
        Fonts.dispose();
        net.swetychekkk.sueter.assets.Animations.disposeAll();
    }
}
