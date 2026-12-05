package com.chemlab.game.datos;

import com.chemlab.game.modelo.Logro;

public final class Logros {
    private Logros() {}

    public static final Logro[] LOGROS = {
        new Logro("primeros", "Primeros pasos", "Acierta tu primer desafío del Constructor.", 1, 5),
        new Logro("explorador", "Explorador", "Descubre 20 elementos en la tabla periódica.", 20, 10),
        new Logro("experimentador", "Experimentador", "Forma 5 compuestos distintos en el laboratorio.", 5, 10),
        new Logro("quimico", "Químico", "Forma 15 compuestos distintos en el laboratorio.", 15, 20),
        new Logro("memoria", "Memoria perfecta", "Responde bien las 10 preguntas de la prueba de símbolos.", 10, 15),
        new Logro("equilibrador", "Equilibrador", "Acierta 5 desafíos seguidos sin usar pistas.", 5, 15),
        new Logro("experto", "Constructor experto", "Acierta 25 desafíos del Constructor.", 25, 20),
        new Logro("maestro", "Maestro de cargas", "Desbloquea el nivel 4 del Constructor.", 4, 15),
        new Logro("equilibrista", "Equilibrista", "Balancea tu primera ecuación.", 1, 5),
        new Logro("balanceador", "Balanceador", "Balancea 10 ecuaciones.", 10, 20),
        new Logro("maestrobal", "Maestro de la balanza", "Desbloquea el nivel 3 del balanceo.", 3, 15),
        new Logro("reaccionista", "Reaccionista", "Descubre 4 reacciones reales.", 4, 10),
        new Logro("investigador", "Investigador", "Descubre las 8 reacciones reales.", 8, 20),
        new Logro("solucionista", "Solucionista", "Prepara 5 soluciones correctamente.", 5, 10),
        new Logro("maestrosol", "Maestro de soluciones", "Desbloquea el nivel 3 de soluciones (diluciones).", 3, 15)
    };

}
