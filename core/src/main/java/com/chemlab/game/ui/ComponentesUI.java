package com.chemlab.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;

import java.util.List;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;

import static com.chemlab.game.ChemLabGame.*;

/** Componentes de interfaz reutilizables (botones, labels, tarjetas, listas), animación de entrada y barra de XP. */
public class ComponentesUI {

    private final ChemLabGame juego;

    public ComponentesUI(ChemLabGame juego) {
        this.juego = juego;
    }

    public boolean animarTransiciones = true;

    /**
     * Escala base de la fuente (ya ajustada a la pantalla y al tamaño de texto elegido).
     * Label.setFontScale REEMPLAZA la escala de la fuente, no la multiplica,
     * así que todo setFontScale debe multiplicarse por este valor.
     */
    public float escalaFuente() {
        return juego.fuente.getData().scaleX;
    }

    /** Cambia el tamaño de todas las letras según la opción elegida (pequeño/mediano/grande). */
    public void aplicarTamanoTexto() {
        float escala = juego.escalaBaseFuente * TAMANOS_TEXTO[juego.estadoProgreso.tamanoTexto];
        juego.fuente.getData().setScale(escala, escala);
    }

    private void centrarOrigen(Actor actor) {
        actor.setOrigin(actor.getWidth() / 2f, actor.getHeight() / 2f);
    }

