package com.chemlab.game.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;

import static com.chemlab.game.ChemLabGame.*;

/** Pantalla del menú principal. */
public class MenuScreen {

    private final ChemLabGame juego;

    public MenuScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final String[] NOMBRES_TEXTO = {"PEQUEÑO", "MEDIANO", "GRANDE"};

    public int consejoActual;

    public void construirMenu() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float anchoPanel = Math.min(570f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = anchoPanel - 48f;

        Table panel = new Table();

        panel.setBackground(juego.skin.getDrawable("panel"));
        panel.pad(24f);

        // TÍTULO
        panel.add(juego.componentesUI.crearLogo(2.8f))
            .padBottom(4f)
            .row();

        panel.add(juego.componentesUI.crearLabel("EXPLORA · EXPERIMENTA · APRENDE", "detalle", 0.85f))
            .padBottom(10f)
            .row();

        panel.add(juego.componentesUI.crearSeparador(interior))
            .padBottom(14f)
            .row();

        // ESTADO DEL JUGADOR
        Table estado = new Table();

        estado.setBackground(juego.skin.getDrawable("tarjeta"));
        estado.pad(12f);

        Table nivel = new Table();

        nivel.setBackground(juego.skin.getDrawable("badge"));
        nivel.pad(10f);
        nivel.add(juego.componentesUI.crearLabel("NIVEL " + juego.estadoProgreso.nivelJugador(), "texto", 1f));

        Table barraInfo = new Table();

        barraInfo.add(juego.componentesUI.crearLabel("EXPERIENCIA", "detalle", 0.8f))
            .left()
            .row();

        barraInfo.add(juego.componentesUI.crearBarraExperiencia())
            .growX()
            .height(16f)
            .padTop(5f)
            .row();

        barraInfo.add(juego.componentesUI.crearLabel(juego.estadoProgreso.textoXp(), "detalle", 0.75f))
            .left()
            .padTop(3f);

        estado.add(nivel).padRight(15f).center();
        estado.add(barraInfo).growX();

        panel.add(estado)
            .width(interior)
            .padBottom(16f)
            .row();

        // BIENVENIDA
        Table bienvenida = juego.componentesUI.crearTarjeta();

        bienvenida.add(juego.componentesUI.crearLabel("¡BIENVENIDO, CIENTÍFICO!", "titulo", 1.15f))
            .row();

        bienvenida.add(juego.componentesUI.crearParrafo(
                "Descubre la química creando tus propios experimentos.",
                "texto"))
            .width(interior - 44f)
            .padTop(10f)
            .row();

        panel.add(bienvenida)
            .width(interior)
            .padBottom(14f)
            .row();

        // DR. CHEM
        Table guia = juego.componentesUI.crearTarjeta();

        Table avatar = new Table();

        avatar.setBackground(juego.skin.getDrawable("avatar"));
        avatar.add(juego.componentesUI.crearLabel("DC", "texto", 1.25f));

        Table mensajeGuia = new Table();

        mensajeGuia.add(juego.componentesUI.crearLabel("DR. CHEM", "titulo", 1f))
            .left()
            .row();

        Label consejo = new Label(juego.bonita(CONSEJOS[consejoActual]), juego.skin, "texto");
        consejo.setWrap(true);

        mensajeGuia.add(consejo)
            .width(interior - 44f - 58f - 12f)
            .left()
            .padTop(5f)
            .row();

        guia.add(avatar).size(58f).padRight(12f);
        guia.add(mensajeGuia).growX();

        panel.add(guia)
            .width(interior)
            .padBottom(18f)
            .row();

        // BOTONES PRINCIPALES
        TextButton jugar = juego.componentesUI.crearBoton("ENTRAR AL LABORATORIO", "jugar");
        TextButton aprender = juego.componentesUI.crearBoton("APRENDER QUÍMICA", "aprender");
        TextButton retos = juego.componentesUI.crearBoton("RETOS Y LOGROS", "retos");

        float anchoBoton = interior - 20f;

        panel.add(jugar).width(anchoBoton).height(58f).padBottom(11f).row();
        panel.add(aprender).width(anchoBoton).height(58f).padBottom(11f).row();
        panel.add(retos).width(anchoBoton).height(58f).row();

        TextButton ayuda = juego.componentesUI.crearBoton("CÓMO SE JUEGA", "volver");
        final TextButton botonTexto = juego.componentesUI.crearBoton("TEXTO: " + NOMBRES_TEXTO[juego.estadoProgreso.tamanoTexto], "volver");

        botonTexto.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.estadoProgreso.tamanoTexto = (juego.estadoProgreso.tamanoTexto + 1) % TAMANOS_TEXTO.length;
                juego.componentesUI.aplicarTamanoTexto();
                juego.estadoProgreso.guardarProgreso();
                // Se reconstruye para que todos los textos tomen el nuevo tamaño.
                juego.reconstruirSinAnimar();
            }
        });

        Table filaAyuda = new Table();

        filaAyuda.add(ayuda).width(anchoBoton / 2f - 4f).height(44f).padRight(8f);
        filaAyuda.add(botonTexto).width(anchoBoton / 2f - 4f).height(44f);

        panel.add(filaAyuda).width(anchoBoton).padTop(11f).row();

        // Los botones de SONIDO y SENSORES se quitaron del menú: ambos quedan siempre activos.

        // Reiniciar el progreso: hay que tocar dos veces para confirmar.
        final TextButton reiniciar = juego.componentesUI.crearBoton("REINICIAR PROGRESO", "volver");

        reiniciar.addListener(new ChangeListener() {

            private boolean confirmar = false;

            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (!confirmar) {

                    confirmar = true;
                    reiniciar.setText("¿SEGURO? TOCA OTRA VEZ");

                    // Si no confirma en 3 segundos, vuelve a la normalidad.
                    reiniciar.addAction(Actions.sequence(
                        Actions.delay(3f),
                        Actions.run(new Runnable() {
                            @Override
                            public void run() {
                                confirmar = false;
                                reiniciar.setText("REINICIAR PROGRESO");
                            }
                        })
                    ));

                    return;
                }

                juego.estadoProgreso.reiniciarProgreso();
            }
        });

        panel.add(reiniciar).width(anchoBoton).height(40f).padTop(8f).row();

        // Salir del juego (guarda el progreso antes de cerrar).
        TextButton salir = juego.componentesUI.crearBoton("SALIR DEL JUEGO", "retos");

        salir.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.estadoProgreso.guardarProgreso();
                Gdx.app.exit();
            }
        });

        panel.add(salir).width(anchoBoton).height(44f).padTop(8f).row();

        panel.add(juego.componentesUI.crearSeparador(interior))
            .padTop(17f)
            .row();

        panel.add(juego.componentesUI.crearLabel("LABORATORIO EDUCATIVO · CHEMLAB", "detalle", 0.75f))
            .padTop(9f)
            .row();

        juego.componentesUI.colocarCentrado(panel, anchoPanel);

        // NAVEGACIÓN
        jugar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.LABORATORIO);
            }
        });

        aprender.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.APRENDER);
            }
        });

        retos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.RETOS);
            }
        });

        ayuda.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.AYUDA);
            }
        });
    }
}
