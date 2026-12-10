package net.swetychekkk.sueter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;

import net.swetychekkk.sueter.Dialogues;
import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;
import net.swetychekkk.sueter.characters.Lighting;
import net.swetychekkk.sueter.characters.enemies.Boynextdoor;
import net.swetychekkk.sueter.elements.Fonts;
import net.swetychekkk.sueter.elements.InteractionZone;
import net.swetychekkk.sueter.elements.Subtitles;
import net.swetychekkk.sueter.elements.UiHandler;
import net.swetychekkk.sueter.suetergame;
import net.swetychekkk.sueter.systems.CombatSystem;
import net.swetychekkk.sueter.wiggleTracker;

public class ScreenGame implements Screen {
    suetergame suetergame;
    public wiggleTracker wiggleTracker;
    UiHandler uiHandler;
    Character character = new Character();
    Texture levelBackground;
    Array<Enemy> enemies = new Array<>();
    Array<InteractionZone> interactionZones = new Array<>();
    Lighting lightningBolt;
    Subtitles subtitles;
    int SCR_HEIGHT = net.swetychekkk.sueter.suetergame.SCR_HEIGHT;
    int SCR_WIDTH = net.swetychekkk.sueter.suetergame.SCR_WIDTH;
    private boolean lightningKeyWasDown = false;
    private final GlyphLayout enemyHealthLayout = new GlyphLayout();
    private int level = 1;
    private int backgroundLevel = -1;
    private int loreProgress = 1;
    private boolean interactBlocked = false;

    public ScreenGame(suetergame suetergame) {
        this.suetergame = suetergame;
    }

    @Override
    public void show() {
        wiggleTracker = new wiggleTracker(0.00002f, 0.03f, 2f);
        uiHandler = new UiHandler(SCR_WIDTH, SCR_HEIGHT, suetergame);
        lightningBolt = new Lighting("lighting.png", 3f, 64 * 3 / 3 * 2.3f, 64 * 3 / 3);
        subtitles = new Subtitles(SCR_WIDTH, SCR_HEIGHT, suetergame.camera, Fonts.small);
        character.setPan(500f);

        setLevel(level);
    }

    private static String backgroundPath(int lvl) {
        switch (lvl) {
            case 1:  return "backgrounds/roomv2.png";
            case 2:  return "backgrounds/location1/Coridor.png";
            case 3:  return "backgrounds/panelki.png";
            case 4:  return "backgrounds/store/pic9.jpeg";
            default: return "backgrounds/background.png";
        }
    }

    public void setLevel(int newLevel) {
        level = newLevel;

        if (backgroundLevel != level) {
            if (levelBackground != null) levelBackground.dispose(); // освобождаем старую VRAM
            levelBackground = new Texture(backgroundPath(level));
            backgroundLevel = level;
        }

        for (int i = 0; i < enemies.size; i++) enemies.get(i).dispose();
        enemies.clear();
        spawnInitialEnemies();

        interactionZones.clear();
        spawnLevelInteractions();
        interactBlocked = true;
        if (uiHandler != null) uiHandler.interactButton.setVisible(false);
    }

    public int getLevel() { return level; }

    private void spawnInitialEnemies() {
        switch (level) {
            case 2:
                if (loreProgress == 1 || loreProgress==4) {
                    Boynextdoor neighbor = new Boynextdoor(700f, 140f);
                    neighbor.setDummy(true);
                    neighbor.flipX = true;
                    enemies.add(neighbor);
                }
                break;

            case 3:
                enemies.add(new Boynextdoor(1000f, 140f));
                break;
        }
    }

    private void spawnLevelInteractions() {
        switch (level) {
            case 1:
                if (loreProgress==1) {subtitles.talk(Dialogues.ROOM_INTRO);}
                interactionZones.add(new InteractionZone(
                    20f, 140f, 50f, 230f,
                    "Выйти",
                    () -> {
                        setLevel(2);
                        character.setPan(100f);
                    }
                ));
                if (loreProgress==2) {
                    interactionZones.add(new InteractionZone(
                        500f, 140f, 120f, 230f,
                        "Сесть за комп",
                        () -> {
                            subtitles.talk(Dialogues.PC_AGAIN_3);
                            loreProgress=4;
                        }
                    ));
                }
                break;

            case 2:
                if (loreProgress==1||loreProgress==4) {
                    interactionZones.add(new InteractionZone(
                        700f, 140f, 50f, 230f,
                        "Поговорить",
                        () -> {
                            if (loreProgress==1) {
                                subtitles.talk(Dialogues.NEIGHBOR_FIRST);
                                loreProgress = 2;
                            } else if (loreProgress==4) {
                                subtitles.talk(Dialogues.SOSED_ANGRY);
                                loreProgress=5;
                            } else {
                                subtitles.say(Dialogues.NEIGHBOR_AFTER);
                            }
                        }
                    ));
                }
                interactionZones.add(new InteractionZone(
                    200f, 140f, 120f, 230f,
                    "В квартиру",
                    () -> {
                        if (loreProgress==2) {setLevel(1); enemies.clear(); character.setPan(20f);}else{subtitles.say("Чуть позже, стоит ему ответить");}
                    }
                ));

                interactionZones.add(new InteractionZone(
                    1000f, 140f, 120f, 230f,
                    "Войти",
                    () -> {
                        if (loreProgress!=5) {
                            subtitles.say(Dialogues.CORRIDOR_LEAVE);
                        } else {
                            setLevel(3);
                            character.setPan(30f);
                        }
                    }
                ));
                break;
        }
    }

