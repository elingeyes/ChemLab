package com.chemlab.game.quimica;

public class Compuesto {

    private String formula;
    private String nombre;
    private String tipo;

    public Compuesto(String formula, String nombre, String tipo) {
        this.formula = formula;
        this.nombre = nombre;
        this.tipo = tipo;
    }

    public String getFormula() {
        return formula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }
}
