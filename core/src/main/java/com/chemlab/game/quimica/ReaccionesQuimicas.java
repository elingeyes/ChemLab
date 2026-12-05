package com.chemlab.game.quimica;

import java.util.ArrayList;
import java.util.List;

/**
 * Reacciones reales entre soluciones en agua.
 *
 * Este archivo NO usa nada de libGDX: solo química. Los colores son enteros 0xRRGGBB.
 *
 * Hay 8 sustancias (28 parejas posibles). Cada pareja tiene un resultado definido:
 * 8 parejas reaccionan y las otras 20 no producen ningún cambio visible.
 * Todas las ecuaciones están balanceadas (cuenta de átomos revisada a mano).
 */
public class ReaccionesQuimicas {

    // Qué cree el estudiante que va a pasar
    public static final int P_NINGUNA = 0;
    public static final int P_GAS = 1;
    public static final int P_SOLIDO = 2;
    public static final int P_NADA = 3;

    private static final int INCOLORO = 0xDCEBFA;

    // =====================================================
    // SUSTANCIAS
    // =====================================================

    public static class Sustancia {

        public final String nombre;
        public final String formula;
        public final int color;

        Sustancia(String nombre, String formula, int color) {
            this.nombre = nombre;
            this.formula = formula;
            this.color = color;
        }
    }

    private static final Sustancia[] SUSTANCIAS = {
        new Sustancia("Ácido clorhídrico", "HCl", INCOLORO),          // 0
        new Sustancia("Hidróxido de sodio", "NaOH", INCOLORO),        // 1
        new Sustancia("Bicarbonato de sodio", "NaHCO3", INCOLORO),    // 2
        new Sustancia("Sal común", "NaCl", INCOLORO),                 // 3
        new Sustancia("Sulfato de cobre", "CuSO4", 0x3C8DE0),         // 4 (azul)
        new Sustancia("Yoduro de potasio", "KI", INCOLORO),           // 5
        new Sustancia("Cloruro de bario", "BaCl2", INCOLORO),         // 6
        new Sustancia("Sulfato de sodio", "Na2SO4", INCOLORO)         // 7
    };

    private static final int HCL = 0;
    private static final int NAOH = 1;
    private static final int NAHCO3 = 2;
    private static final int CUSO4 = 4;
    private static final int KI = 5;
    private static final int BACL2 = 6;
    private static final int NA2SO4 = 7;

    public static int cantidad() {
        return SUSTANCIAS.length;
    }

    public static Sustancia get(int i) {
        return SUSTANCIAS[i];
    }

    // =====================================================
    // REACCIONES
    // =====================================================

    private static class Reaccion {

        final int a;
        final int b;
        final String ecuacion;
        final boolean gas;
        final boolean solido;
        final boolean calor;
        final int colorLiquido;   // color del líquido al terminar
        final int colorSolido;    // color del sólido (si hay)
        final String explicacion;
        final String pista1;
        final String pista2;

        Reaccion(int a, int b, String ecuacion, boolean gas, boolean solido, boolean calor,
                 int colorLiquido, int colorSolido,
                 String explicacion, String pista1, String pista2) {
            this.a = a;
            this.b = b;
            this.ecuacion = ecuacion;
            this.gas = gas;
            this.solido = solido;
            this.calor = calor;
            this.colorLiquido = colorLiquido;
            this.colorSolido = colorSolido;
            this.explicacion = explicacion;
            this.pista1 = pista1;
            this.pista2 = pista2;
        }

        boolean es(int x, int y) {
            return (a == x && b == y) || (a == y && b == x);
        }
    }

    private static final List<Reaccion> REACCIONES = new ArrayList<>();

