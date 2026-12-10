package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;

import net.swetychekkk.sueter.characters.Character;

public class InteractionZone {
    private final Rectangle zoneBounds = new Rectangle();
    private final Rectangle playerBounds = new Rectangle();
    private final GlyphLayout promptLayout = new GlyphLayout();
    private final BitmapFont promptFont = Fonts.small;

    private String promptText;
    private Runnable onInteract;
    private float promptOffset = 14f;

    private boolean playerInside;
    private boolean interactWasHeld;

    public InteractionZone(float x, float y, float width, float height, String promptText, Runnable onInteract) {
        this.zoneBounds.set(x, y, width, height);
        this.promptText = promptText;
        this.onInteract = onInteract;
        this.interactWasHeld = true;
    }

    public boolean update(Character player, UiHandler uiHandler) {
        playerBounds.set(player.getX(), player.getY(), player.getWidth(), player.getHeight());
        boolean insideNow = playerBounds.overlaps(zoneBounds);

        if (!insideNow) {
            playerInside = false;
            interactWasHeld = false;
            return false;
        }

        playerInside = true;
        uiHandler.interactButton.setVisible(true);

        boolean interactHeld = uiHandler.interactButton.isTouched()
            || Gdx.input.isKeyPressed(Input.Keys.F);
        boolean interactPressed = interactHeld && !interactWasHeld;
        interactWasHeld = interactHeld;

        if (interactPressed) {
            if (onInteract != null) onInteract.run();
            return true;
        }
        return false;
    }

    public void drawPrompt(Batch batch) {
        if (!playerInside || promptText == null || promptText.isEmpty()) return;

        promptFont.setColor(Color.WHITE);
        promptLayout.setText(promptFont, promptText);
        float textX = zoneBounds.x + zoneBounds.width / 2f - promptLayout.width / 2f;
        float textY = zoneBounds.y + zoneBounds.height + promptLayout.height + promptOffset;
        promptFont.draw(batch, promptLayout, textX, textY);
    }

    public boolean isPlayerInside() {
        return playerInside;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public void setOnInteract(Runnable onInteract) {
        this.onInteract = onInteract;
    }

    public void setPromptOffset(float promptOffset) {
        this.promptOffset = promptOffset;
    }

    public void setPosition(float x, float y) {
        zoneBounds.setPosition(x, y);
    }

    public void setSize(float width, float height) {
        zoneBounds.setSize(width, height);
    }
}
