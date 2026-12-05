package com.chemlab.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import com.chemlab.game.ChemLabGame;

import static com.chemlab.game.ChemLabGame.*;

/** Skin, estilos de texto/botón, fondos redondeados y avatar circular. */
public class EstilosUI {

    private final ChemLabGame juego;

    public EstilosUI(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final Color CIAN = new Color(0.10f, 0.85f, 1f, 1f);

    private static final Color BLANCO = new Color(0.94f, 0.97f, 1f, 1f);

    private static final Color GRIS_AZUL = new Color(0.65f, 0.80f, 0.91f, 1f);

    public void crearSkin() {

        juego.skin = new Skin();

        juego.fuente = juego.crearFuente();

        juego.fuente.getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        juego.fuente.setUseIntegerPositions(false);

        // Guarda la escala base y aplica el tamaño de texto elegido.
        juego.escalaBaseFuente = juego.fuente.getData().scaleX;
        juego.componentesUI.aplicarTamanoTexto();

        juego.skin.add("fuente", juego.fuente);

        // PANELES Y TARJETAS
        agregarFondo("panel",
            new Color(0.025f, 0.055f, 0.13f, 0.90f),
            new Color(0.10f, 0.65f, 0.90f, 0.95f), 3f, 0.05f);

        agregarFondo("tarjeta",
            new Color(0.055f, 0.12f, 0.22f, 0.96f),
            new Color(0.12f, 0.48f, 0.70f, 0.85f), 2f, 0.06f);

        agregarFondo("badge",
            new Color(0.03f, 0.30f, 0.42f, 1f),
            new Color(0.12f, 0.80f, 1f, 1f), 2f);

        // BOTONES
        agregarFondo("botonCian",
            new Color(0.02f, 0.55f, 0.75f, 1f),
            new Color(0.35f, 0.93f, 1f, 1f), 3f, 0.16f);

        agregarFondo("botonVerde",
            new Color(0.06f, 0.50f, 0.30f, 1f),
            new Color(0.35f, 0.95f, 0.65f, 1f), 3f, 0.16f);

        agregarFondo("botonNaranja",
            new Color(0.75f, 0.30f, 0.05f, 1f),
            new Color(1f, 0.70f, 0.30f, 1f), 3f, 0.16f);

        agregarFondo("botonMorado",
            new Color(0.32f, 0.18f, 0.65f, 1f),
            new Color(0.70f, 0.55f, 1f, 1f), 3f, 0.16f);

        // BARRA DE EXPERIENCIA (parches pequeños: el mínimo es 16 px de alto)
        agregarFondo("barraFondo",
            new Color(0.025f, 0.07f, 0.13f, 1f),
            new Color(0.10f, 0.35f, 0.50f, 1f),
            2f, 24, 6f, 8);

        agregarFondo("barraProgreso",
            new Color(0.05f, 0.80f, 0.95f, 1f),
            new Color(0.40f, 0.95f, 1f, 1f),
            2f, 24, 6f, 8);

        // AVATAR
        agregarCirculo("avatar",
            new Color(0.05f, 0.65f, 0.85f, 1f),
            new Color(0.40f, 0.93f, 1f, 1f));

        // PIXEL BLANCO (se tiñe para oscurecer el fondo detrás de las ventanas)
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();

        Texture texPixel = new Texture(pix);
        pix.dispose();

        juego.skin.add("pixel_tex", texPixel);
        juego.skin.add("pixel", new TextureRegionDrawable(new TextureRegion(texPixel)), Drawable.class);

        crearEstiloBoton("jugar", "botonCian");
        crearEstiloBoton("aprender", "botonVerde");
        crearEstiloBoton("retos", "botonNaranja");
        crearEstiloBoton("volver", "botonMorado");

        crearEstiloTexto("texto", BLANCO);
        crearEstiloTexto("titulo", CIAN);
        crearEstiloTexto("detalle", GRIS_AZUL);
        crearEstiloTexto("ok", new Color(0.40f, 1f, 0.60f, 1f));
        crearEstiloTexto("alerta", new Color(1f, 0.50f, 0.40f, 1f));
    }

    private void crearEstiloTexto(String nombre, Color color) {

        Label.LabelStyle estilo = new Label.LabelStyle();

        estilo.font = juego.fuente;
        estilo.fontColor = color;

        juego.skin.add(nombre, estilo);
    }

    private void crearEstiloBoton(String nombre, String fondo) {

        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle();

        estilo.up = juego.skin.getDrawable(fondo);

        // Al pasar el cursor el feedback es el zoom (ver crearBoton).
        // Al presionar se oscurece.
        estilo.down = juego.skin.newDrawable(fondo, new Color(0.75f, 0.75f, 0.75f, 1f));

        estilo.font = juego.fuente;
        estilo.fontColor = Color.WHITE;

        juego.skin.add(nombre, estilo);
    }

    private void agregarFondo(String nombre, Color relleno, Color borde, float grosor) {
        agregarFondo(nombre, relleno, borde, grosor, 64, 18f, 20, 0f);
    }

    /** Fondo con relieve: más claro arriba y más oscuro abajo (0 = plano, ~0.15 = marcado). */
    private void agregarFondo(String nombre, Color relleno, Color borde, float grosor, float relieve) {
        agregarFondo(nombre, relleno, borde, grosor, 64, 18f, 20, relieve);
    }

    private void agregarFondo(
        String nombre,
        Color relleno,
        Color borde,
        float grosor,
        int tam,
        float radio,
        int corte
    ) {
        agregarFondo(nombre, relleno, borde, grosor, tam, radio, corte, 0f);
    }

    private void agregarFondo(
        String nombre,
        Color relleno,
        Color borde,
        float grosor,
        int tam,
        float radio,
        int corte,
        float relieve
    ) {

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float d = distanciaRedondeada(x + 0.5f, y + 0.5f, tam, tam, radio);

                // Cobertura de la forma (antialiasing de ~1 px).
                float cobertura = MathUtils.clamp(0.5f - d, 0f, 1f);

                // 0 = borde, 1 = relleno.
                float mezcla = MathUtils.clamp(-d - grosor + 0.5f, 0f, 1f);

                // Relieve: las filas de arriba se aclaran y las de abajo se oscurecen.
                // Solo se toca la parte fija del 9-patch; el centro (que se estira) queda liso.
                float luz = 0f;

                if (relieve != 0f) {
                    if (y < corte) {
                        luz = relieve * (1f - y / (float) corte);
                    } else if (y >= tam - corte) {
                        luz = -relieve * 0.8f * ((y - (tam - corte) + 1f) / corte);
                    }
                }

                float rr = tonificar(relleno.r, luz);
                float gg = tonificar(relleno.g, luz);
                float bb = tonificar(relleno.b, luz);

                float r = MathUtils.lerp(borde.r, rr, mezcla);
                float g = MathUtils.lerp(borde.g, gg, mezcla);
                float b = MathUtils.lerp(borde.b, bb, mezcla);
                float a = MathUtils.lerp(borde.a, relleno.a, mezcla) * cobertura;

                pixmap.setColor(r, g, b, a);
                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);

        textura.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();

        NinePatch patch = new NinePatch(textura, corte, corte, corte, corte);

        juego.skin.add(nombre + "_tex", textura);
        juego.skin.add(nombre, new NinePatchDrawable(patch), Drawable.class);
    }

