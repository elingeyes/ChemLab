package com.chemlab.game.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;

/**
 * Fondo del juego: degradado azul oscuro, dos resplandores de color
 * y burbujas que suben despacio. Se dibuja detrás de todo (antes de la escena 3D y de la interfaz).
 */
public class FondoAnimado {

    private static final int CANTIDAD = 28;

    private static final Color[] TINTES = {
        new Color(0.20f, 0.85f, 1.00f, 1f),
        new Color(0.45f, 0.95f, 0.75f, 1f),
        new Color(0.65f, 0.55f, 1.00f, 1f)
    };

    private SpriteBatch batch;

    private Texture degradado;
    private Texture halo;
    private Texture anillo;

    private final Matrix4 proyeccion = new Matrix4();

    private int anchoAnterior = -1;
    private int altoAnterior = -1;

    private float tiempo;

    // Posición y tamaño en valores 0..1 para que no dependan de la resolución.
    private final float[] px = new float[CANTIDAD];
    private final float[] py = new float[CANTIDAD];
    private final float[] radio = new float[CANTIDAD];
    private final float[] velocidad = new float[CANTIDAD];
    private final float[] fase = new float[CANTIDAD];
    private final float[] alfa = new float[CANTIDAD];
    private final int[] tinte = new int[CANTIDAD];
    private final boolean[] esAnillo = new boolean[CANTIDAD];

    public void crear() {

        batch = new SpriteBatch();

        degradado = crearDegradado();
        halo = crearHalo(128);
        anillo = crearAnillo(96);

        for (int i = 0; i < CANTIDAD; i++) {

            px[i] = MathUtils.random();
            py[i] = MathUtils.random();

            // Radio relativo al alto de la pantalla.
            radio[i] = MathUtils.random(0.012f, 0.045f);

            velocidad[i] = MathUtils.random(0.010f, 0.035f);
            fase[i] = MathUtils.random(MathUtils.PI2);
            alfa[i] = MathUtils.random(0.10f, 0.26f);
            tinte[i] = MathUtils.random(TINTES.length - 1);
            esAnillo[i] = MathUtils.randomBoolean(0.6f);
        }
    }

    /**
     * @param intensidad 1 = fondo completo; valores menores atenúan las burbujas
     *                   (útil cuando hay una escena 3D encima).
     */
    public void dibujar(float delta, int anchoPx, int altoPx, float intensidad) {

        if (batch == null || anchoPx <= 0 || altoPx <= 0) {
            return;
        }

        // Evita saltos si la ventana estuvo pausada.
        tiempo += Math.min(delta, 0.1f);

        if (anchoPx != anchoAnterior || altoPx != altoAnterior) {
            proyeccion.setToOrtho2D(0f, 0f, anchoPx, altoPx);
            anchoAnterior = anchoPx;
            altoAnterior = altoPx;
        }

        Gdx.gl.glViewport(0, 0, anchoPx, altoPx);

        batch.setProjectionMatrix(proyeccion);
        batch.begin();

        // 1) Degradado de fondo.
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(degradado, 0f, 0f, anchoPx, altoPx);

        // 2) Resplandores (mezcla aditiva para que brillen).
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);

        float respiracion = 0.85f + 0.15f * MathUtils.sin(tiempo * 0.35f);

        float grande = Math.max(anchoPx, altoPx);

        batch.setColor(0.05f, 0.45f, 0.70f, 0.55f * respiracion * intensidad);
        batch.draw(halo,
            anchoPx * 0.5f - grande * 0.55f,
            altoPx * 1.02f - grande * 0.40f,
            grande * 1.10f,
            grande * 0.80f);

        batch.setColor(0.30f, 0.15f, 0.65f, 0.40f * respiracion * intensidad);
        batch.draw(halo,
            anchoPx * 0.05f - grande * 0.40f,
            altoPx * -0.05f - grande * 0.35f,
            grande * 0.80f,
            grande * 0.70f);

