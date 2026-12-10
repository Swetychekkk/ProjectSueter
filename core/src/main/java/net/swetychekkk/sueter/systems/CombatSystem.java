package net.swetychekkk.sueter.systems;

import com.badlogic.gdx.utils.Array;

import net.swetychekkk.sueter.characters.Enemy;
import net.swetychekkk.sueter.characters.Lighting;

/**
 * Разрешение попаданий снарядов по врагам.
 *
 * Отдельный класс, чтобы логику боя можно было переиспользовать,
 * когда врагов и снарядов станет несколько (Array/пулы и т.п.).
 */
public final class CombatSystem {
    private CombatSystem() {
    }

    /**
     * Проверяет один снаряд против списка врагов и наносит урон.
     * Каждый враг получает урон от конкретного снаряда не больше одного раза.
     *
     * @return количество засчитанных попаданий
     */
    public static int resolve(Lighting projectile, Array<Enemy> enemies) {
        if (projectile == null || !projectile.isActive()) return 0;

        int hits = 0;
        for (int i = 0; i < enemies.size; i++) {
            Enemy enemy = enemies.get(i);
            if (!enemy.isAlive()) continue;

            if (!projectile.attemptToDamage(enemy)) continue;

            enemy.takeDamage(projectile.getDamage());
            hits++;

            if (!projectile.isPiercing()) {
                projectile.deactivate();
                break;
            }
        }
        return hits;
    }

    /** То же самое, но для массива снарядов. */
    public static int resolve(Array<Lighting> projectiles, Array<Enemy> enemies) {
        int hits = 0;
        for (int i = 0; i < projectiles.size; i++) {
            hits += resolve(projectiles.get(i), enemies);
        }
        return hits;
    }

    /**
     * Убирает мёртвых врагов из массива (порядок не сохраняется) и освобождает их текстуры.
     *
     * @return сколько врагов удалено
     */
    public static int removeDead(Array<Enemy> enemies) {
        return removeDead(enemies, true);
    }

    /**
     * @param disposeTextures освобождать ли текстуры удалённых врагов.
     *                        Поставь false, если текстуры общие (AssetManager/атлас).
     */
    public static int removeDead(Array<Enemy> enemies, boolean disposeTextures) {
        int removed = 0;
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (!enemy.isDead()) continue;

            enemies.removeIndex(i);
            if (disposeTextures) {
                enemy.dispose();
            }
            removed++;
        }
        return removed;
    }
}