    /** luz > 0 acerca el canal al blanco; luz < 0 lo oscurece. */
    private float tonificar(float canal, float luz) {

        if (luz >= 0f) {
            return canal + (1f - canal) * luz;
        }

        return canal * (1f + luz);
    }

    private float distanciaRedondeada(
        float x,
        float y,
        float ancho,
        float alto,
        float radio
    ) {

        float cx = ancho / 2f;
        float cy = alto / 2f;

        float qx = Math.abs(x - cx) - (cx - radio);
        float qy = Math.abs(y - cy) - (cy - radio);

        float ex = Math.max(qx, 0f);
        float ey = Math.max(qy, 0f);

        float exterior = (float) Math.sqrt(ex * ex + ey * ey);
        float interior = Math.min(Math.max(qx, qy), 0f);

        return exterior + interior - radio;
    }

    private void agregarCirculo(String nombre, Color relleno, Color borde) {

        final int tam = 64;
        final float radio = 30f;
        final float grosor = 3f;

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float dx = x + 0.5f - tam / 2f;
                float dy = y + 0.5f - tam / 2f;

                float d = (float) Math.sqrt(dx * dx + dy * dy) - radio;

                float cobertura = MathUtils.clamp(0.5f - d, 0f, 1f);
                float mezcla = MathUtils.clamp(-d - grosor + 0.5f, 0f, 1f);

                pixmap.setColor(
                    MathUtils.lerp(borde.r, relleno.r, mezcla),
                    MathUtils.lerp(borde.g, relleno.g, mezcla),
                    MathUtils.lerp(borde.b, relleno.b, mezcla),
                    cobertura
                );

                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);

        textura.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();

        juego.skin.add(nombre + "_tex", textura);

        juego.skin.add(
            nombre,
            new TextureRegionDrawable(new TextureRegion(textura)),
            Drawable.class
        );
    }
}
