package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import net.swetychekkk.sueter.suetergame;

public class UiHandler {
    protected suetergame suetergame;
    public Button leftButton;
    public Button rightButton;
    public Button lightButton;
    public Button interactButton;
    public ProgressBar progressBar;
    public ProgressBar healthBar;
    public ImageButton bootsAbility;
    public float progress;

    Pixmap pm;
    private Texture whitePixel;
    protected int SCR_WIDTH;
    protected int SCR_HEIGHT;

    public UiHandler(int SCR_WIDTH, int SCR_HEIGHT, suetergame suetergame) {
        this.suetergame = suetergame;
        this.SCR_WIDTH = SCR_WIDTH;
        this.SCR_HEIGHT = SCR_HEIGHT;

        progressBar = new ProgressBar(20f, SCR_HEIGHT-65f, 300f, 35f, Fonts.small, "Staticheski zaryad:");
        healthBar = new ProgressBar(380, SCR_HEIGHT-65f, 300f, 35f, Fonts.small, "Zhizn:");

        leftButton = new Button(20f, 30f, suetergame.camera, Fonts.button);
        rightButton = new Button(205f, 30f, suetergame.camera, Fonts.button);
        lightButton = new Button(SCR_WIDTH-185f, 30f, suetergame.camera, Fonts.button);
        interactButton = new Button(SCR_WIDTH-185f, 122, suetergame.camera, Fonts.button);
        interactButton.setVisible(false);

        bootsAbility = new ImageButton(SCR_WIDTH-74, SCR_HEIGHT-74, suetergame.camera, Fonts.button, new Texture("ability/boots.png"));
        bootsAbility.sizeModifyer = 2;

        pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();
    }

    /** Лежит ли конкретный палец на каком-нибудь элементе управления. */
    public boolean isTouchOnUi(int pointer) {
        return leftButton.isTouchedBy(pointer)
            || rightButton.isTouchedBy(pointer)
            || lightButton.isTouchedBy(pointer)
            || interactButton.isTouchedBy(pointer)
            || bootsAbility.isTouchedBy(pointer);
    }

    public void Draw() {
        if (progressBar.progress >= 0.3f) {
            lightButton.strokeColor = Color.CYAN;
        } else {
            lightButton.strokeColor = Color.RED;
        }
        suetergame.batch.setColor(0.15f, 0.15f, 0.2f, 0.35f);
        suetergame.batch.draw(whitePixel, 0, SCR_HEIGHT-80f, SCR_WIDTH, 80f);
        progressBar.Draw(suetergame.batch);
        healthBar.Draw(suetergame.batch);
        leftButton.Draw(suetergame.batch);
        leftButton.drawText(suetergame.batch, "<", Color.WHITE);
        rightButton.Draw(suetergame.batch);
        rightButton.drawText(suetergame.batch, ">", Color.WHITE);
        lightButton.Draw(suetergame.batch);
        lightButton.drawText(suetergame.batch, "<E>", Color.WHITE);
        if (interactButton.isVisible()) {
            interactButton.Draw(suetergame.batch);
            interactButton.drawText(suetergame.batch, "Interact", Color.WHITE);
        }
        bootsAbility.Draw(suetergame.batch);

    }
}
