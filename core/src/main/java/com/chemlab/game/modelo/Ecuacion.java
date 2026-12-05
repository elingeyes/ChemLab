package com.chemlab.game.modelo;

public class Ecuacion {
    public final int reactivos;
    public final int[] solucion;
    public final String[] formulas;

    public Ecuacion(int reactivos, int[] solucion, String... formulas) {
        this.reactivos = reactivos;
        this.solucion = solucion;
        this.formulas = formulas;
    }
}
