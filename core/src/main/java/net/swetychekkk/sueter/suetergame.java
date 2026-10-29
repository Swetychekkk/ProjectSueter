package net.swetychekkk.sueter;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class suetergame extends ApplicationAdapter {
    private SpriteBatch batch;
    public OrthographicCamera camera;
    private Texture image;

    public static final int SCR_WIDTH = 1280;
    public static final int SCR_HEIGHT = 720;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCR_WIDTH, SCR_HEIGHT);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        image = new Texture("libgdx.png");

        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.getData().setScale(2f);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        updateProgress(delta);

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        batch.begin();
        batch.draw(image, 140, 210);
        drawProgressBar();
        batch.end();
    }

    private void updateProgress(float delta) {
        boolean pressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);

        if (pressed) {
            // ВАЖНО: Y мыши в либах идёт сверху вниз, но для расстояния
            // нам достаточно разницы, знак не важен — берём как есть.
            float mx = Gdx.input.getX();
            float my = Gdx.input.getY();

            if (!wasPressed) {
                // только что зажали — фиксируем точку старта, движения пока нет
                lastMouseX = mx;
                lastMouseY = my;
            } else {
                float dx = mx - lastMouseX;
                float dy = my - lastMouseY;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);

                if (distance > MOVE_THRESHOLD) {
                    progress += distance * CHARGE_PER_PIXEL;
                }

                // обновляем прошлую позицию КАЖДЫЙ кадр,
                // иначе накопим скачок при следующем кадре
                lastMouseX = mx;
                lastMouseY = my;
            }
        } else {
            // кнопка не зажата — прогресс падает
            progress -= DECAY_PER_SECOND * delta;
        }

        progress = Math.max(0f, Math.min(1f, progress));
        wasPressed = pressed;

        // сработало — сбрасываем
        if (progress >= 1f) {
            Gdx.app.log("suetergame", "ЗАРЯЖЕНО!");
            progress = 0f;
        }
    }

    private void drawProgressBar() {
        // фон бара
        batch.setColor(0.15f, 0.15f, 0.2f, 1f);
        batch.draw(whitePixel, BAR_X, BAR_Y, BAR_W, BAR_H);

        // заливка
        // цвет плавно от красного к зелёному по мере заряда
        float r = 1f - progress;
        float g = progress;
        batch.setColor(r, g, 0.2f, 1f);
        batch.draw(whitePixel, BAR_X, BAR_Y, BAR_W * progress, BAR_H);

        // рамка (4 полоски)
        batch.setColor(Color.WHITE);
        float t = 3f; // толщина
        batch.draw(whitePixel, BAR_X,             BAR_Y,             BAR_W, t); // низ
        batch.draw(whitePixel, BAR_X,             BAR_Y + BAR_H - t, BAR_W, t); // верх
        batch.draw(whitePixel, BAR_X,             BAR_Y,             t,     BAR_H); // лево
        batch.draw(whitePixel, BAR_X + BAR_W - t, BAR_Y,             t,     BAR_H); // право

        // текст
        font.setColor(Color.WHITE);
        font.draw(batch, "Зажми ЛКМ и подвигай мышью", BAR_X, BAR_Y + BAR_H + 50);
        font.draw(batch, String.format("%d%%", (int)(progress * 100f)), BAR_X, BAR_Y - 20);
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
        whitePixel.dispose();
        font.dispose();
    }
}
