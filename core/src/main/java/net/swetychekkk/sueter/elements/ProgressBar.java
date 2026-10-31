package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class ProgressBar {

    //Technical
    Pixmap pm;
    private Texture whitePixel;
    private BitmapFont font;
    //Vars
    private static float BAR_X;
    private static float BAR_Y;
    private static float BAR_W;
    private static float BAR_H;
    public float progress;
    public ProgressBar(float x, float y, float w, float h) {
        //Variable
        this.BAR_X = x;
        this.BAR_Y = y;
        this.BAR_W = w;
        this.BAR_H = h;
        //Const
        pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.getData().setScale(1.3f);
    }

    public void Draw(Batch batch) {
        // Background
        batch.setColor(0.15f, 0.15f, 0.2f, 1f);
        batch.draw(whitePixel, BAR_X, BAR_Y, BAR_W, BAR_H);
        //Infill
        batch.setColor(1f-progress, 0.5f*progress, progress, 1f);
        batch.draw(whitePixel, BAR_X, BAR_Y, BAR_W * progress, BAR_H);
        //Stroke
        batch.setColor(Color.WHITE);
        float thickness = 3f;
        batch.draw(whitePixel, BAR_X, BAR_Y, BAR_W, thickness); // lower
        batch.draw(whitePixel,BAR_X,BAR_Y + BAR_H - thickness, BAR_W, thickness); // upper
        batch.draw(whitePixel,BAR_X,BAR_Y, thickness, BAR_H); // left
        batch.draw(whitePixel,BAR_X + BAR_W - thickness, BAR_Y, thickness, BAR_H); // right

        font.setColor(Color.WHITE);
        font.draw(batch, "Staticheski zaryad:", BAR_X, BAR_Y + BAR_H + 20);
        font.draw(batch, String.format("%d%%", (int)(progress * 100f)), BAR_X+BAR_W+10, BAR_Y + BAR_H-5);
    }
    void dispose() {
        whitePixel.dispose();
        font.dispose();
    }
}
