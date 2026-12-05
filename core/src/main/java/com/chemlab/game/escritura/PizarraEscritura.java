package com.chemlab.game.escritura;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.Color;

import com.chemlab.game.ChemLabGame;

import java.util.ArrayList;
import java.util.List;

/**
 * Ventana para escribir con el dedo (o el mouse). Al pulsar COMPROBAR manda los trazos
 * al reconocedor y devuelve los textos que cree haber leído.
 */
public class PizarraEscritura {

    /** Se llama (en el hilo del juego) cuando se logró leer algo. */
    public interface AlTerminar {
        void listo(List<String> candidatos);
    }

    private final ChemLabGame juego;

    private Table fondo;
    private Lienzo lienzo;
    private Label estado;
    private Label diagnostico;

    // Cambia en cada apertura/cierre: así se ignoran respuestas de una ventana ya cerrada.
    private int sesion = 0;
    private boolean leyendo = false;

    // Hubo un fallo técnico (sin internet, sin modelo...). Si pasa, se puede salir a las opciones.
    private boolean huboError = false;
    private Runnable alFallarActual = null;

    public PizarraEscritura(ChemLabGame juego) {
        this.juego = juego;
    }

    /** True si hay un reconocedor y el dispositivo puede usarlo. */
    public boolean disponible() {
        return juego.reconocedor != null && juego.reconocedor.disponible();
    }

    public boolean abierta() {
        return fondo != null && fondo.getStage() != null;
    }

    public void cerrar() {

        sesion++;
        leyendo = false;
        huboError = false;
        alFallarActual = null;

        if (fondo != null) {
            fondo.remove();
        }

        fondo = null;
        lienzo = null;
        estado = null;
        diagnostico = null;
    }

    public void abrir(String titulo, String indicacion, final AlTerminar alTerminar) {
        abrir(titulo, indicacion, alTerminar, null);
    }

    /**
     * @param alFallar se llama si el estudiante cancela después de un fallo técnico del reconocedor
     *                 (por ejemplo sin internet la primera vez). Puede ser null.
     */
    public void abrir(String titulo, String indicacion, final AlTerminar alTerminar, final Runnable alFallar) {

        if (!disponible()) {
            return;
        }

        cerrar();

        alFallarActual = alFallar;

        final int miSesion = sesion;

        // Si el modelo todavía no está en el teléfono, empieza a bajarlo ya.
        juego.reconocedor.prepararModelo();

        float mundoAncho = juego.stage.getViewport().getWorldWidth();
        float mundoAlto = juego.stage.getViewport().getWorldHeight();

        float ancho = Math.min(620f, mundoAncho - 32f);
        float interior = ancho - 44f;
        float altoLienzo = MathUtils.clamp(mundoAlto - 360f, 110f, 220f);

        // Fondo oscuro que bloquea lo que hay detrás.
        fondo = new Table();
        fondo.setFillParent(true);
        fondo.setTouchable(Touchable.enabled);
        fondo.setBackground(juego.skin.newDrawable("pixel", new Color(0f, 0.02f, 0.06f, 0.78f)));

        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(juego.componentesUI.crearLabel(titulo, "titulo", 1.3f)).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(indicacion, "texto"))
            .width(interior).padBottom(10f).row();

        TextureRegion pixel = ((TextureRegionDrawable) juego.skin.getDrawable("pixel")).getRegion();

        lienzo = new Lienzo(pixel);

        tarjeta.add(lienzo).width(interior).height(altoLienzo).padBottom(8f).row();

        estado = juego.componentesUI.crearParrafo("Escribe con el dedo y pulsa COMPROBAR.", "detalle");

        tarjeta.add(estado).width(interior).padBottom(4f).row();

        // Línea de diagnóstico: cuántos trazos se captan y cómo está el modelo de ML Kit.
        diagnostico = juego.componentesUI.crearParrafo("", "detalle");

        tarjeta.add(diagnostico).width(interior).padBottom(8f).row();

        TextButton borrar = juego.componentesUI.crearBoton("BORRAR", "retos");
        TextButton cancelar = juego.componentesUI.crearBoton("CANCELAR", "volver");
        TextButton comprobar = juego.componentesUI.crearBoton("COMPROBAR", "jugar");

