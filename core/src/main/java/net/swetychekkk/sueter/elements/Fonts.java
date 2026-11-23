package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public final class Fonts {
    public static BitmapFont button;   // крупный — для кнопок
    public static BitmapFont small;    // мелкий — для полосы
    public static BitmapFont title;    // очень крупный — для заголовков
    public static BitmapFont enemyHp;  // мелкий, но с чёрной обводкой — для жизней NPC

    /** Загружает шрифты один раз (повторный вызов ничего не делает). */
    public static void load() {
        if (button != null) return;
        button  = generate(45, 0f);
        small   = generate(30, 0f);
        title   = generate(72, 0f);
        enemyHp = generate(30, 2f);
    }

    private static BitmapFont generate(int size, float borderWidth) {
        FreeTypeFontGenerator gen =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/PixelOperator.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS
            + "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
            + "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        if (borderWidth > 0f) {
            p.borderWidth = borderWidth;
            p.borderColor = com.badlogic.gdx.graphics.Color.BLACK;
        }
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    public static void dispose() {
        if (button  != null) button.dispose();
        if (small   != null) small.dispose();
        if (title   != null) title.dispose();
        if (enemyHp != null) enemyHp.dispose();
        button = small = title = enemyHp = null;
    }
}
