package com.chemlab.game.quimica;

public class ConstructorMolecular {

    private final TablaPeriodica tabla;
    private final MotorQuimico motor;

    private Elemento elemento1;
    private Elemento elemento2;

    public ConstructorMolecular() {
        tabla = new TablaPeriodica();
        motor = new MotorQuimico();
    }

    // Seleccionar el primer elemento
    public boolean seleccionarPrimerElemento(String simbolo) {

        elemento1 = tabla.buscarPorSimbolo(simbolo);

        return elemento1 != null;
    }

    // Seleccionar el segundo elemento
    public boolean seleccionarSegundoElemento(String simbolo) {

        elemento2 = tabla.buscarPorSimbolo(simbolo);

        return elemento2 != null;
    }

    // Construir la fórmula molecular
    public String construirFormula() {

        if (elemento1 == null || elemento2 == null) {
            return "Selecciona dos elementos";
        }

        return motor.formarCompuesto(
            elemento1.getSimbolo(),
            elemento2.getSimbolo()
        );
    }

    public Elemento getElemento1() {
        return elemento1;
    }

    public Elemento getElemento2() {
        return elemento2;
    }

    public void reiniciar() {
        elemento1 = null;
        elemento2 = null;
    }
}
