package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

public class Subtitles {
    private static final float SIDE_MARGIN = 60f;
    private static final float BOTTOM_MARGIN = 128f;
    private static final float BOX_HEIGHT = 210f;
    private static final float PADDING = 26f;
    private static final float BORDER = 3f;
    private static final float HINT_SCALE = 0.55f;
    private static final String SKIP_CAPTION = "пропустить »";

    private final Camera camera;
    private final BitmapFont font;
    private final float boxX;
    private final float boxY;
    private final float boxWidth;
    private final float boxHeight;
    private final float lineWidth;
    private final Texture whitePixel;

    private final Vector3 touchPoint = new Vector3();
    private final GlyphLayout lineLayout = new GlyphLayout();
    private final GlyphLayout skipLayout = new GlyphLayout();
    private final Rectangle skipBounds = new Rectangle();
    private final Array<String> script = new Array<>();

    private int lineIndex;
    private float shownLetters;
    private float holdLeft;
    private boolean onScreen;
    private boolean advanceWasHeld;

    public float typingSpeed = 42f;
    public Color boxColor = new Color(0.05f, 0.05f, 0.09f, 0.82f);
    public Color borderColor = Color.WHITE;
    public Color textColor = Color.WHITE;
    public Color hintColor = new Color(1f, 1f, 1f, 0.55f);

    public Subtitles(int screenWidth, int screenHeight, Camera camera, BitmapFont font) {
        this.camera = camera;
        this.font = font;
        this.boxWidth = screenWidth - SIDE_MARGIN * 2f;
        this.boxHeight = Math.min(BOX_HEIGHT, screenHeight * 0.32f);
        this.boxX = SIDE_MARGIN;
        this.boxY = BOTTOM_MARGIN;
        this.lineWidth = boxWidth - PADDING * 2f;
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE);
        pixel.fill();



        whitePixel = new Texture(pixel);
        pixel.dispose();
    }

    public void say(String text) {
        say(text, text == null ? 0.4f : 1.8f + text.length() * 0.045f);
    }

    public void say(String text, float seconds) {
        if (text == null || text.isEmpty()) {
            hide();
            return;
        }
        script.clear();
        script.add(text);
        lineIndex = 0;
        shownLetters = 0f;
        holdLeft = Math.max(0.4f, seconds);
        onScreen = true;
    }

    public void talk(String... lines) {
        script.clear();
        if (lines != null) {
            for (String line : lines) {
                if (line != null && !line.isEmpty()) script.add(line);
            }
        }
        startScript();
    }

    public void talk(Array<String> lines) {
        script.clear();
        if (lines != null) {
            for (String line : lines) {
                if (line != null && !line.isEmpty()) script.add(line);
            }
        }
        startScript();
    }

    private void startScript() {
        lineIndex = 0;
        shownLetters = 0f;
        holdLeft = -1f;
        onScreen = script.size > 0;
    }

    public boolean update(float delta) {
        if (!onScreen) {
            advanceWasHeld = false;
            return false;
        }

        String line = script.get(lineIndex);
        if (shownLetters < line.length()) {
            shownLetters = typingSpeed > 0f
                ? Math.min(line.length(), shownLetters + typingSpeed * delta)
                : line.length();
        } else if (holdLeft >= 0f) {
            holdLeft -= delta;
            if (holdLeft <= 0f) showNextLine();
        }

        if (!onScreen) return false;

        readAdvance();
        return onScreen;
    }

    private void readAdvance() {
        boolean held = Gdx.input.isKeyPressed(Input.Keys.SPACE)
            || Gdx.input.isKeyPressed(Input.Keys.ENTER);

        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            skip();
            advanceWasHeld = true;
            return;
        }

        for (int pointer = 0; pointer < Gdx.input.getMaxPointers(); pointer++) {
            if (!Gdx.input.isTouched(pointer) || !pointerInBox(pointer)) continue;

            if (script.size > 1 && skipBounds.contains(touchPoint.x, touchPoint.y)) {
                skip();
                advanceWasHeld = true;
                return;
            }
            held = true;
        }

        if (held && !advanceWasHeld) advance();
        advanceWasHeld = held;
    }

    public void advance() {
        if (!onScreen) return;

        String line = script.get(lineIndex);
        if (shownLetters < line.length()) {
            shownLetters = line.length();
            return;
        }
        showNextLine();
    }

    public void skip() {
        if (onScreen) hide();
    }

    public void hide() {
        onScreen = false;
        script.clear();
        lineIndex = 0;
        shownLetters = 0f;
        holdLeft = -1f;
    }

    private void showNextLine() {
        lineIndex++;
        shownLetters = 0f;
        holdLeft = -1f;
        if (lineIndex >= script.size) hide();
    }

    public boolean isTalking() {
        return onScreen;
    }

    private boolean pointerInBox(int pointer) {
        touchPoint.set(Gdx.input.getX(pointer), Gdx.input.getY(pointer), 0f);
        camera.unproject(touchPoint);
        return touchPoint.x >= boxX && touchPoint.x <= boxX + boxWidth
            && touchPoint.y >= boxY && touchPoint.y <= boxY + boxHeight;
    }

    public void draw(Batch batch) {
        if (!onScreen) return;

        String line = script.get(lineIndex);
        int visibleCount = Math.min(line.length(), (int) shownLetters);
        lineLayout.setText(font, line.substring(0, visibleCount), textColor, lineWidth, Align.left, true);

        batch.setColor(boxColor);
        batch.draw(whitePixel, boxX, boxY, boxWidth, boxHeight);

        batch.setColor(borderColor);
        batch.draw(whitePixel, boxX, boxY, boxWidth, BORDER);
        batch.draw(whitePixel, boxX, boxY + boxHeight - BORDER, boxWidth, BORDER);
        batch.draw(whitePixel, boxX, boxY, BORDER, boxHeight);
        batch.draw(whitePixel, boxX + boxWidth - BORDER, boxY, BORDER, boxHeight);

        font.setColor(textColor);
        font.draw(batch, lineLayout, boxX + PADDING, boxY + boxHeight - PADDING);

        drawSkip(batch);
        batch.setColor(Color.WHITE);
    }

    private void drawSkip(Batch batch) {
        if (script.size < 2) {
            skipBounds.set(0f, 0f, 0f, 0f);
            return;
        }

        BitmapFont.BitmapFontData fontData = font.getData();
        float previousScaleX = fontData.scaleX;
        float previousScaleY = fontData.scaleY;
        fontData.setScale(HINT_SCALE);

        font.setColor(hintColor);
        skipLayout.setText(font, SKIP_CAPTION);
        float captionX = boxX + boxWidth - PADDING - skipLayout.width;
        float captionY = boxY + 10f + skipLayout.height;
        font.draw(batch, skipLayout, captionX, captionY);

        fontData.setScale(previousScaleX, previousScaleY);
        skipBounds.set(captionX - 12f, boxY + 4f, skipLayout.width + 24f, skipLayout.height + 12f);
    }

    public void dispose() {
        whitePixel.dispose();
    }
}