    static {

        // 1) Ácido + bicarbonato: sale gas CO2.
        // HCl + NaHCO3 -> NaCl + H2O + CO2   (H:2=2, Cl:1=1, Na:1=1, C:1=1, O:3=1+2)
        REACCIONES.add(new Reaccion(HCL, NAHCO3,
            "HCl + NaHCO3 -> NaCl + H2O + CO2",
            true, false, false, INCOLORO, 0,
            "El ácido ataca al bicarbonato y se forman sal, agua y dióxido de carbono (CO2). "
                + "Ese gas son las burbujas que ves.",
            "El bicarbonato se usa en la cocina para que las masas suban. ¿Qué suelta?",
            "Uno de los productos es un gas, el mismo de las gaseosas."));

        // 2) Ácido + base: neutralización. Se calienta, casi no se nota.
        // HCl + NaOH -> NaCl + H2O
        REACCIONES.add(new Reaccion(HCL, NAOH,
            "HCl + NaOH -> NaCl + H2O",
            false, false, true, INCOLORO, 0,
            "Un ácido y una base se neutralizan: forman sal y agua. "
                + "Todo sigue transparente, pero se libera un poco de calor.",
            "Uno es un ácido y el otro una base. ¿Qué pasa cuando se encuentran?",
            "Se forman agua y sal, y las dos son transparentes. Mira bien si algo cambia por fuera."));

        // 3) Bicarbonato + base: reaccionan, pero no se ve nada.
        // NaHCO3 + NaOH -> Na2CO3 + H2O   (Na:2=2, H:2=2, C:1=1, O:4=3+1)
        REACCIONES.add(new Reaccion(NAOH, NAHCO3,
            "NaHCO3 + NaOH -> Na2CO3 + H2O",
            false, false, false, INCOLORO, 0,
            "Sí reaccionan: se forman carbonato de sodio y agua. "
                + "Pero no se ve nada. Por eso en química no basta con mirar.",
            "Las dos sustancias son transparentes. ¿Se notaría algún cambio?",
            "Los productos también son transparentes y no sale ningún gas."));

        // 4) Sulfato de cobre + base: sólido celeste.
        // 2NaOH + CuSO4 -> Cu(OH)2 + Na2SO4   (Na:2=2, O:6=2+4, H:2=2, Cu:1=1, S:1=1)
        REACCIONES.add(new Reaccion(NAOH, CUSO4,
            "2NaOH + CuSO4 -> Cu(OH)2 + Na2SO4",
            false, true, false, 0xBFE0F5, 0x7FB8F0,
            "El cobre se une a la base y forma hidróxido de cobre, un sólido celeste que "
                + "cae al fondo (precipitado). La sal queda disuelta.",
            "El sulfato de cobre es azul. Piensa en un sólido con cobre.",
            "Se forma un sólido celeste que se hunde en el líquido."));

        // 5) Sulfato de cobre + bicarbonato: sólido verde azulado y gas.
        // 2CuSO4 + 4NaHCO3 -> Cu2(OH)2CO3 + 2Na2SO4 + 3CO2 + H2O
        // (Cu:2=2, S:2=2, Na:4=4, H:4=2+2, C:4=1+3, O:20=5+8+6+1)
        REACCIONES.add(new Reaccion(NAHCO3, CUSO4,
            "2CuSO4 + 4NaHCO3 -> Cu2(OH)2CO3 + 2Na2SO4 + 3CO2 + H2O",
            true, true, false, 0xA9DCD0, 0x4FB59A,
            "El cobre y el bicarbonato forman un sólido verde azulado (carbonato de cobre). "
                + "Además sale gas CO2.",
            "Con cobre suelen aparecer sólidos de colores. Y el bicarbonato suelta gas.",
            "Pasan dos cosas a la vez: cae un sólido verde azulado y suben burbujas."));

        // 6) Sulfato de cobre + yoduro: sólido blanquecino y líquido marrón (yodo).
        // 2CuSO4 + 4KI -> 2CuI + I2 + 2K2SO4   (Cu:2=2, S:2=2, K:4=4, I:4=2+2, O:8=8)
        REACCIONES.add(new Reaccion(CUSO4, KI,
            "2CuSO4 + 4KI -> 2CuI + I2 + 2K2SO4",
            false, true, false, 0x8A5A2B, 0xE8E2D0,
            "Aquí el cobre le quita algo al yoduro: aparece yodo, que tiñe el líquido de marrón, "
                + "y un sólido blanquecino (yoduro de cobre).",
            "El líquido azul puede cambiar de color por completo.",
            "Se forma un sólido claro y el líquido se vuelve marrón por el yodo."));

        // 7) Sulfato de cobre + cloruro de bario: sólido blanco.
        // CuSO4 + BaCl2 -> BaSO4 + CuCl2
        REACCIONES.add(new Reaccion(CUSO4, BACL2,
            "CuSO4 + BaCl2 -> BaSO4 + CuCl2",
            false, true, false, 0x7FD0D0, 0xF4F4F4,
            "El bario se une al sulfato y forma sulfato de bario, un sólido blanco. "
                + "El cobre queda disuelto con el cloro, en un líquido azul verdoso.",
            "Fíjate en las partes que se pueden juntar: bario con sulfato.",
            "Se forma un sólido blanco que cae al fondo."));

        // 8) Cloruro de bario + sulfato de sodio: sólido blanco.
        // BaCl2 + Na2SO4 -> BaSO4 + 2NaCl   (Ba:1=1, Cl:2=2, Na:2=2, S:1=1, O:4=4)
        REACCIONES.add(new Reaccion(BACL2, NA2SO4,
            "BaCl2 + Na2SO4 -> BaSO4 + 2NaCl",
            false, true, false, INCOLORO, 0xF4F4F4,
            "El bario y el sulfato se juntan y forman sulfato de bario, un sólido blanco. "
                + "La sal común queda disuelta.",
            "Fíjate en las partes que se pueden juntar: bario con sulfato.",
            "Se forma un sólido blanco que enturbia el líquido."));
    }

