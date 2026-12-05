package com.chemlab.game.quimica;

/** Un elemento químico con su categoría y sus valencias (estados de oxidación habituales). */
public class Elemento {

    public enum Categoria {
        ALCALINO("Metal alcalino", true),
        ALCALINOTERREO("Metal alcalinotérreo", true),
        TRANSICION("Metal de transición", true),
        POSTRANSICION("Metal postransicional", true),
        LANTANIDO("Lantánido", true),
        ACTINIDO("Actínido", true),
        METALOIDE("Metaloide", false),
        NO_METAL("No metal", false),
        HALOGENO("Halógeno", false),
        GAS_NOBLE("Gas noble", false);

        private final String nombre;
        private final boolean metal;

        Categoria(String nombre, boolean metal) {
            this.nombre = nombre;
            this.metal = metal;
        }

        public String getNombre() { return nombre; }
        public boolean esMetal() { return metal; }
    }

    private final int numeroAtomico;
    private final String simbolo;
    private final String nombre;
    private final Categoria categoria;
    private final int[] valencias; // la primera es la más común

    public Elemento(int numeroAtomico, String simbolo, String nombre,
                    Categoria categoria, int[] valencias) {
        this.numeroAtomico = numeroAtomico;
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.valencias = valencias;
    }

    public int getNumeroAtomico() { return numeroAtomico; }
    public String getSimbolo() { return simbolo; }
    public String getNombre() { return nombre; }
    public Categoria getCategoria() { return categoria; }
    public boolean esMetal() { return categoria.esMetal(); }
    public int[] getValencias() { return valencias; }

    /** Texto para mostrar, por ejemplo "+3, +2". */
    public String getValencia() {

        if (valencias.length == 0) {
            return "no forma compuestos / desconocida";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < valencias.length; i++) {
            if (i > 0) sb.append(", ");
            if (valencias[i] > 0) sb.append('+');
            sb.append(valencias[i]);
        }

        return sb.toString();
    }

    /** Valencias positivas (el elemento cede electrones). */
    public int[] getValenciasPositivas() {

        int n = 0;
        for (int v : valencias) if (v > 0) n++;

        int[] r = new int[n];
        int k = 0;
        for (int v : valencias) if (v > 0) r[k++] = v;

        return r;
    }

    /** Valor absoluto de la primera valencia negativa, o 0 si no tiene. */
    public int getValenciaNegativa() {
        for (int v : valencias) if (v < 0) return -v;
        return 0;
    }
}
