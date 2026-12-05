package com.chemlab.game.quimica;

/** Explica de forma simple cómo se forma un compuesto y cómo se llama. */
public class ExplicacionQuimica {

    private final MotorQuimico motor = new MotorQuimico();

    public String explicar(String simboloMetal, String simboloNoMetal) {
        return explicar(simboloMetal, simboloNoMetal, 0);
    }

    public String explicar(String simboloMetal, String simboloNoMetal, int indiceValencia) {

        String formula = motor.formarCompuesto(simboloMetal, simboloNoMetal, indiceValencia);

        if (formula.startsWith("ERROR")) {
            return "Estos elementos no se pueden combinar.";
        }

        Elemento m = TablaPeriodica.buscar(simboloMetal);
        Elemento n = TablaPeriodica.buscar(simboloNoMetal);

        int[] positivas = m.getValenciasPositivas();
        int a = positivas[Math.floorMod(indiceValencia, positivas.length)];
        int b = n.getValenciaNegativa();

        int g = MotorQuimico.mcd(a, b);
        int sm = b / g;
        int sn = a / g;

        return m.getSimbolo() + " tiene carga +" + a + " y " + n.getSimbolo()
            + " tiene carga -" + b + ". Para que las cargas sumen cero se necesitan "
            + sm + " de " + m.getSimbolo() + " y " + sn + " de " + n.getSimbolo()
            + ": +" + (a * sm) + " y -" + (b * sn) + ". Queda " + formula
            + " y se llama " + nombre(m, n, a, positivas.length > 1) + ".";
    }

    /** Nombre del compuesto, por ejemplo "óxido de hierro (III)". */
    public String nombreCompuesto(String simboloMetal, String simboloNoMetal, int valencia) {

        Elemento m = TablaPeriodica.buscar(simboloMetal);
        Elemento n = TablaPeriodica.buscar(simboloNoMetal);

        return nombre(m, n, valencia, m.getValenciasPositivas().length > 1);
    }

    private String nombre(Elemento metal, Elemento noMetal, int valencia, boolean variasValencias) {

        String raiz;

        switch (noMetal.getSimbolo()) {
            case "O":  raiz = "óxido"; break;
            case "H":  raiz = "hidruro"; break;
            case "F":  raiz = "fluoruro"; break;
            case "Cl": raiz = "cloruro"; break;
            case "Br": raiz = "bromuro"; break;
            case "I":  raiz = "yoduro"; break;
            case "At": raiz = "astaturo"; break;
            case "S":  raiz = "sulfuro"; break;
            case "Se": raiz = "seleniuro"; break;
            case "Te": raiz = "telururo"; break;
            case "N":  raiz = "nitruro"; break;
            case "P":  raiz = "fosfuro"; break;
            case "As": raiz = "arseniuro"; break;
            case "Sb": raiz = "antimoniuro"; break;
            case "C":  raiz = "carburo"; break;
            case "Si": raiz = "siliciuro"; break;
            default:   raiz = noMetal.getNombre().toLowerCase() + "uro"; break;
        }

        String resultado = raiz + " de " + metal.getNombre().toLowerCase();

        if (variasValencias) {
            resultado += " (" + romano(valencia) + ")";
        }

        return resultado;
    }

    private String romano(int n) {
        String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII"};
        return n >= 1 && n < r.length ? r[n] : String.valueOf(n);
    }
}
