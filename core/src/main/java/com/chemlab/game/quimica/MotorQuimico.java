package com.chemlab.game.quimica;

/** Forma compuestos binarios cruzando valencias. */
public class MotorQuimico {

    public String formarCompuesto(String simboloMetal, String simboloNoMetal) {
        return formarCompuesto(simboloMetal, simboloNoMetal, 0);
    }

    /**
     * @param indiceValencia cuál de las valencias positivas del metal usar
     *                       (Fe tiene +3 y +2, por ejemplo).
     */
    public String formarCompuesto(String simboloMetal, String simboloNoMetal, int indiceValencia) {

        Elemento metal = TablaPeriodica.buscar(simboloMetal);
        Elemento noMetal = TablaPeriodica.buscar(simboloNoMetal);

        if (metal == null || noMetal == null) {
            return "ERROR: elemento desconocido";
        }

        int[] positivas = metal.getValenciasPositivas();
        int negativa = noMetal.getValenciaNegativa();

        if (positivas.length == 0 || negativa == 0) {
            return "ERROR: sin valencias para combinar";
        }

        int a = positivas[Math.floorMod(indiceValencia, positivas.length)];

        // Se cruzan las valencias y se simplifica.
        int g = mcd(a, negativa);

        int subMetal = negativa / g;
        int subNoMetal = a / g;

        return metal.getSimbolo() + (subMetal > 1 ? String.valueOf(subMetal) : "")
            + noMetal.getSimbolo() + (subNoMetal > 1 ? String.valueOf(subNoMetal) : "");
    }

    public static int mcd(int a, int b) {
        return b == 0 ? a : mcd(b, a % b);
    }
}
