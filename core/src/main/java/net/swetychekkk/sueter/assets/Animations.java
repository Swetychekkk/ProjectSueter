package net.swetychekkk.sueter.assets;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;

//ТЕХНИЧЕСКИЙ/ревью
public final class Animations {
    private static final ObjectMap<String, Animation<TextureRegion>> cache = new ObjectMap<>();
    private static final Array<Texture> textures = new Array<>();

    private Animations() {
    }
    public static Animation<TextureRegion> load(String path, int frameWidth, int frameHeight, float frameDuration) {
        return load(path, frameWidth, frameHeight, -1, frameDuration, Animation.PlayMode.LOOP);
    }
    public static Animation<TextureRegion> load(String path, int frameWidth, int frameHeight,
                                                int frameCount, float frameDuration) {
        return load(path, frameWidth, frameHeight, frameCount, frameDuration, Animation.PlayMode.LOOP);
    }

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
    public static void disposeAll() {
        for (int i = 0; i < textures.size; i++) {
            textures.get(i).dispose();
        }
        textures.clear();
        cache.clear();
    }
}
