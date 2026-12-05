package com.chemlab.game.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.modelo.Logro;
import com.chemlab.game.quimica.DesafioFormula;

import static com.chemlab.game.ChemLabGame.*;
import static com.chemlab.game.datos.Logros.LOGROS;

/** Sala de retos y logros. */
public class RetosScreen {

    private final ChemLabGame juego;

    public RetosScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    public void construirRetos() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        // Si ya cumplió algún logro antes de esta pantalla, se entrega ahora.
        String avisoNuevo = juego.gestorLogros.comprobarLogros();

        float ancho = Math.min(600f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(juego.componentesUI.crearLabel("SALA DE RETOS", "titulo", 1.8f)).padBottom(6f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(
                "Logros: " + juego.estadoProgreso.logrosGanados.size() + " / " + LOGROS.length
                    + "   ·   Nivel de científico: " + juego.estadoProgreso.nivelJugador(),
                "detalle"))
            .width(interior).padBottom(12f).row();

        // Datos del jugador.
        Table datos = juego.componentesUI.crearTarjeta();
        datos.pad(14f);

        datos.add(juego.componentesUI.crearLabel("TUS DATOS", "titulo", 1f)).padBottom(6f).row();

        datos.add(juego.componentesUI.crearParrafo(
                "Elementos descubiertos: " + juego.estadoProgreso.elementosVistos.size() + " / 118\n"
                    + "Compuestos formados: " + juego.estadoProgreso.combosDescubiertos.size() + "\n"
                    + "Desafíos acertados: " + juego.estadoProgreso.ctAciertos + "\n"
                    + "Mejor racha sin pistas: " + juego.estadoProgreso.ctMejorRacha + "\n"
                    + "Nivel del Constructor: " + juego.estadoProgreso.nivelDesbloqueado + " / " + DesafioFormula.NIVELES,
                "texto"))
            .width(interior - 28f);

        tarjeta.add(datos).width(interior).padBottom(14f).row();

        // Una fila por logro.
        for (Logro l : LOGROS) {

            boolean ganado = juego.estadoProgreso.logrosGanados.contains(l.id);
            int progreso = Math.min(juego.gestorLogros.progresoLogro(l.id), l.meta);

            Table fila = juego.componentesUI.crearTarjeta();
            fila.pad(12f);

            Table medalla = new Table();

            medalla.setBackground(juego.skin.getDrawable(ganado ? "badge" : "tarjeta"));
            medalla.add(juego.componentesUI.crearLabel(
                ganado ? "LISTO" : progreso + " / " + l.meta,
                ganado ? "titulo" : "detalle",
                0.9f)).pad(6f);

            Table textos = new Table();

            textos.add(juego.componentesUI.crearLabel(l.nombre, ganado ? "titulo" : "texto", 1.05f)).left().row();

            Label descripcion = juego.componentesUI.crearParrafo(l.desc, "detalle");
            descripcion.setAlignment(Align.left);

            textos.add(descripcion).width(interior - 114f).left().padTop(2f).row();

            textos.add(juego.componentesUI.crearLabel(
                ganado ? "COMPLETADO  (+" + l.premio + " XP)" : "Premio: +" + l.premio + " XP",
                ganado ? "titulo" : "detalle",
                0.8f)).left().padTop(3f);

            fila.add(medalla).width(74f).height(46f).padRight(12f).top();
            fila.add(textos).growX().left();

            tarjeta.add(fila).width(interior).padBottom(8f).row();
        }

        juego.componentesUI.agregarVolver(tarjeta, interior, 52f);

        juego.componentesUI.colocarCentrado(tarjeta, ancho);

        if (avisoNuevo != null) {
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);
            juego.drChem.mostrarAviso(avisoNuevo);
        }
    }
}
