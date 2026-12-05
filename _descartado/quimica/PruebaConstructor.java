package com.chemlab.game.quimica;

public class PruebaConstructor {

    public static void main(String[] args) {

        ConstructorMolecular constructor = new ConstructorMolecular();

        System.out.println("=== CONSTRUCTOR MOLECULAR ===");

        // Primer experimento
        constructor.seleccionarPrimerElemento("Mg");
        constructor.seleccionarSegundoElemento("Cl");

        System.out.println("Experimento 1: "
            + constructor.construirFormula());

        // Segundo experimento
        constructor.reiniciar();

        constructor.seleccionarPrimerElemento("Ca");
        constructor.seleccionarSegundoElemento("O");

        System.out.println("Experimento 2: "
            + constructor.construirFormula());

        // Tercer experimento
        constructor.reiniciar();

        constructor.seleccionarPrimerElemento("Na");
        constructor.seleccionarSegundoElemento("O");

        System.out.println("Experimento 3: "
            + constructor.construirFormula());
    }
}
