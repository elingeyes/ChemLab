package com.chemlab.game.modelo;

import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.scenes.scene2d.ui.Label;

/** Un átomo dibujado en 3D (también se usa para los dos pedestales). */
public class AtomoVis {
    public ModelInstance inst;
    public Label etiqueta;
    public boolean metal;
    public boolean enZona;
    public boolean arrastrando;
    public float x, y, z;
    public float tx, tz;
    public float radio;
    public float aparicion = 0f;
}
