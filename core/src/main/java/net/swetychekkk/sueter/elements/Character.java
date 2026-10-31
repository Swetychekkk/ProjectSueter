package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;

public class Character {
    Texture standingTexture = new Texture("charright.png");
    int sizeModify = 3;
    float x = 0;
    float y = 20;
    boolean flipX = false;
    public void Draw(Batch batch) {
        batch.draw(
            standingTexture,
            x, y,
            standingTexture.getWidth() * sizeModify,
            standingTexture.getHeight() * sizeModify,
            0, 0,
            standingTexture.getWidth(),
            standingTexture.getHeight(),
            flipX, false
        );
    }

    public void RecalcMoves(int SCREEN_WIDTH, int SCREEN_HEIGHT, float delta) {
        boolean isMovingForward = Gdx.input.isKeyPressed(Input.Keys.D);
        boolean isMovingBackward = Gdx.input.isKeyPressed(Input.Keys.A);

        if (isMovingForward && x < SCREEN_WIDTH) {
            x+=200f*delta;
            flipX = false;
        } else if (isMovingBackward && x > 0) {
            x-=200f*delta;
            flipX = true;
        }
    }

    public void dispose() {
        standingTexture.dispose();
    }
}
