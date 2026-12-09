package net.swetychekkk.sueter.characters.enemies;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

import net.swetychekkk.sueter.assets.Animations;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;

public class Mfu666 extends Enemy {
    private static final float DETECT_RADIUS = 360f;
    private static final float SHOOT_COOLDOWN = 1.2f;
    private static final float PROJECTILE_SPEED = 320f;
    private static final float PROJECTILE_SIZE = 20f;
    private static final int MAX_PROJECTILES = 32;

    private final float[] projX = new float[MAX_PROJECTILES];
    private final float[] projY = new float[MAX_PROJECTILES];
    private final boolean[] projFlipped = new boolean[MAX_PROJECTILES];
    private int projCount = 0;

    Pixmap pm;
    private Texture whitePixel;

    private final TextureRegion projTexture;
    private final Rectangle projBounds = new Rectangle();

    private float shootTimer = SHOOT_COOLDOWN;

    public Mfu666(float x, float y) {
        super(x, y, 180f,
            Animations.load("Gritty Retro Office Copier.png", 256, 256, 1, 0.15f),
            20f, 0.3f, 60f);
        this.drawScale=0.8f;

        pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        whitePixel = new Texture(pm);
        pm.dispose();

        projTexture = Animations.load("cart_ss.png", 77, 77, 4, 0.15f).getKeyFrame(0f);
    }

    @Override
    public void updateCombat(Character target, float delta) {
        if (isDummy) return;

        if (isDead() || target == null || target.isDead()) {
            if (isAttacking()) {
                endAttack();
            }
            return;
        }
        faceTarget(target);
        shootTimer = Math.max(0f, shootTimer - delta);
        if (shootTimer <= 0) {
            if (isInRadius(target)) {

                launchProj(flipX);

                shootTimer = SHOOT_COOLDOWN;
            }
        }
        for (int i = 0; i < projCount; i++) {
            moveProjectile(i, delta);
        }
    }

    @Override
    public void draw(Batch batch) {
        super.draw(batch);
        for (int i = 0; i < projCount; i++) {
            batch.draw(whitePixel, projX[i], projY[i],
                60, 6);
        }
    }

    private void removeProjectile(int i) {
        int last = projCount - 1;
        projX[i]       = projX[last];
        projY[i]       = projY[last];
        projFlipped[i] = projFlipped[last];
        projCount--;
    }

    public void launchProj(Boolean isFlipped) {
        if (projCount < MAX_PROJECTILES) {
            projX[projCount]=getCenterX()-60f;
            projY[projCount]=getCenterY()+30f;
            projFlipped[projCount] = isFlipped;

            projCount++;
        }
    }

    public void moveProjectile(int projectile, float delta) {
        if (projX[projectile] >= 0) {
            if (projFlipped[projectile]) {
                projX[projectile] -= delta*PROJECTILE_SPEED;
            } else {
                projX[projectile] += delta*PROJECTILE_SPEED;
            }
        } else {
            removeProjectile(projectile);
        }
    }

    public void drawProjectiles(Batch batch, float delta) {
        for (int i = projCount-1; i>=0; i--) {
            moveProjectile(i, delta);
            batch.draw(projTexture, projX[i], projY[i], projTexture.getRegionWidth(), projTexture.getRegionHeight());
        }
    }

    @Override
    public void move(Character character, float delta) {
        if (isDummy) {
            isIdle = true;
        }
    }

    private boolean isInRadius(net.swetychekkk.sueter.characters.Character target) {
        float dx = target.getCenterX() - getCenterX();
        float dy = target.getCenterY() - getCenterY();
        return dx * dx + dy * dy <= DETECT_RADIUS * DETECT_RADIUS;
    }
}
