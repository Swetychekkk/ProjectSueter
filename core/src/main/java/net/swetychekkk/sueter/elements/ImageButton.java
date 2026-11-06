package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class ImageButton extends Button {
    private Texture texture;
    public float sizeModifyer = 1;
    public ImageButton(float x, float y, Camera camera, BitmapFont font, Texture texture) {
        super(x, y, camera, font);
        this.texture = texture;
    }
    @Override
    public void Draw(Batch batch) {
        batch.draw(texture, x, y, texture.getWidth()*sizeModifyer, texture.getHeight()*sizeModifyer);
    }
}