    public TextButton crearBoton(String texto, String estilo) {

        final TextButton boton = new TextButton(texto, juego.skin, estilo);

        boton.getLabel().setFontScale(1.08f * escalaFuente());

        boton.setTransform(true);

        boton.addListener(new InputListener() {

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {

                if (pointer == -1) {
                    centrarOrigen(boton);
                    boton.addAction(Actions.scaleTo(1.04f, 1.04f, 0.12f, Interpolation.smooth));
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {

                if (pointer == -1) {
                    centrarOrigen(boton);
                    boton.addAction(Actions.scaleTo(1f, 1f, 0.12f, Interpolation.smooth));
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndClic);

                centrarOrigen(boton);

                // Si el cursor sigue encima, vuelve al tamaño de hover y no a 1.
                float escalaFinal = boton.isOver() ? 1.04f : 1f;

                boton.clearActions();

                boton.addAction(Actions.sequence(
                    Actions.scaleTo(0.96f, 0.96f, 0.06f),
                    Actions.scaleTo(escalaFinal, escalaFinal, 0.10f)
                ));

                return false;
            }
        });

        return boton;
    }

    public Label crearLabel(String texto, String estilo, float escala) {

        Label label = new Label(texto, juego.skin, estilo);

        label.setFontScale(escala * escalaFuente());

        return label;
    }

    /** Logo "CHEM" en blanco y "LAB" en cian. */
    public Table crearLogo(float escala) {

        Table logo = new Table();

        logo.add(crearLabel("CHEM", "texto", escala));
        logo.add(crearLabel("LAB", "titulo", escala));

        return logo;
    }

    /** Línea fina que se desvanece hacia los extremos. */
    public Table crearSeparador(float ancho) {

        float[] opacidad = {0.08f, 0.35f, 0.85f, 0.35f, 0.08f};

        Table linea = new Table();

        for (float alfa : opacidad) {

            Image tramo = new Image(juego.skin.newDrawable("pixel", new Color(0.20f, 0.80f, 1f, alfa)));

            linea.add(tramo).width(ancho / opacidad.length).height(2f);
        }

        return linea;
    }

    public Label crearParrafo(String texto, String estilo) {

        Label label = new Label(texto, juego.skin, estilo);

        label.setWrap(true);
        label.setAlignment(Align.center);

        return label;
    }

    /** Párrafo con tamaño propio (escala relativa al tamaño de texto elegido). */
    public Label crearParrafo(String texto, String estilo, float escala) {

        Label label = crearParrafo(texto, estilo);

        label.setFontScale(escala * escalaFuente());

        return label;
    }

    /** Pone un texto de resultado dentro de un recuadro destacado (fondo oscuro y borde cian). */
    public Table crearCajaResultado(Label label, float ancho) {

        Table caja = new Table();

        caja.setBackground(juego.skin.getDrawable("badge"));
        caja.pad(12f);
        caja.add(label).width(ancho - 24f);

        return caja;
    }

    /** Título de la franja inferior (cambia entre "RESULTADO", "PISTA", etc.). */
    public Label labTituloFranja;

    /** Franja de resultado (resultado grande + explicación) debajo de la escena 3D. */
    public void agregarFranjaResultado(Label resultado, Label detalle,
                                       boolean horizontal, float panelAncho, float panelAlto) {

        agregarFranjaInferior("RESULTADO", new Label[] {resultado, detalle},
            horizontal, panelAncho, panelAlto, 0.21f, 0.17f);
    }

    /**
     * Franja con textos importantes justo DEBAJO de la escena 3D.
     * En pantalla ancha queda a la izquierda del panel; en pantalla alta, encima del panel.
     * Reserva ese espacio para que la escena 3D no quede tapada.
     */
    public void agregarFranjaInferior(String titulo, Label[] textos,
                                      boolean horizontal, float panelAncho, float panelAlto,
                                      float fraccionAncha, float fraccionAlta) {

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

        float franjaAncho = horizontal ? anchoMundo - panelAncho - 32f : anchoMundo - 16f;
        float franjaAlto = altoMundo * (horizontal ? fraccionAncha : fraccionAlta);
        float base = horizontal ? 8f : panelAlto + 16f;

        Table contenido = new Table();

        contenido.pad(12f);

        labTituloFranja = crearLabel(titulo, "titulo", 0.9f);

        contenido.add(labTituloFranja).padBottom(4f).row();

        for (Label texto : textos) {

            texto.setAlignment(Align.center);

            contenido.add(texto).width(franjaAncho - 24f).padBottom(6f).row();
        }

        ScrollPane.ScrollPaneStyle estilo = new ScrollPane.ScrollPaneStyle();
        estilo.background = juego.skin.getDrawable("badge");

        ScrollPane scroll = new ScrollPane(contenido, estilo);

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);
        raiz.bottom().left();
        raiz.add(scroll).width(franjaAncho).height(franjaAlto).padLeft(8f).padBottom(base);

        juego.stage.addActor(raiz);

        juego.reservaAbajo = base + franjaAlto + 8f;
    }

    public Table crearTarjeta() {

        Table tarjeta = new Table();

        tarjeta.setBackground(juego.skin.getDrawable("tarjeta"));
        tarjeta.pad(22f);

        return tarjeta;
    }

    /** Lista con viñetas alineada a la izquierda. */
    public Table crearLista(String[] items, float ancho) {

        Table lista = new Table();

        for (String item : items) {

            lista.add(crearLabel("»", "titulo", 1.1f))
                .top()
                .padRight(10f);

            Label texto = new Label(item, juego.skin, "texto");
            texto.setWrap(true);

            lista.add(texto)
                .width(ancho - 34f)
                .left()
                .padBottom(9f)
                .row();
        }

        return lista;
    }

    public void agregarVolver(Table tabla, float ancho, float alto) {

        TextButton volver = crearBoton("VOLVER AL MENÚ", "volver");

        tabla.add(volver)
            .width(ancho)
            .height(alto);

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.MENU);
            }
        });
    }

    /**
     * El actor ya debe tener su layout calculado (tamaño real),
     * si no el origen quedaría en la esquina.
     */
    private void animarEntrada(Group actor) {

        if (!animarTransiciones) {
            return;
        }

        actor.setTransform(true);

        centrarOrigen(actor);

        actor.getColor().a = 0f;
        actor.setScale(0.94f);

        actor.addAction(Actions.parallel(
            Actions.fadeIn(0.40f, Interpolation.fade),
            Actions.scaleTo(1f, 1f, 0.40f, Interpolation.pow3Out)
        ));
    }

    /**
     * Coloca un contenido centrado dentro de un ScrollPane,
     * para que nunca se corte en pantallas bajas.
     */
    public void colocarCentrado(Table contenido, float ancho) {

        ScrollPane scroll = new ScrollPane(contenido, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table pantalla = new Table();

        pantalla.setFillParent(true);
        pantalla.center();

        pantalla.add(scroll)
            .width(ancho)
            .maxHeight(juego.stage.getViewport().getWorldHeight() - 24f);

        juego.stage.addActor(pantalla);

        // stage.clear() quita el foco del scroll: sin esto la rueda del mouse no funciona.
        juego.stage.setScrollFocus(scroll);

        // Calcula el layout para conocer los tamaños reales antes de animar.
        pantalla.validate();
        scroll.validate();
        contenido.validate();

        animarEntrada(contenido);
    }

    // SELECTOR EN LISTA (ventana con todas las opciones)

    /** Se llama con la posición de la opción que el estudiante tocó. */
    public interface AlElegir {
        void elegir(int indice);
    }

    private Table selectorActual;

    private Actor focoScrollPrevio;

    public boolean selectorAbierto() {
        return selectorActual != null && selectorActual.getStage() != null;
    }

    public void cerrarSelector() {

        if (selectorActual != null) {
            selectorActual.remove();
            selectorActual = null;
        }

        // Devuelve la rueda del mouse al panel que la tenía antes de abrir la lista.
        if (focoScrollPrevio != null && focoScrollPrevio.getStage() != null) {
            juego.stage.setScrollFocus(focoScrollPrevio);
        }

        focoScrollPrevio = null;
    }

    /**
     * Abre una ventana con una lista desplazable de opciones.
     * La opción actual se resalta y la lista se abre ya posicionada sobre ella.
     * Tocar el fondo oscuro, CERRAR, ESC o Atrás cierra sin cambiar nada.
     */
    public void abrirSelector(String titulo, List<String> opciones, int seleccionado, final AlElegir alElegir) {

        cerrarSelector();

        focoScrollPrevio = juego.stage.getScrollFocus();

        float mundoAncho = juego.stage.getViewport().getWorldWidth();
        float mundoAlto = juego.stage.getViewport().getWorldHeight();

        float ancho = Math.min(420f, mundoAncho - 32f);
        float interior = ancho - 44f;

        // Fondo oscuro que cubre la pantalla y bloquea lo que hay detrás.
        final Table fondo = new Table();

        fondo.setFillParent(true);
        fondo.setTouchable(Touchable.enabled);
        fondo.setBackground(juego.skin.newDrawable("pixel", new Color(0f, 0.02f, 0.06f, 0.72f)));

        fondo.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                if (event.getTarget() == fondo) {
                    cerrarSelector();
                    return true;
                }

                return false;
            }
        });

        Table tarjeta = crearTarjeta();

        tarjeta.add(crearLabel(titulo, "titulo", 1.3f)).padBottom(10f).row();

        Table lista = new Table();

        for (int i = 0; i < opciones.size(); i++) {

            final int indice = i;

            TextButton opcion = crearBoton(opciones.get(i), i == seleccionado ? "jugar" : "volver");

            opcion.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    cerrarSelector();
                    alElegir.elegir(indice);
                }
            });

            lista.add(opcion).width(interior).height(42f).padBottom(5f).row();
        }

        ScrollPane scroll = new ScrollPane(lista, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        float alto = Math.max(120f, Math.min(440f, mundoAlto - 190f));

        tarjeta.add(scroll).width(interior).height(alto).padBottom(10f).row();

        TextButton cerrar = crearBoton("CERRAR", "volver");

        cerrar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarSelector();
            }
        });

        tarjeta.add(cerrar).width(interior).height(46f);

        fondo.add(tarjeta).width(ancho);

        fondo.getColor().a = 0f;
        fondo.addAction(Actions.fadeIn(0.15f));

        juego.stage.addActor(fondo);
        juego.stage.setScrollFocus(scroll);

        selectorActual = fondo;

        // Con el layout calculado, deja a la vista la opción actual.
        fondo.validate();
        scroll.validate();
        lista.validate();

        if (seleccionado >= 0 && seleccionado < opciones.size()) {

            Actor actual = lista.getChildren().get(seleccionado);

            scroll.scrollTo(0f, actual.getY(), actual.getWidth(), actual.getHeight(), false, true);
            scroll.updateVisualScroll();
        }
    }

    public ProgressBar crearBarraExperiencia() {

        ProgressBar.ProgressBarStyle estilo = new ProgressBar.ProgressBarStyle();

        estilo.background = juego.skin.getDrawable("barraFondo");
        estilo.knobBefore = juego.skin.getDrawable("barraProgreso");

        ProgressBar barra = new ProgressBar(0f, 100f, 1f, false, estilo);

        barra.setAnimateDuration(0.5f);
        barra.setValue(juego.estadoProgreso.experiencia % 100);

        return barra;
    }
}
