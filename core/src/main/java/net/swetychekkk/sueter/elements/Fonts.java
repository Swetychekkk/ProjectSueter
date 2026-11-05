package net.swetychekkk.sueter.elements;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public final class Fonts {
    public static BitmapFont button;   // крупный — для кнопок
    public static BitmapFont small;    // мелкий — для полосы
    public static BitmapFont title;    // очень крупный — для заголовков

    public static void load() {
        button = generate(45);
        small  = generate(30);
        title  = generate(72);
    }

    private static BitmapFont generate(int size) {
        FreeTypeFontGenerator gen =
            new FreeTypeFontGenerator(Gdx.files.internal("fonts/PixelOperator.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS
            + "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
            + "абвгдеёжзийклмнопрстуфхцчшщъыьэюя";
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    public static void dispose() {
        button.dispose();
        small.dispose();
        title.dispose();
    }
}
