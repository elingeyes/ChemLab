package com.chemlab.game.quimica;

import com.badlogic.gdx.utils.Array;

public class AprendizajeQuimico {

    private final Array<String> niveles;
    private int nivelActual;

    public AprendizajeQuimico() {

        niveles = new Array<>();

        niveles.add("Nivel 1: Explorador de elementos");
        niveles.add("Nivel 2: Constructor molecular");
        niveles.add("Nivel 3: Equilibrio atómico");
        niveles.add("Nivel 4: Laboratorio de soluciones");
        niveles.add("Nivel 5: Reacciones químicas");
        niveles.add("Nivel 6: Científico maestro");

        nivelActual = 0;
    }

    public String getNivelActual() {
        return niveles.get(nivelActual);
    }

    public int getNumeroNivel() {
        return nivelActual + 1;
    }

    public int getTotalNiveles() {
        return niveles.size;
    }

    public Array<String> getNiveles() {
        return niveles;
    }

    public boolean avanzarNivel() {

        if (nivelActual < niveles.size - 1) {
            nivelActual++;
            return true;
        }

        return false;
    }

    public void reiniciar() {
        nivelActual = 0;
    }
}
