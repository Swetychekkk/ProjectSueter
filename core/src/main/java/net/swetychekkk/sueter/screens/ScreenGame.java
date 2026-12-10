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

import net.swetychekkk.sueter.characters.Character;
import net.swetychekkk.sueter.characters.Enemy;
import net.swetychekkk.sueter.characters.Lighting;
import net.swetychekkk.sueter.characters.enemies.Boynextdoor;
import net.swetychekkk.sueter.characters.enemies.Mfu666;
import net.swetychekkk.sueter.characters.enemies.Telejka;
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
    Texture backgroundTexture;
    Texture pic7;
    Texture pic8;
    Texture pic9;
    Array<Enemy> enemies = new Array<>();
    Array<InteractionZone> interactionZones = new Array<>();
    Lighting lightningBolt;
    Subtitles subtitles;
    int SCR_HEIGHT = net.swetychekkk.sueter.suetergame.SCR_HEIGHT;
    int SCR_WIDTH = net.swetychekkk.sueter.suetergame.SCR_WIDTH;
    private boolean lightningKeyWasDown = false;
    private final GlyphLayout enemyHealthLayout = new GlyphLayout();

    private float progress = 0f;

//    GAME PROGRESS
    private int level = 1;
    private Texture levelBackground;
    private int backgroundLevel = -1;
    private int progressflag = 0;

    private static String backgroundPath(int lvl) {
        switch (lvl) {
            case 1:  return "backgrounds/roomv2.png";
            case 2:  return "backgrounds/location1/Coridor.png";
            case 3:  return "backgrounds/panelki.png";
            case 4:  return "backgrounds/store/pic9.jpeg";
            default: return "backgrounds/background.png";
        }
    }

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

    private void spawnInitialEnemies() {
        switch (level) {
            case 3: enemies.add(new Boynextdoor(1000f, 140f));
        }
//        enemies.add(new Boynextdoor(500f, 140f));
//        enemies.add(new Telejka(700f, 140f));
//        enemies.add(new Mfu666(700f, 140f));
    }

    private void spawnLevelInteractions() {
        switch (level) {
            case 2:
                interactionZones.add(new InteractionZone(
                    1000f, 140f, 120f, 230f,
                    "Войти",
                    () -> {
//                        setLevel(3);
                        subtitles.say("Я не хочу туда. На улице мокро, да и каточка в танках сама себя не доиграет!");
//                        character.setPan(20);
                    }
                ));
                break;
            case 1:
                subtitles.talk("*громко кричит и проклянает напарников*", "*стуки в дверь*","*СТУЧИТ УСЕРДНЕЕ*", "ОПЯТЬ СОСЕД ОТВЛЕКАЕТ МЕНЯ ОТ ИГРЫ!!!! ЧТО ЕМУ НАДО ТАК ПОЗДНО!!!!!?!!");
                interactionZones.add(new InteractionZone(
                    20f, 140f, 50, 230f,
                    "Выйти",
                    () -> {
                        setLevel(2);
                        character.setPan(100);
                        if (progressflag == 0) {
                            Boynextdoor neighbor = new Boynextdoor(700f, 140f);
                            neighbor.setDummy(true);
                            neighbor.flipX=true;
                            enemies.add(neighbor);
                        }
                    }
                ));
                break;
        }
    }

    public void setLevel(int newLevel) {
        if (newLevel == level && levelBackground != null) return; // ничего не изменилось — выходим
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
        if (uiHandler != null) uiHandler.interactButton.setVisible(false);
    }

    public int getLevel() { return level; }

    @Override
    public void render(float delta) {
        //standart
        character.update(delta);
        lightningBolt.update(delta);

        wiggleTracker.updateProgress(delta, uiHandler.progressBar, uiHandler);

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
        switch (level) {
            case 2: {
                wiggleTracker.canPress = false;
                interactionZones.add(new InteractionZone(
                    700f, 140f, 50f, 230f,
                    "Поговорить",
                    () -> {
                        if (progressflag == 0) {subtitles.talk(
                            "Сосед: Как ты надоел мне уже со своими дурацкими играми. Скоро провод тебе перережу, еще хоть один шумок.",
                            "-Иди спи уже, не твое дело, 3 час ночи",
                            "Сосед: Ну я тебе еще припомню, дружочек мой",
                            "-Ага, конечно я перестану"
                        );}else{
                            subtitles.say("Сосед: Надеюсь ты меня понял, не трогай меняя больше");
                        }
//                        character.setPan(90);
                    }
                ));
            }
            break;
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



    private void drawProgressBar() {

//        suetergame.batch.setColor(Color.WHITE);
//        float t = 3f; // толщина
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y,             BAR_W, t); // низ
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y + BAR_H - t, BAR_W, t); // верх
//        suetergame.batch.draw(whitePixel, BAR_X,             BAR_Y,             t,     BAR_H); // лево
//        suetergame.batch.draw(whitePixel, BAR_X + BAR_W - t, BAR_Y,             t,     BAR_H); // право

//        font.setColor(Color.WHITE);
//        font.draw(suetergame.batch, "Зажми ЛКМ и подвигай мышью", BAR_X, BAR_Y + BAR_H + 50);
//        font.draw(suetergame.batch, String.format("%d%%", (int)(progress * 100f)), BAR_X, BAR_Y - 20);
    }
}
