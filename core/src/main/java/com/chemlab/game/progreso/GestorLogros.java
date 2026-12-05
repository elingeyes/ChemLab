package com.chemlab.game.progreso;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.modelo.Logro;

import static com.chemlab.game.ChemLabGame.*;
import static com.chemlab.game.datos.Logros.LOGROS;

/** Comprobación y progreso de logros (medallas). */
public class GestorLogros {

    private final ChemLabGame juego;

    public GestorLogros(ChemLabGame juego) {
        this.juego = juego;
    }

    public int progresoLogro(String id) {

        switch (id) {
            case "primeros":
            case "experto":
                return juego.estadoProgreso.ctAciertos;
            case "explorador":
                return juego.estadoProgreso.elementosVistos.size();
            case "experimentador":
            case "quimico":
                return juego.estadoProgreso.combosDescubiertos.size();
            case "memoria":
                return juego.estadoProgreso.quizMejor;
            case "equilibrador":
                return juego.estadoProgreso.ctMejorRacha;
            case "maestro":
                return juego.estadoProgreso.nivelDesbloqueado;
            case "equilibrista":
            case "balanceador":
                return juego.estadoProgreso.balAciertos;
            case "maestrobal":
                return juego.estadoProgreso.balNivelDesbloqueado;
            case "reaccionista":
            case "investigador":
                return juego.estadoProgreso.reaccionesDescubiertas.size();
            case "solucionista":
                return juego.estadoProgreso.solAciertos;
            case "maestrosol":
                return juego.estadoProgreso.solNivelDes;
            default:
                return 0;
        }
    }

    /** Entrega los logros que ya se cumplieron. Devuelve el aviso, o null si no hay nuevos. */
    public String comprobarLogros() {

        StringBuilder aviso = new StringBuilder();

        for (Logro l : LOGROS) {

            if (juego.estadoProgreso.logrosGanados.contains(l.id) || progresoLogro(l.id) < l.meta) {
                continue;
            }

            juego.estadoProgreso.logrosGanados.add(l.id);
            juego.estadoProgreso.ganarXp(l.premio);

            if (aviso.length() > 0) aviso.append('\n');

            aviso.append("¡LOGRO: ").append(l.nombre).append("! +").append(l.premio).append(" XP");
        }

        if (aviso.length() == 0) {
            return null;
        }

        juego.estadoProgreso.guardarProgreso();

        return aviso.toString();
    }

    public void revisarLogros() {

        String aviso = comprobarLogros();

        if (aviso != null) {
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);
            juego.drChem.mostrarAviso(aviso);
        }
    }
}
