package net.swetychekkk.sueter.characters;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;

public class Boynextdoor extends Enemy {
    public Boynextdoor(float x, float y) {
        super(x,y, 200f, new Texture("charnull.png"), 20f, 0.3f, 60f);
    }

    @Override
    public void move(Character character, float delta) {
        Vector2 direction = new Vector2(
            character.getX()+84 - this.position.x,
            character.getY() - this.position.y
        );
        direction.nor();
        this.setPosition(this.position.x + direction.x*this.speed*delta,this.position.y + direction.y*this.speed*delta);
    }

    @Override
    public void draw(Batch batch) {
        batch.draw(this.texture, position.x, position.y, texture.getWidth()*3, texture.getHeight()*3);
    }
}
