package net.swetychekkk.sueter.assets;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;

/**
 * Загрузка и кэширование анимаций из спрайт-листов.
 *
 * Один и тот же лист загружается в память только один раз, поэтому
 * можно спокойно создавать десятки врагов — текстура у них будет общая.
 * Освобождать текстуры вручную из Enemy не нужно, для этого есть {@link #disposeAll()}.
 */
public final class Animations {
    private static final ObjectMap<String, Animation<TextureRegion>> cache = new ObjectMap<>();
    private static final Array<Texture> textures = new Array<>();

    private Animations() {
    }

    /** Загружает все кадры листа (кадры идут слева-направо, сверху-вниз). */
    public static Animation<TextureRegion> load(String path, int frameWidth, int frameHeight, float frameDuration) {
        return load(path, frameWidth, frameHeight, -1, frameDuration, Animation.PlayMode.LOOP);
    }

    /** Загружает первые {@code frameCount} кадров листа. */
    public static Animation<TextureRegion> load(String path, int frameWidth, int frameHeight,
                                                int frameCount, float frameDuration) {
        return load(path, frameWidth, frameHeight, frameCount, frameDuration, Animation.PlayMode.LOOP);
    }

    /**
     * @param frameCount количество кадров; -1 — взять все, что помещаются в лист
     * @param playMode   LOOP для ходьбы, NORMAL для одноразовых эффектов
     */
    public static Animation<TextureRegion> load(String path, int frameWidth, int frameHeight,
                                                int frameCount, float frameDuration,
                                                Animation.PlayMode playMode) {
        String key = path + "|" + frameWidth + "|" + frameHeight + "|"
            + frameCount + "|" + frameDuration + "|" + playMode;

        Animation<TextureRegion> cached = cache.get(key);
        if (cached != null) {
            return cached;
        }

        Texture sheet = new Texture(path);
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        textures.add(sheet);

        TextureRegion[][] grid = TextureRegion.split(sheet, frameWidth, frameHeight);

        int available = 0;
        for (TextureRegion[] row : grid) {
            available += row.length;
        }

        int count = frameCount <= 0 ? available : Math.min(frameCount, available);
        if (count <= 0) {
            throw new IllegalArgumentException("В листе " + path + " нет кадров " + frameWidth + "x" + frameHeight);
        }

        TextureRegion[] frames = new TextureRegion[count];
        int index = 0;
        for (int row = 0; row < grid.length && index < count; row++) {
            for (int column = 0; column < grid[row].length && index < count; column++) {
                frames[index++] = grid[row][column];
            }
        }

        Animation<TextureRegion> animation = new Animation<>(frameDuration, frames);
        animation.setPlayMode(playMode);
        cache.put(key, animation);
        return animation;
    }

    /** Освобождает все загруженные спрайт-листы. Вызывать при выходе из игры. */
    public static void disposeAll() {
        for (int i = 0; i < textures.size; i++) {
            textures.get(i).dispose();
        }
        textures.clear();
        cache.clear();
    }
}