        borrar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (lienzo != null && !leyendo) {
                    lienzo.borrar();
                    decir("Escribe con el dedo y pulsa COMPROBAR.");
                }
            }
        });

        cancelar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                boolean falla = huboError;

                cerrar();

                if (falla && alFallar != null) {
                    alFallar.run();
                }
            }
        });

        comprobar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                comprobar(miSesion, alTerminar);
            }
        });

        float boton = (interior - 20f) / 3f;

        Table fila = new Table();

        fila.add(borrar).width(boton).height(46f).padRight(10f);
        fila.add(cancelar).width(boton).height(46f).padRight(10f);
        fila.add(comprobar).width(boton).height(46f);

        tarjeta.add(fila).row();

        fondo.add(tarjeta).width(ancho);

        fondo.getColor().a = 0f;
        fondo.addAction(Actions.fadeIn(0.15f));

        actualizarDiagnostico();

        fondo.addAction(Actions.forever(Actions.sequence(
            Actions.delay(0.4f),
            Actions.run(new Runnable() {
                @Override
                public void run() {
                    actualizarDiagnostico();
                }
            })
        )));

        juego.stage.addActor(fondo);
    }

    private void actualizarDiagnostico() {

        if (diagnostico == null || lienzo == null || juego.reconocedor == null) {
            return;
        }

        diagnostico.setText("Trazos: " + lienzo.numTrazos() + " | Puntos: " + lienzo.numPuntos()
            + " | " + juego.reconocedor.diagnostico());
    }

    private void decir(String texto) {
        if (estado != null) {
            estado.setText(texto);
        }
    }

    private void comprobar(final int miSesion, final AlTerminar alTerminar) {

        if (leyendo || lienzo == null || miSesion != sesion) {
            return;
        }

        if (lienzo.vacio()) {
            decir("Primero escribe algo en el recuadro.");
            return;
        }

        leyendo = true;
        decir("Leyendo tu letra...");

        juego.reconocedor.reconocer(
            lienzo.copiarTrazos(),
            lienzo.getWidth(),
            lienzo.getHeight(),
            new ReconocedorTrazos.Respuesta() {

                @Override
                public void listo(final List<String> candidatos) {

                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {

                            if (miSesion != sesion || !abierta()) {
                                return;
                            }

                            if (candidatos == null || candidatos.isEmpty()) {
                                leyendo = false;
                                decir("No pude leer eso. Intenta escribir más grande y claro.");
                                return;
                            }

                            cerrar();
                            alTerminar.listo(candidatos);
                        }
                    });
                }

                @Override
                public void error(final String mensaje) {

                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {

                            if (miSesion != sesion || !abierta()) {
                                return;
                            }

                            leyendo = false;
                            huboError = true;

                            decir(mensaje + (alFallarActual != null
                                ? "\nSi no funciona, pulsa CANCELAR y usa las opciones."
                                : ""));
                        }
                    });
                }
            }
        );
    }

    /** Recuadro donde se dibuja con el dedo. */
    private static class Lienzo extends Actor {

        private static final float GROSOR = 5f;

        private final TextureRegion pixel;
        private final long inicio = System.currentTimeMillis();
        private final ArrayList<ArrayList<float[]>> trazos = new ArrayList<>();

        private ArrayList<float[]> actual = null;
        private int puntero = -1;

        Lienzo(TextureRegion pixel) {

            this.pixel = pixel;

            setTouchable(Touchable.enabled);

            addListener(new InputListener() {

                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                    if (puntero != -1) {
                        return false;
                    }

                    puntero = pointer;
                    actual = new ArrayList<>();
                    trazos.add(actual);
                    agregar(x, y);

                    return true;
                }

                @Override
                public void touchDragged(InputEvent event, float x, float y, int pointer) {
                    if (pointer == puntero) {
                        agregar(x, y);
                    }
                }

                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    if (pointer == puntero) {
                        agregar(x, y);
                        puntero = -1;
                        actual = null;
                    }
                }
            });
        }

        private void agregar(float x, float y) {

            if (actual == null) {
                return;
            }

            x = MathUtils.clamp(x, 0f, getWidth());
            y = MathUtils.clamp(y, 0f, getHeight());

            if (!actual.isEmpty()) {

                float[] ultimo = actual.get(actual.size() - 1);

                if (Math.abs(ultimo[0] - x) < 1f && Math.abs(ultimo[1] - y) < 1f) {
                    return;
                }
            }

            // Se guarda con "y" hacia abajo (como una imagen), que es lo que espera el reconocedor.
            actual.add(new float[]{x, getHeight() - y, (float) (System.currentTimeMillis() - inicio)});
        }

        boolean vacio() {
            return trazos.isEmpty();
        }

        int numTrazos() {
            return trazos.size();
        }

        int numPuntos() {

            int total = 0;

            for (ArrayList<float[]> t : trazos) {
                total += t.size();
            }

            return total;
        }

        void borrar() {
            trazos.clear();
            actual = null;
            puntero = -1;
        }

        List<List<float[]>> copiarTrazos() {

            List<List<float[]>> copia = new ArrayList<>();

            for (ArrayList<float[]> t : trazos) {
                copia.add(new ArrayList<>(t));
            }

            return copia;
        }

        @Override
        public void draw(Batch batch, float parentAlpha) {

            float guardado = batch.getPackedColor();

            float x0 = getX();
            float y0 = getY();
            float w = getWidth();
            float h = getHeight();

            // Fondo y borde.
            batch.setColor(0.02f, 0.06f, 0.14f, 0.95f * parentAlpha);
            batch.draw(pixel, x0, y0, w, h);

            batch.setColor(0.20f, 0.80f, 1f, 0.9f * parentAlpha);
            batch.draw(pixel, x0, y0, w, 2f);
            batch.draw(pixel, x0, y0 + h - 2f, w, 2f);
            batch.draw(pixel, x0, y0, 2f, h);
            batch.draw(pixel, x0 + w - 2f, y0, 2f, h);

            // Trazos.
            batch.setColor(1f, 1f, 1f, parentAlpha);

            for (ArrayList<float[]> trazo : trazos) {

                for (int i = 0; i < trazo.size(); i++) {

                    float[] p = trazo.get(i);

                    float px = x0 + p[0];
                    float py = y0 + h - p[1];

                    // Punto redondeado (une los segmentos y dibuja los toques sueltos).
                    batch.draw(pixel, px - GROSOR / 2f, py - GROSOR / 2f, GROSOR, GROSOR);

                    if (i > 0) {

                        float[] q = trazo.get(i - 1);

                        float qx = x0 + q[0];
                        float qy = y0 + h - q[1];

                        float dx = px - qx;
                        float dy = py - qy;
                        float largo = (float) Math.sqrt(dx * dx + dy * dy);

                        if (largo > 0.01f) {

                            float grados = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;

                            batch.draw(pixel, qx, qy - GROSOR / 2f, 0f, GROSOR / 2f,
                                largo, GROSOR, 1f, 1f, grados);
                        }
                    }
                }
            }

            batch.setPackedColor(guardado);
        }
    }
}
