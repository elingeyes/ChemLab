package com.chemlab.game.quimica;

public class PruebaQuimica {

    public static void main(String[] args) {

        MotorQuimico motor = new MotorQuimico();

        System.out.println("=== PRUEBA DEL MOTOR QUÍMICO ===");

        System.out.println("Magnesio + Cloro: "
            + motor.formarCompuesto("Mg", "Cl"));

        System.out.println("Sodio + Oxígeno: "
            + motor.formarCompuesto("Na", "O"));

        System.out.println("Calcio + Oxígeno: "
            + motor.formarCompuesto("Ca", "O"));

        System.out.println("Hierro + Oxígeno: "
            + motor.formarCompuesto("Fe", "O"));
    }
}
