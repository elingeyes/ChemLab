package com.chemlab.game.quimica;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Soluciones: molaridad y diluciones, resueltas en PASOS GUIADOS.
 *
 * Este archivo NO usa nada de libGDX: solo química.
 *
 * Fórmulas:
 *   Molaridad:  M = moles / litros        (moles = gramos / masa molar)
 *   Dilución:   los moles de soluto no cambian al agregar agua (C1 * V1 = C2 * V2)
 *
 * Cada reto tiene 2 pasos con 3 opciones. Cada opción incorrecta trae su explicación
 * ("usaste mL en vez de litros", "dividiste en vez de multiplicar"...), para aprender del error.
 *
 * Las masas molares están redondeadas como en la escuela (Na 23, Cl 35,5, etc.).
 */
public class SolucionesQuimicas {

    public static final int PREPARAR = 0;   // calcular los gramos de soluto
    public static final int DILUIR = 1;     // calcular los mL de solución concentrada

    // =====================================================
    // SOLUTOS
    // =====================================================

    public static class Soluto {

        public final String nombre;
        public final String formula;
        public final double masaMolar;   // g/mol
        public final int tinte;          // color 0xRRGGBB (solo para ver la concentración)

        Soluto(String nombre, String formula, double masaMolar, int tinte) {
            this.nombre = nombre;
            this.formula = formula;
            this.masaMolar = masaMolar;
            this.tinte = tinte;
        }
    }

    private static final Soluto[] SOLUTOS = {
        new Soluto("Sal común", "NaCl", 58.5, 0x2FB5C9),             // 23 + 35,5
        new Soluto("Hidróxido de sodio", "NaOH", 40.0, 0xB06AE0),    // 23 + 16 + 1
        new Soluto("Sulfato de cobre", "CuSO4", 159.5, 0x2E7DD7),    // 63,5 + 32 + 4*16
        new Soluto("Yoduro de potasio", "KI", 166.0, 0xE0A82E),      // 39 + 127
        new Soluto("Bicarbonato de sodio", "NaHCO3", 84.0, 0x59C96B) // 23 + 1 + 12 + 3*16
    };

    public static int cantidadSolutos() {
        return SOLUTOS.length;
    }

    public static Soluto get(int i) {
        return SOLUTOS[i];
    }

    // =====================================================
    // CUENTAS
    // =====================================================

    public static double molaridad(double gramos, double masaMolar, double litros) {
        return (gramos / masaMolar) / litros;
    }

    public static double gramosNecesarios(double molaridad, double litros, double masaMolar) {
        return molaridad * litros * masaMolar;
    }

    /** V1 = (C2 * V2) / C1 */
    public static double volumenConcentrado(double c1, double c2, double v2) {
        return (c2 * v2) / c1;
    }

    /** Número en texto simple con coma decimal (0,5 / 0,025 / 14,63 / 250). */
    public static String num(double v) {

        // Usa los decimales justos (hasta 3) para que las cuentas mostradas sean exactas.
        double factor = 1.0;

        for (int k = 0; k <= 3; k++) {

            if (Math.abs(v * factor - Math.round(v * factor)) < 1e-6) {
                return String.format(Locale.US, "%." + k + "f", v).replace('.', ',');
            }

            factor *= 10.0;
        }

        return String.format(Locale.US, "%.2f", v).replace('.', ',');
    }

    // =====================================================
    // DESAFÍOS
    // =====================================================

    public static class Desafio {

        public final int tipo;
        public final int soluto;
        public final double meta;         // PREPARAR: molaridad pedida. DILUIR: molaridad final (C2)
        public final double volumenMl;    // volumen final de la solución
        public final double stockM;       // DILUIR: molaridad de la solución concentrada (C1)
        public final double respuesta;    // PREPARAR: gramos. DILUIR: mL de concentrada

        Desafio(int tipo, int soluto, double meta, double volumenMl, double stockM) {

            this.tipo = tipo;
            this.soluto = soluto;
            this.meta = meta;
            this.volumenMl = volumenMl;
            this.stockM = stockM;

            if (tipo == PREPARAR) {
                this.respuesta = gramosNecesarios(meta, volumenMl / 1000.0, SOLUTOS[soluto].masaMolar);
            } else {
                this.respuesta = volumenConcentrado(stockM, meta, volumenMl);
            }
        }

        public String enunciado() {

            Soluto s = SOLUTOS[soluto];

            if (tipo == PREPARAR) {
                return "RETO: prepara " + num(volumenMl) + " mL de solución de " + s.nombre
                    + " (" + s.formula + ") " + num(meta) + " M.";
            }

            return "RETO: tienes una solución de " + s.formula + " " + num(stockM) + " M. "
                + "Prepara " + num(volumenMl) + " mL de solución " + num(meta) + " M agregando agua.";
        }

