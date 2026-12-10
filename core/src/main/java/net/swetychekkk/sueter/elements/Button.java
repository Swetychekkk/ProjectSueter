package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector3;

public class Button {
    Pixmap pm;
    private Texture whitePixel;
    private final Camera camera;
    private final Vector3 touchPoint = new Vector3();
    public float x;
    public float y;
    int joystickWIDTH = 165;
    int joystickHEIGHT = 77;
    float strokeThickness = 3f;
    BitmapFont font;
    GlyphLayout layout;
    public Color strokeColor = Color.WHITE;
    public Color infillColor = new Color(0,0,0, 0.35f);
    private boolean visible = true;
    public Button(float x, float y, Camera camera, BitmapFont font) {
        this.x=x;
        this.y=y;
        this.camera = camera;
        this.font = font;          // общий шрифт, приходит извне
        this.layout = new GlyphLayout();


        pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();
    }

    public void setWH(int width, int height) {
        this.joystickWIDTH = width;
        this.joystickHEIGHT = height;
    }

    /**
     * Возвращает true, если конкретный палец (pointer) удерживается внутри кнопки.
     * Координаты экрана переводятся в мировые координаты камеры прямо здесь.
     */
    public boolean isTouchedBy(int pointer) {
        return visible && isPointerInside(pointer);
    }

    public boolean isHeld() {
        for (int pointer = 0; pointer < Gdx.input.getMaxPointers(); pointer++) {
            if (isPointerInside(pointer)) return true;
        }
        return false;
    }

    private boolean isPointerInside(int pointer) {
        if (!Gdx.input.isTouched(pointer)) return false;

        touchPoint.set(Gdx.input.getX(pointer), Gdx.input.getY(pointer), 0f);
        camera.unproject(touchPoint);

        return touchPoint.x >= x && touchPoint.x <= x + joystickWIDTH
            && touchPoint.y >= y && touchPoint.y <= y + joystickHEIGHT;
    }

    /**
     * Возвращает true, если любой палец/ЛКМ удерживается именно внутри кнопки.
     * Перебираем все указатели, иначе на Android мы видим только первый палец.
     */
    public boolean isTouched() {
        for (int pointer = 0; pointer < Gdx.input.getMaxPointers(); pointer++) {
            if (isTouchedBy(pointer)) return true;
        }
        return false;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() {
        return visible;
    }

    public void Draw(Batch batch) {
        if (!visible) return;
        drawButton(batch);
    }

    public void drawText(Batch batch, String text, Color color) {
        font.setColor(color);
        layout.setText(font, text);
        float width = layout.width;
        float height = layout.height;
        font.draw(batch, layout, x+joystickWIDTH/2-width/2, y+joystickHEIGHT/2+height/2);
    }

    private void drawButton(Batch batch) {
        //Infill
        batch.setColor(infillColor);
        batch.draw(whitePixel, x, y, joystickWIDTH, joystickHEIGHT);
        //Stroke
        batch.setColor(strokeColor);
        batch.draw(whitePixel, x, y, joystickWIDTH, strokeThickness); // lower
        batch.draw(whitePixel,x,y + joystickHEIGHT - strokeThickness, joystickWIDTH, strokeThickness); // upper
        batch.draw(whitePixel,x,y, strokeThickness, joystickHEIGHT); // left
        batch.draw(whitePixel,x + joystickWIDTH - strokeThickness, y, strokeThickness, joystickHEIGHT); // right
        batch.setColor(Color.WHITE);
    }
}
