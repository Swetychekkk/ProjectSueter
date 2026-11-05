package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector;
import com.badlogic.gdx.math.Vector2;

public abstract class Enemy {
    protected final float maxHealth;
    protected final float healTime;
    protected final float healCoeff;

    protected Vector2 position;
    protected float health;
    protected float speed;
    protected final Texture texture;

    private float healTimer = 0f;

    public Enemy(float x, float y, float maxHealth, Texture texture, float healthTime, float healCoeff, float speed) {
        this.position = new Vector2(x,y);

        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.texture = texture;
        this.healTime = healthTime;
        this.healCoeff = healCoeff;
        this.speed = speed;
    }

    public void takeDamage(float damage) {
        health -= damage;
    }

    protected void setPosition(float x, float y) {
        this.position.x = x;
        this.position.y = y;
    }

    public void heal(float delta) {

        if (health >= maxHealth) {
            return;
        }

        healTimer += delta;

        if (healTimer >= healTime) {

            health += maxHealth * healCoeff;

            if (health > maxHealth) {
                health = maxHealth;
            }

            healTimer -= healTime;
        }
    }

    public abstract void move(Character character, float delta);

    public abstract void draw(Batch batch);

}