        // 3) Burbujas que suben.
        for (int i = 0; i < CANTIDAD; i++) {

            py[i] += velocidad[i] * Math.min(delta, 0.1f);

            if (py[i] > 1.08f) {
                py[i] = -0.08f;
                px[i] = MathUtils.random();
            }

            float oscilacion = MathUtils.sin(tiempo * 0.6f + fase[i]) * 0.012f;

            float diametro = radio[i] * 2f * altoPx;

            float x = (px[i] + oscilacion) * anchoPx - diametro / 2f;
            float y = py[i] * altoPx - diametro / 2f;

            // Aparecen y desaparecen suavemente en los bordes de arriba y abajo.
            float borde = MathUtils.clamp(Math.min(py[i], 1f - py[i]) / 0.12f, 0f, 1f);

            Color c = TINTES[tinte[i]];

            batch.setColor(c.r, c.g, c.b, alfa[i] * borde * intensidad);

            if (esAnillo[i]) {
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                batch.draw(anillo, x, y, diametro, diametro);
            } else {
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                batch.draw(halo, x, y, diametro, diametro);
            }
        }

        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, 1f);

        batch.end();
    }

    private Texture crearDegradado() {

        final int alto = 128;

        Pixmap pixmap = new Pixmap(2, alto, Pixmap.Format.RGBA8888);

        Color arriba = new Color(0.030f, 0.060f, 0.140f, 1f);
        Color medio = new Color(0.016f, 0.030f, 0.080f, 1f);
        Color abajo = new Color(0.008f, 0.014f, 0.040f, 1f);

        for (int y = 0; y < alto; y++) {

            float t = y / (float) (alto - 1);

            Color c = new Color();

            if (t < 0.5f) {
                c.set(arriba).lerp(medio, t / 0.5f);
            } else {
                c.set(medio).lerp(abajo, (t - 0.5f) / 0.5f);
            }

            pixmap.setColor(c);
            pixmap.drawPixel(0, y);
            pixmap.drawPixel(1, y);
        }

        Texture textura = new Texture(pixmap);
        textura.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        pixmap.dispose();

        return textura;
    }

    /** Círculo blanco que se desvanece hacia el borde. */
    private Texture crearHalo(int tam) {

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        float c = tam / 2f;

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float d = (float) Math.sqrt((x + 0.5f - c) * (x + 0.5f - c) + (y + 0.5f - c) * (y + 0.5f - c)) / c;

                float a = MathUtils.clamp(1f - d, 0f, 1f);

                a = a * a;

                pixmap.setColor(1f, 1f, 1f, a);
                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);
        textura.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        pixmap.dispose();

        return textura;
    }

    /** Burbuja: aro fino, relleno muy tenue y un brillo arriba a la izquierda. */
    private Texture crearAnillo(int tam) {

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        float c = tam / 2f;
        float radioExterior = c - 1.5f;
        float grosor = Math.max(2f, tam * 0.045f);

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float dx = x + 0.5f - c;
                float dy = y + 0.5f - c;

                float d = (float) Math.sqrt(dx * dx + dy * dy);

                float cobertura = MathUtils.clamp(radioExterior - d + 0.5f, 0f, 1f);

                // 1 en el aro, 0 en el interior.
                float aro = MathUtils.clamp(1f - (radioExterior - d) / grosor, 0f, 1f);

                float relleno = 0.10f;

                // Brillo pequeño en la esquina superior izquierda.
                float bx = x + 0.5f - c * 0.62f;
                float by = y + 0.5f - c * 0.62f;
                float brillo = MathUtils.clamp(1f - (float) Math.sqrt(bx * bx + by * by) / (c * 0.22f), 0f, 1f);

                float a = Math.max(Math.max(aro, relleno), brillo * 0.9f) * cobertura;

                pixmap.setColor(1f, 1f, 1f, a);
                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);
        textura.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        pixmap.dispose();

        return textura;
    }

    public void dispose() {

        if (batch != null) {
            batch.dispose();
            batch = null;
        }

        if (degradado != null) {
            degradado.dispose();
            degradado = null;
        }

        if (halo != null) {
            halo.dispose();
            halo = null;
        }

        if (anillo != null) {
            anillo.dispose();
            anillo = null;
        }
    }
}