        /** Resumen que se muestra al terminar bien el reto. */
        public String resumenFinal() {

            Soluto s = SOLUTOS[soluto];

            if (tipo == PREPARAR) {
                return "Resultado: pesas " + num(respuesta) + " g de " + s.formula
                    + ", los disuelves en un poco de agua y completas hasta " + num(volumenMl)
                    + " mL. ¡Queda " + num(meta) + " M!";
            }

            return "Resultado: mides " + num(respuesta) + " mL de la solución de " + num(stockM)
                + " M y agregas agua hasta " + num(volumenMl) + " mL (" + num(volumenMl - respuesta)
                + " mL de agua). Comprobación: " + num(stockM) + " × " + num(respuesta) + " = "
                + num(meta) + " × " + num(volumenMl) + ".";
        }
    }

    /**
     * Nivel 1: 1000 mL, molaridades pequeñas.
     * Nivel 2: 250 o 500 mL.
     * Nivel 3: diluciones.
     */
    public static Desafio aleatorio(int nivel, Random r) {

        int soluto = r.nextInt(SOLUTOS.length);

        if (nivel <= 1) {

            double[] molaridades = {0.1, 0.2, 0.5};

            return new Desafio(PREPARAR, soluto, molaridades[r.nextInt(molaridades.length)], 1000, 0);
        }

        if (nivel == 2) {

            double[] molaridades = {0.1, 0.2, 0.5, 1.0};
            double[] volumenes = {250, 500};

            return new Desafio(PREPARAR, soluto,
                molaridades[r.nextInt(molaridades.length)],
                volumenes[r.nextInt(volumenes.length)], 0);
        }

        // Nivel 3: se elige una razón de dilución y un volumen final que dé mL enteros.
        double[] concentradas = {1, 2, 4};
        int[] razones = {2, 4, 5, 10};
        int[] volumenes = {100, 200, 250, 500};

        while (true) {

            double c1 = concentradas[r.nextInt(concentradas.length)];
            int razon = razones[r.nextInt(razones.length)];
            int v2 = volumenes[r.nextInt(volumenes.length)];

            if (v2 % razon == 0) {
                return new Desafio(DILUIR, soluto, c1 / razon, v2, c1);
            }
        }
    }

    // =====================================================
    // PASOS GUIADOS
    // =====================================================

    public static class Paso {

        public String pregunta;
        public String formula;                       // la fórmula que hay que usar
        public final String[] opciones = new String[3];
        public final String[] porque = new String[3]; // explicación si se elige esa opción
        public int correcta;
        public String explicacionCorrecta;
    }

    private static class Candidato {

        final double valor;
        final String porque;

        Candidato(double valor, String porque) {
            this.valor = valor;
            this.porque = porque;
        }
    }

    private static boolean esNuevo(List<Candidato> elegidos, String textoCorrecto, double valor) {

        // Los valores muy chicos se verían como "0,00": no sirven como opción.
        if (valor < 0.01) {
            return false;
        }

        String t = num(valor);

        if (t.equals(textoCorrecto)) {
            return false;
        }

        for (Candidato e : elegidos) {
            if (num(e.valor).equals(t)) {
                return false;
            }
        }

        return true;
    }

    private static Paso crearPaso(String pregunta, String formula, String unidad, double correcta,
                                  String explicacionCorrecta, List<Candidato> candidatos, Random r) {

        Paso p = new Paso();

        p.pregunta = pregunta;
        p.formula = formula;
        p.explicacionCorrecta = explicacionCorrecta;

        String textoCorrecto = num(correcta);

        List<Candidato> elegidos = new ArrayList<>();

        Collections.shuffle(candidatos, r);

        for (Candidato c : candidatos) {

            if (elegidos.size() == 2) {
                break;
            }

            if (esNuevo(elegidos, textoCorrecto, c.valor)) {
                elegidos.add(c);
            }
        }

        // Si faltan opciones (números repetidos), se completan con múltiplos del correcto.
        double[] multiplos = {2, 0.5, 3, 10, 0.1};

        for (int m = 0; elegidos.size() < 2 && m < multiplos.length; m++) {

            double v = correcta * multiplos[m];

            if (esNuevo(elegidos, textoCorrecto, v)) {
                elegidos.add(new Candidato(v, "Revisa la cuenta con la fórmula: " + formula + "."));
            }
        }

        p.correcta = r.nextInt(3);

        int k = 0;

        for (int i = 0; i < 3; i++) {

            if (i == p.correcta) {
                p.opciones[i] = textoCorrecto + " " + unidad;
                p.porque[i] = "";
            } else {
                Candidato c = elegidos.get(k++);
                p.opciones[i] = num(c.valor) + " " + unidad;
                p.porque[i] = c.porque;
            }
        }

        return p;
    }

