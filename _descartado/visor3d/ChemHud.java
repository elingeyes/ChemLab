package com.chemlab.game.visor3d;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** HUD 2D (Stage + Table) con la ficha química del objeto seleccionado. */
public class ChemHud implements Disposable {

    private static final float PANEL_WIDTH = 380f;

    private final Stage stage = new Stage(new ScreenViewport());
    private final BitmapFont font = new BitmapFont();
    private final Texture pixel;

    private final Table panel = new Table();
    private final Label nameLabel, formulaLabel, categoryLabel, descLabel, propsLabel;

    public ChemHud() {
        // Textura 1x1 para el fondo del panel (evita depender de un skin externo)
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
        Drawable bg = new TextureRegionDrawable(new TextureRegion(pixel))
                .tint(new Color(0.05f, 0.08f, 0.13f, 0.88f));

        nameLabel     = makeLabel(Color.WHITE, 1.6f, false);
        formulaLabel  = makeLabel(Color.GOLD, 1.4f, false);
        categoryLabel = makeLabel(Color.CYAN, 1.1f, false);
        descLabel     = makeLabel(Color.LIGHT_GRAY, 1.1f, true);
        propsLabel    = makeLabel(Color.WHITE, 1.1f, true);

        panel.setBackground(bg);
        panel.pad(14);
        panel.defaults().left().growX().padBottom(6);
        panel.add(nameLabel).row();
        panel.add(formulaLabel).row();
        panel.add(categoryLabel).row();
        panel.add(descLabel).row();
        panel.add(propsLabel).row();
        panel.setVisible(false);

        Table root = new Table();
        root.setFillParent(true);
        root.bottom().left().pad(16);
        root.add(panel).width(PANEL_WIDTH);
        stage.addActor(root);

        Table hintTable = new Table();
        hintTable.setFillParent(true);
        hintTable.top().pad(10);
        Label hint = makeLabel(Color.LIGHT_GRAY, 1.1f, false);
        hint.setText("Toca un vaso o una molécula para ver su información");
        hintTable.add(hint);
        stage.addActor(hintTable);
    }

    private Label makeLabel(Color color, float scale, boolean wrap) {
        Label l = new Label("", new LabelStyle(font, color));
        l.setFontScale(scale);
        l.setWrap(wrap);
        return l;
    }

    public void show(ChemInfo info) {
        nameLabel.setText(info.name);
        formulaLabel.setText(info.formula);
        categoryLabel.setText(info.category);
        descLabel.setText(info.description);

        StringBuilder sb = new StringBuilder();
        for (String p : info.properties) sb.append("\u2022 ").append(p).append('\n');
        propsLabel.setText(sb.toString().trim());

        panel.clearActions();
        panel.setVisible(true);
        panel.getColor().a = 0f;
        panel.addAction(Actions.fadeIn(0.2f));
    }

    public void hide() {
        panel.clearActions();
        panel.addAction(Actions.sequence(Actions.fadeOut(0.15f), Actions.visible(false)));
    }

    public Stage getStage() { return stage; }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    public void resize(int w, int h) { stage.getViewport().update(w, h, true); }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
        pixel.dispose();
    }
}
