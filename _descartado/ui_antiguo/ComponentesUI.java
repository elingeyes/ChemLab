package com.chemlab.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class ComponentesUI {

    private final Skin skin;
    private final BitmapFont fuente;

    public ComponentesUI(Skin skin, BitmapFont fuente) {
        this.skin = skin;
        this.fuente = fuente;
    }

    public Label crearLabel(String texto, String estilo, float escala) {

        Label label = new Label(texto, skin, estilo);
        label.setFontScale(escala);

        return label;
    }

    public Label crearParrafo(String texto, String estilo) {

        Label label = new Label(texto, skin, estilo);

        label.setWrap(true);
        label.setAlignment(com.badlogic.gdx.utils.Align.center);

        return label;
    }

    public BitmapFont getFuente() {
        return fuente;
    }

    public Skin getSkin() {
        return skin;
    }
}