    // =====================================================
    // RESULTADO
    // =====================================================

    public static class Resultado {

        public boolean hayReaccion;
        public boolean gas;
        public boolean solido;
        public boolean calor;
        public int colorLiquido;
        public int colorSolido;
        public String ecuacion;
        public String explicacion;
    }

    private static Reaccion buscar(int a, int b) {

        for (int i = 0; i < REACCIONES.size(); i++) {
            if (REACCIONES.get(i).es(a, b)) {
                return REACCIONES.get(i);
            }
        }

        return null;
    }

    /** Clave única de la pareja, sin importar el orden (ej. "2-4"). */
    public static String clave(int a, int b) {
        return Math.min(a, b) + "-" + Math.max(a, b);
    }

    /** Qué pasa al mezclar las sustancias a y b. Nunca devuelve null. */
    public static Resultado resultado(int a, int b) {

        Resultado r = new Resultado();

        Reaccion x = buscar(a, b);

        if (x != null) {

            r.hayReaccion = true;
            r.gas = x.gas;
            r.solido = x.solido;
            r.calor = x.calor;
            r.colorLiquido = x.colorLiquido;
            r.colorSolido = x.colorSolido;
            r.ecuacion = x.ecuacion;
            r.explicacion = x.explicacion;

            return r;
        }

        // Sin reacción: el líquido es la mezcla de los dos colores.
        r.hayReaccion = false;
        r.colorLiquido = promedio(SUSTANCIAS[a].color, SUSTANCIAS[b].color);
        r.ecuacion = "";
        r.explicacion = "No pasa nada visible: las partes de las dos sustancias no forman "
            + "un sólido ni un gas, y siguen disueltas en el agua.";

        return r;
    }

    private static int promedio(int c1, int c2) {

        int r = (((c1 >> 16) & 0xFF) + ((c2 >> 16) & 0xFF)) / 2;
        int g = (((c1 >> 8) & 0xFF) + ((c2 >> 8) & 0xFF)) / 2;
        int b = ((c1 & 0xFF) + (c2 & 0xFF)) / 2;

        return (r << 16) | (g << 8) | b;
    }

    // =====================================================
    // PREDICCIÓN Y PISTAS
    // =====================================================

    /** ¿Acertó el estudiante? Si hay gas y sólido a la vez, vale cualquiera de los dos. */
    public static boolean acierta(int a, int b, int prediccion) {

        Resultado r = resultado(a, b);

        switch (prediccion) {
            case P_GAS:
                return r.gas;
            case P_SOLIDO:
                return r.solido;
            case P_NADA:
                return !r.gas && !r.solido;
            default:
                return false;
        }
    }

    /** Lo que realmente se ve, en palabras simples. */
    public static String queSeVe(int a, int b) {

        Resultado r = resultado(a, b);

        if (r.gas && r.solido) {
            return "gas y un sólido";
        }

        if (r.gas) {
            return "gas";
        }

        if (r.solido) {
            return "un sólido";
        }

        return "ningún cambio visible";
    }

    /** Ayuda progresiva: nivel 1 es suave, nivel 2 casi lo dice, nivel 3 invita a mezclar. */
    public static String pista(int a, int b, int nivel) {

        if (nivel >= 3) {
            return "Ya no te puedo dar más pistas. ¡Mezcla y míralo en 3D!";
        }

        Reaccion x = buscar(a, b);

        if (x != null) {
            return nivel <= 1 ? x.pista1 : x.pista2;
        }

        if (nivel <= 1) {
            return "Al mezclar, las sustancias intercambian sus partes. "
                + "¿Alguna combinación nueva sería un sólido o un gas?";
        }

        return "Para que algo se vea, tiene que salir un gas, caer un sólido o cambiar el color. "
            + "Piensa si aquí pasaría alguna de esas cosas.";
    }
}
