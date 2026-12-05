package com.chemlab.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.MathUtils;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.pantallas.ConstructorScreen;

import static com.chemlab.game.ChemLabGame.*;

/** Efecto de confeti. */
public class Confeti {

    private final ChemLabGame juego;

    public Confeti(ChemLabGame juego) {
        this.juego = juego;
    }

    public static final int MAX_CONFETI = 30;

    private static final Color[] COLORES_CONFETI = {
        new Color(1f, 0.85f, 0.2f, 1f),
        new Color(0.3f, 0.9f, 1f, 1f),
        new Color(1f, 0.4f, 0.6f, 1f),
        new Color(0.5f, 1f, 0.5f, 1f),
        new Color(0.8f, 0.6f, 1f, 1f),
        new Color(1f, 0.6f, 0.2f, 1f)
    };

    public final ModelInstance[] confeti = new ModelInstance[MAX_CONFETI];

    public final float[] confX = new float[MAX_CONFETI];

    public final float[] confY = new float[MAX_CONFETI];

    public final float[] confZ = new float[MAX_CONFETI];

    public final float[] confVX = new float[MAX_CONFETI];

    public final float[] confVY = new float[MAX_CONFETI];

    public final float[] confVZ = new float[MAX_CONFETI];

    public final float[] confVida = new float[MAX_CONFETI];

    public void actualizarConfeti(float delta) {

        for (int i = 0; i < MAX_CONFETI; i++) {

            if (confVida[i] <= 0f) continue;

            confVida[i] -= delta;
            confVY[i] -= 9f * delta;

            confX[i] += confVX[i] * delta;
            confY[i] += confVY[i] * delta;
            confZ[i] += confVZ[i] * delta;

            if (confY[i] < ConstructorScreen.MESA_ARRIBA + 0.07f) {
                confY[i] = ConstructorScreen.MESA_ARRIBA + 0.07f;
                confVY[i] *= -0.35f;
                confVX[i] *= 0.8f;
                confVZ[i] *= 0.8f;
            }

            float esc = Math.max(0.001f, Math.min(1f, confVida[i]));

            confeti[i].transform.setToTranslation(confX[i], confY[i], confZ[i]).scale(esc, esc, esc);
        }
    }

    /** Explosión de confeti sobre la zona de unión. */
    public void lanzarConfeti() {

        for (int i = 0; i < MAX_CONFETI; i++) {

            confX[i] = ConstructorScreen.ZONA_CX + MathUtils.random(-1.5f, 1.5f);
            confY[i] = 0.9f;
            confZ[i] = ConstructorScreen.ZONA_CZ + MathUtils.random(-0.6f, 0.6f);

            confVX[i] = MathUtils.random(-2.2f, 2.2f);
            confVY[i] = MathUtils.random(3.5f, 6.5f);
            confVZ[i] = MathUtils.random(-1.5f, 1.5f);

            confVida[i] = MathUtils.random(1.0f, 1.8f);

            juego.escenario3D.colorear(confeti[i], COLORES_CONFETI[i % COLORES_CONFETI.length]);
        }
    }
}
