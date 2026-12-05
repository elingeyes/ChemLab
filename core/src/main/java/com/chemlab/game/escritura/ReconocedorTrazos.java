package com.chemlab.game.escritura;

import java.util.List;

/**
 * Reconocedor de escritura a mano. Vive en "core" como interfaz para que el juego no dependa
 * de Android: la versión de teléfono (ML Kit) está en el módulo android; en PC no hay ninguna
 * y el juego simplemente no muestra el botón de escribir.
 */
public interface ReconocedorTrazos {

    /** Resultado del reconocimiento (puede llegar desde cualquier hilo). */
    interface Respuesta {

        /** Posibles textos leídos, del más probable al menos probable. */
        void listo(List<String> candidatos);

        /** No se pudo leer; el mensaje es para mostrárselo al estudiante. */
        void error(String mensaje);
    }

    /** True si este dispositivo puede reconocer escritura. */
    boolean disponible();

    /** Texto corto con el estado del reconocedor (modelo listo, descargando, error...). */
    default String diagnostico() {
        return "";
    }

    /** Empieza a descargar el modelo si hace falta (solo la primera vez, necesita internet). */
    void prepararModelo();

    /**
     * @param trazos lista de trazos; cada punto es {x, y, tiempoEnMilisegundos} con y hacia abajo
     * @param ancho  ancho del lienzo donde se escribió
     * @param alto   alto del lienzo donde se escribió
     */
    void reconocer(List<List<float[]>> trazos, float ancho, float alto, Respuesta respuesta);
}
