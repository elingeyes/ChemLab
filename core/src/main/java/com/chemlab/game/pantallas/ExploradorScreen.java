package com.chemlab.game.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.quimica.TablaPeriodica;

import static com.chemlab.game.ChemLabGame.*;

/** Capítulo 1: explorador de elementos y ficha del elemento. */
public class ExploradorScreen {

    private final ChemLabGame juego;

    public ExploradorScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    private Table fichaActual;

    /** Scroll vertical sencillo para un panel. */
    private ScrollPane crearScroll(Table contenido) {

        ScrollPane scroll = new ScrollPane(contenido, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        return scroll;
    }

    /** Botón de capítulo: el texto largo se parte en varias líneas si no cabe. */
    private TextButton botonCapitulo(String texto, String estilo, ChangeListener accion) {

        TextButton boton = juego.componentesUI.crearBoton(texto, estilo);

        boton.getLabel().setWrap(true);
        boton.getLabel().setAlignment(Align.center);
        boton.getLabelCell().growX().pad(0f, 8f, 0f, 8f);

        boton.addListener(accion);

        return boton;
    }

    /** Objetivo y botones de capítulos (prueba, capítulos 2 y 3, volver). */
    private void agregarPanelCapitulos(Table destino, float anchoInterior) {

        float alto = anchoInterior < 420f ? 70f : 55f;

        destino.add(
            juego.componentesUI.crearParrafo(
                "OBJETIVO: Aprende los símbolos, números atómicos "
                    + "y valencias para construir compuestos químicos.",
                "texto"
            )
        ).width(anchoInterior).padBottom(12f).row();

        destino.add(botonCapitulo("COMENZAR PRUEBA DE ELEMENTOS", "jugar", new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.pruebaScreen.iniciarPrueba();
            }
        })).width(anchoInterior).height(alto).padBottom(10f).row();

