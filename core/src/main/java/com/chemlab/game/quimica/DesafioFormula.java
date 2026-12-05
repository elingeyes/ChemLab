package com.chemlab.game.quimica;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Un desafío del Constructor molecular: el estudiante debe elegir los subíndices
 * correctos para un compuesto. Detecta qué error cometió y da ayuda según el intento.
 */
public class DesafioFormula {

    /** Resultado de comprobar la respuesta del estudiante. */
    public static class Resultado {
        public final boolean correcto;
        public final boolean solucionMostrada;
        public final String mensaje;

        public Resultado(boolean correcto, boolean solucionMostrada, String mensaje) {
            this.correcto = correcto;
            this.solucionMostrada = solucionMostrada;
            this.mensaje = mensaje;
        }
    }

    private static final String[] METALES = {
        "Li", "Na", "K", "Mg", "Ca", "Ba", "Al", "Zn", "Ag", "Fe", "Cu", "Sn", "Pb"
    };

    private static final String[] NO_METALES = {
        "F", "Cl", "Br", "I", "O", "S", "N", "P"
    };

    private static final Random AZAR = new Random();
    private static final ExplicacionQuimica EXPLICACION = new ExplicacionQuimica();

    private final Elemento metal;
    private final Elemento noMetal;
    private final int valenciaMetal;
    private final int valenciaNoMetal;
    private final int subMetal;
    private final int subNoMetal;
    private final int nivel;

    private DesafioFormula(Elemento metal, int valenciaMetal, Elemento noMetal, int valenciaNoMetal) {

        this.metal = metal;
        this.noMetal = noMetal;
        this.valenciaMetal = valenciaMetal;
        this.valenciaNoMetal = valenciaNoMetal;

        // Se cruzan las valencias y se simplifica.
        int g = MotorQuimico.mcd(valenciaMetal, valenciaNoMetal);

        this.subMetal = valenciaNoMetal / g;
        this.subNoMetal = valenciaMetal / g;
        this.nivel = nivelDe(metal, valenciaMetal, valenciaNoMetal);
    }

    /** Cantidad de niveles de dificultad. */
    public static final int NIVELES = 4;

    /**
     * Nivel 1: cargas 1 y 1 (NaCl).
     * Nivel 2: cargas de 1 y 2 (MgCl2, Na2O).
     * Nivel 3: aparece una carga de 3 (Al2O3, AlCl3).
     * Nivel 4: hay que simplificar (MgO) o el metal tiene dos cargas (FeO, Fe2O3).
     */
    private static int nivelDe(Elemento metal, int a, int b) {

        if (metal.getValenciasPositivas().length > 1) return 4;
        if (a == b && a >= 2) return 4;
        if (a == 1 && b == 1) return 1;
        if (Math.max(a, b) <= 2) return 2;

        return 3;
    }

    /** Un desafío al azar del nivel indicado (1 a 4). */
    public static DesafioFormula aleatorio(int nivel) {

        List<DesafioFormula> candidatos = new ArrayList<>();

        for (String sm : METALES) {

            Elemento m = TablaPeriodica.buscar(sm);

            for (int a : m.getValenciasPositivas()) {
                for (String sn : NO_METALES) {

                    Elemento n = TablaPeriodica.buscar(sn);
                    int b = n.getValenciaNegativa();

                    if (nivelDe(m, a, b) == nivel) {
                        candidatos.add(new DesafioFormula(m, a, n, b));
                    }
                }
            }
        }

        return candidatos.get(AZAR.nextInt(candidatos.size()));
    }

    /** Un desafío de cualquier nivel. */
    public static DesafioFormula aleatorio() {
        return aleatorio(1 + AZAR.nextInt(NIVELES));
    }

    public int getNivel() { return nivel; }

    public Elemento getMetal() { return metal; }
    public Elemento getNoMetal() { return noMetal; }
    public int getValenciaMetal() { return valenciaMetal; }
    public int getValenciaNoMetal() { return valenciaNoMetal; }
    public int getSubMetal() { return subMetal; }
    public int getSubNoMetal() { return subNoMetal; }

    public String getFormula() {
        return formula(subMetal, subNoMetal);
    }

    public String getNombre() {
        return EXPLICACION.nombreCompuesto(metal.getSimbolo(), noMetal.getSimbolo(), valenciaMetal);
    }

    private String formula(int sm, int sn) {
        return metal.getSimbolo() + (sm > 1 ? String.valueOf(sm) : "")
            + noMetal.getSimbolo() + (sn > 1 ? String.valueOf(sn) : "");
    }

    /**
     * @param sm      número que eligió el estudiante para el metal
     * @param sn      número que eligió para el no metal
     * @param intento número de intento (1, 2, 3...): la ayuda aumenta con cada error
     */
    public Resultado evaluar(int sm, int sn, int intento) {

        int pos = valenciaMetal * sm;
        int neg = valenciaNoMetal * sn;

        String sM = metal.getSimbolo();
        String sN = noMetal.getSimbolo();

        if (sm == subMetal && sn == subNoMetal) {
            return new Resultado(true, false,
                "¡Muy bien! Las cargas se cancelan: +" + pos + " y -" + neg
                    + ". Se llama " + getNombre() + ".");
        }

        // Tercer error: se muestra el truco y la respuesta.
        if (intento >= 3) {

            int g = MotorQuimico.mcd(valenciaMetal, valenciaNoMetal);

            String texto = "Truco: la carga de cada uno pasa como número del otro. "
                + sM + " tiene +" + valenciaMetal + " y " + sN + " tiene -" + valenciaNoMetal + ". ";

            if (g > 1) {
                texto += "Queda " + formula(valenciaNoMetal, valenciaMetal)
                    + " y se divide entre " + g + ". ";
            }

            return new Resultado(false, true,
                texto + "Respuesta: " + getFormula() + " (" + getNombre() + "). "
                    + "¡Ahora prueba con otro!");
        }

        // Cargas iguales, pero se puede escribir más corto (por ejemplo Mg2O2).
        if (pos == neg) {

            int g = MotorQuimico.mcd(sm, sn);

            return new Resultado(false, false,
                "Las cargas están bien, pero se puede escribir más corto. "
                    + "Divide los dos números entre " + g + ".");
        }

        // Primer error: mensaje corto.
        if (intento == 1) {
            return new Resultado(false, false,
                "Todavía no. Las cargas + y - deben ser iguales. "
                    + "Tú tienes +" + pos + " y -" + neg + ".");
        }

        // Segundo error: la cuenta paso a paso.
        return new Resultado(false, false,
            "Pista: cada " + sM + " trae +" + valenciaMetal + " y cada " + sN
                + " trae -" + valenciaNoMetal + ". Tu cuenta: " + sm + " x " + valenciaMetal
                + " = " + pos + " y " + sn + " x " + valenciaNoMetal + " = " + neg + ". "
                + (pos > neg ? "Hay demasiadas cargas +." : "Hay demasiadas cargas -."));
    }
}