    /** Los 2 pasos del reto, con las opciones en orden al azar. */
    public static Paso[] pasos(Desafio d, Random r) {

        Soluto s = SOLUTOS[d.soluto];

        double litros = d.volumenMl / 1000.0;
        double moles = d.meta * litros;

        Paso[] ps = new Paso[2];

        if (d.tipo == PREPARAR) {

            List<Candidato> c1 = new ArrayList<>();

            c1.add(new Candidato(d.meta / litros,
                "Dividiste, pero hay que MULTIPLICAR: moles = M × litros."));
            c1.add(new Candidato(d.meta * d.volumenMl,
                "Usaste los mL tal cual. Hay que pasar a litros: 1 L = 1000 mL."));
            c1.add(new Candidato(moles * 2, "Revisa la cuenta: moles = M × litros."));
            c1.add(new Candidato(moles / 2, "Revisa la cuenta: moles = M × litros."));

            ps[0] = crearPaso(
                "Paso 1: ¿cuántos moles de " + s.formula + " necesitas?",
                "moles = M × litros   (1 L = 1000 mL)",
                "mol",
                moles,
                "¡Bien! moles = M × litros = " + num(d.meta) + " × " + num(litros) + " = " + num(moles) + " mol.",
                c1, r);

            List<Candidato> c2 = new ArrayList<>();

            c2.add(new Candidato(moles / s.masaMolar,
                "Dividiste, pero hay que MULTIPLICAR: gramos = moles × masa molar."));
            c2.add(new Candidato(s.masaMolar,
                "Esa es la masa de UN mol. Tú necesitas " + num(moles) + " mol."));
            c2.add(new Candidato(d.respuesta * 2, "Revisa la cuenta: gramos = moles × masa molar."));
            c2.add(new Candidato(d.respuesta / 2, "Revisa la cuenta: gramos = moles × masa molar."));

            ps[1] = crearPaso(
                "Paso 2: pasa " + num(moles) + " mol a gramos. ¿Cuántos gramos de " + s.formula + " pesas?",
                "gramos = moles × masa molar   (" + num(s.masaMolar) + " g/mol)",
                "g",
                d.respuesta,
                "¡Muy bien! gramos = " + num(moles) + " × " + num(s.masaMolar) + " = " + num(d.respuesta) + " g.",
                c2, r);

            return ps;
        }

        // DILUIR
        List<Candidato> c1 = new ArrayList<>();

        c1.add(new Candidato(d.meta / litros,
            "Dividiste, pero hay que MULTIPLICAR: moles = M × litros."));
        c1.add(new Candidato(d.meta * d.volumenMl,
            "Usaste los mL tal cual. Hay que pasar a litros: 1 L = 1000 mL."));
        c1.add(new Candidato(d.stockM * litros,
            "Usaste la molaridad de la solución concentrada. La solución FINAL es de "
                + num(d.meta) + " M."));
        c1.add(new Candidato(moles * 2, "Revisa la cuenta: moles = M × litros."));

        ps[0] = crearPaso(
            "Paso 1: ¿cuántos moles de " + s.formula + " debe tener la solución final de "
                + num(d.volumenMl) + " mL a " + num(d.meta) + " M?",
            "moles = M × litros   (1 L = 1000 mL)",
            "mol",
            moles,
            "¡Bien! moles = " + num(d.meta) + " × " + num(litros) + " = " + num(moles)
                + " mol. Al agregar agua, esos moles no cambian.",
            c1, r);

        List<Candidato> c2 = new ArrayList<>();

        c2.add(new Candidato(moles / d.stockM,
            "Esa cuenta da LITROS. Multiplica por 1000 para tener mL."));
        c2.add(new Candidato(d.volumenMl,
            "Ese es el volumen FINAL. Aquí piden solo el de la solución concentrada."));
        c2.add(new Candidato(moles * d.stockM * 1000.0,
            "Multiplicaste, pero hay que DIVIDIR: litros = moles ÷ M de la concentrada."));
        c2.add(new Candidato(d.respuesta * 2, "Revisa la cuenta: litros = moles ÷ M."));

        ps[1] = crearPaso(
            "Paso 2: ¿qué volumen de la solución concentrada (" + num(d.stockM) + " M) tiene esos "
                + num(moles) + " mol?",
            "litros = moles ÷ M de la concentrada   (1 L = 1000 mL)",
            "mL",
            d.respuesta,
            "¡Correcto! " + num(moles) + " ÷ " + num(d.stockM) + " = " + num(moles / d.stockM)
                + " L = " + num(d.respuesta) + " mL.",
            c2, r);

        return ps;
    }
}