        destino.add(botonCapitulo("CAPÍTULO 2: CONSTRUCTOR MOLECULAR", "aprender", new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.CONSTRUCTOR);
            }
        })).width(anchoInterior).height(alto).padBottom(10f).row();

        destino.add(botonCapitulo("CAPÍTULO 3: BALANCEO DE ECUACIONES", "retos", new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.BALANCEO);
            }
        })).width(anchoInterior).height(alto).padBottom(10f).row();

        juego.componentesUI.agregarVolver(destino, anchoInterior, 50f);

        // agregarVolver no cierra la fila: así lo que se agregue después queda debajo.
        destino.row();
    }

    public void construirAprendizaje() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

        // Pantalla ancha: los botones van en un panel al lado de la tabla.
        // Pantalla alta (teléfono vertical): los botones suben, antes de la tabla.
        // En los dos casos no hace falta bajar hasta el final para llegar a ellos.
        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float anchoLateral = horizontal ? Math.min(300f, anchoMundo * 0.30f) : 0f;

        float ancho = horizontal
            ? Math.min(1100f, anchoMundo - anchoLateral - 44f)
            : Math.min(650f, anchoMundo - 32f);

        float interior = ancho - 44f;

        TablaPeriodica tablaPeriodica = new TablaPeriodica();

        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(
            juego.componentesUI.crearLabel("EL GRAN LABORATORIO", "titulo", 1.8f)
        ).padBottom(8f).row();

        // Teléfono vertical: objetivo y botones arriba, antes de la tabla.
        if (!horizontal) {
            agregarPanelCapitulos(tarjeta, interior);
            tarjeta.add().height(10f).row();
        }

        tarjeta.add(
            juego.componentesUI.crearParrafo(
                "CAPITULO 1: EXPLORADOR DE ELEMENTOS\n\n"
                    + "Dr. Chem: ¡Aprendiz! Un accidente ha dispersado "
                    + "los conocimientos del Gran Laboratorio. "
                    + "Debemos recuperar los secretos de los elementos.",
                "texto"
            )
        ).width(interior).padBottom(15f).row();

        tarjeta.add(
            juego.componentesUI.crearLabel("TABLA PERIODICA", "titulo", 1.4f)
        ).padBottom(10f).row();

        tarjeta.add(
            juego.componentesUI.crearParrafo(
                "Toca un elemento para ver su ficha.",
                "detalle"
            )
        ).width(interior).padBottom(10f).row();

        // MOSTRAR LOS 118 ELEMENTOS (el color indica la categoría)
        tarjeta.add(
            juego.componentesUI.crearParrafo(
                "Azul: metales · Verde: no metales y halógenos · "
                    + "Naranja: metaloides · Morado: gases nobles",
                "detalle"
            )
        ).width(interior).padBottom(10f).row();

        Table tabla = new Table();
        tabla.top();

        int columnas = Math.max(3, (int) (interior / 92f));
        int columna = 0;

        for (final Elemento elemento : tablaPeriodica.getElementos()) {

            String estilo;

            switch (elemento.getCategoria()) {
                case NO_METAL:
                case HALOGENO:
                    estilo = "aprender";
                    break;
                case METALOIDE:
                    estilo = "retos";
                    break;
                case GAS_NOBLE:
                    estilo = "volver";
                    break;
                default:
                    estilo = "jugar";
                    break;
            }

            TextButton boton = juego.componentesUI.crearBoton(
                elemento.getSimbolo() + "\n" + elemento.getNumeroAtomico(),
                estilo
            );

            boton.getLabel().setFontScale(1.0f * juego.componentesUI.escalaFuente());

            boton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    mostrarFichaElemento(elemento);
                }
            });

            tabla.add(boton)
                .width(84f)
                .height(58f)
                .pad(4f);

            columna++;

            if (columna == columnas) {
                tabla.row();
                columna = 0;
            }
        }

        tarjeta.add(tabla).row();

        if (!horizontal) {
            // Teléfono vertical: un solo panel centrado con scroll.
            juego.componentesUI.colocarCentrado(tarjeta, ancho);
            return;
        }

        // Pantalla ancha: la tabla a la izquierda y los botones fijos a la derecha.
        Table lateral = juego.componentesUI.crearTarjeta();

        agregarPanelCapitulos(lateral, anchoLateral - 44f);

        ScrollPane scrollTabla = crearScroll(tarjeta);
        ScrollPane scrollLateral = crearScroll(lateral);

        Table raiz = new Table();

        raiz.setFillParent(true);
        raiz.center();

        raiz.add(scrollTabla).width(ancho).maxHeight(altoMundo - 24f).top();
        raiz.add(scrollLateral).width(anchoLateral).maxHeight(altoMundo - 24f).top().padLeft(12f);

        juego.stage.addActor(raiz);

        // stage.clear() quita el foco del scroll: sin esto la rueda del mouse no funciona.
        juego.stage.setScrollFocus(scrollTabla);

        if (juego.componentesUI.animarTransiciones) {
            raiz.getColor().a = 0f;
            raiz.addAction(Actions.fadeIn(0.3f));
        }
    }

    public boolean fichaAbierta() {
        return fichaActual != null && fichaActual.getStage() != null;
    }

    public void cerrarFicha() {

        if (fichaActual != null) {
            fichaActual.remove();
            fichaActual = null;
        }
    }

    private String descripcionCategoria(Elemento e) {

        switch (e.getCategoria()) {

            case GAS_NOBLE:
                return "Los gases nobles casi no reaccionan: su capa de electrones está completa.";

            case METALOIDE:
                return "Los metaloides tienen propiedades intermedias entre metales y no metales.";

            case NO_METAL:
            case HALOGENO:
                return "Los no metales captan electrones y forman iones negativos.";

            default:
                return "Los metales ceden electrones y forman iones positivos.";
        }
    }

    private void mostrarFichaElemento(Elemento e) {

        cerrarFicha();

        boolean nuevo = juego.estadoProgreso.elementosVistos.add(e.getSimbolo());

        if (nuevo) {
            juego.estadoProgreso.ganarXp(1);
        }

        float ancho = Math.min(420f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        // Fondo oscuro que cubre la pantalla; al tocarlo se cierra la ventana.
        final Table fondo = new Table();

        fondo.setFillParent(true);
        fondo.setTouchable(Touchable.enabled);
        fondo.setBackground(juego.skin.newDrawable("pixel", new Color(0f, 0.02f, 0.06f, 0.72f)));

        fondo.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                if (event.getTarget() == fondo) {
                    cerrarFicha();
                    return true;
                }

                return false;
            }
        });

        Table tarjeta = juego.componentesUI.crearTarjeta();

        // Casilla del elemento, como en la tabla periódica real.
        Table casilla = new Table();

        casilla.setBackground(juego.skin.getDrawable("badge"));
        casilla.pad(10f);

        casilla.add(juego.componentesUI.crearLabel(String.valueOf(e.getNumeroAtomico()), "detalle", 0.9f))
            .left().row();
        casilla.add(juego.componentesUI.crearLabel(e.getSimbolo(), "titulo", 3f)).row();
        casilla.add(juego.componentesUI.crearLabel(e.getNombre(), "texto", 1.1f));

        tarjeta.add(casilla).width(150f).padBottom(14f).row();

        tarjeta.add(juego.componentesUI.crearParrafo("TIPO: " + e.getCategoria().getNombre(), "texto"))
            .width(interior).padBottom(6f).row();

        tarjeta.add(juego.componentesUI.crearParrafo("VALENCIA: " + e.getValencia(), "texto"))
            .width(interior).padBottom(10f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(descripcionCategoria(e), "detalle"))
            .width(interior).padBottom(10f).row();

        if (nuevo) {
            tarjeta.add(juego.componentesUI.crearLabel("¡Nuevo elemento descubierto! +1 XP", "titulo", 0.95f))
                .padBottom(10f).row();
        }

        TextButton cerrar = juego.componentesUI.crearBoton("CERRAR", "volver");

        cerrar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarFicha();
            }
        });

        tarjeta.add(cerrar).width(interior).height(48f);

        fondo.add(tarjeta).width(ancho);

        fondo.getColor().a = 0f;
        fondo.addAction(Actions.fadeIn(0.15f));

        juego.stage.addActor(fondo);

        fichaActual = fondo;

        if (nuevo) {
            juego.gestorLogros.revisarLogros();
        }
    }
}