    @Override
    public void render(float delta) {
        character.update(delta);
        lightningBolt.update(delta);

        wiggleTracker.updateProgress(delta, uiHandler.progressBar, uiHandler);
        if (loreProgress < 5) wiggleTracker.canPress = false;

        subtitles.update(delta);

        character.canMove = !wiggleTracker.isCharging && !subtitles.isTalking();

        boolean moveLeftPressed = uiHandler.leftButton.isTouched() || Gdx.input.isKeyPressed(Input.Keys.A);
        boolean moveRightPressed = uiHandler.rightButton.isTouched() || Gdx.input.isKeyPressed(Input.Keys.D);

        character.RecalcMoves(SCR_WIDTH, SCR_HEIGHT, delta, moveRightPressed, (moveLeftPressed || moveRightPressed));

        updateInteractionZones();
        updateEnemies(delta);

        CombatSystem.resolve(lightningBolt, enemies);
        CombatSystem.removeDead(enemies);

        boolean isLaunching = Gdx.input.isKeyPressed(Input.Keys.E) || uiHandler.lightButton.isTouched();
        if (isLaunching && !lightningKeyWasDown && !lightningBolt.isActive() && uiHandler.progressBar.progress >= 0.3f) {
            uiHandler.progressBar.progress -= 0.3f;
            character.startLightning();
            lightningBolt.spawn(character.getX(), character.getY(), character.isFlipX());
        }
        lightningKeyWasDown = isLaunching;

        if (uiHandler.bootsAbility.isTouched()) {
            character.speed = 1.8f * 200;
        }

        uiHandler.healthBar.progress = 1f / character.getMaxHealth() * character.getHealth();

        ScreenUtils.clear(0.15f, 0.15f, 0.2f, 1f);

        suetergame.batch.begin();
        if (levelBackground != null) {
            suetergame.batch.draw(levelBackground, 0, 0, SCR_WIDTH, SCR_HEIGHT);
        }
        for (int i = 0; i < enemies.size; i++) {
            enemies.get(i).draw(suetergame.batch);
        }

        character.Draw(suetergame.batch, delta, this);
        lightningBolt.draw(suetergame.batch);

        for (int i = 0; i < interactionZones.size; i++) {
            interactionZones.get(i).drawPrompt(suetergame.batch);
        }

        for (int i = 0; i < enemies.size; i++) {
            drawEnemyHealth(suetergame.batch, enemies.get(i));
        }
        uiHandler.Draw();
        subtitles.draw(suetergame.batch);
        suetergame.batch.end();
    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {
        for (int i = 0; i < enemies.size; i++) enemies.get(i).dispose();
        enemies.clear();
        character.dispose();
        if (levelBackground != null) levelBackground.dispose();
        lightningBolt.dispose();
    }

    private void updateInteractionZones() {
        uiHandler.interactButton.setVisible(false);

        if (subtitles.isTalking()) {
            interactBlocked = true;
            return;
        }

        boolean interactHeld = uiHandler.interactButton.isHeld()
            || Gdx.input.isKeyPressed(Input.Keys.F);

        if (interactBlocked) {
            if (interactHeld) return;
            interactBlocked = false;
        }

        for (int i = 0; i < interactionZones.size; i++) {
            if (interactionZones.get(i).update(character, uiHandler)) break;
        }
    }

    private void updateEnemies(float delta) {
        for (int i = 0; i < enemies.size; i++) {
            Enemy enemy = enemies.get(i);
            enemy.update(delta);
            enemy.updateCombat(character, delta);
            enemy.move(character, delta);
        }
    }

    private void drawEnemyHealth(Batch batch, Enemy enemy) {
        BitmapFont font = Fonts.enemyHp;

        String text = (int) Math.ceil(enemy.getHealth()) + " / " + (int) enemy.getMaxHealth();
        enemyHealthLayout.setText(font, text);
        float textX = enemy.getCenterX() - enemyHealthLayout.width / 2f;
        float textY = enemy.getY() + enemy.getHeight() + enemyHealthLayout.height + 6f;
        float hp = enemy.getHealthPercent();
        if (hp > 0.6f) {
            font.setColor(Color.GREEN);
        } else if (hp > 0.3f) {
            font.setColor(Color.YELLOW);
        } else {
            font.setColor(Color.RED);
        }
        if (!enemy.isDummy()) {font.draw(batch, enemyHealthLayout, textX, textY);}

        font.setColor(Color.WHITE);
    }
}
