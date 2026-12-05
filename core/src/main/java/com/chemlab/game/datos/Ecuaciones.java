package com.chemlab.game.datos;

import com.chemlab.game.modelo.Ecuacion;

public final class Ecuaciones {
    private Ecuaciones() {}

    public static final Ecuacion[][] ECUACIONES = {
        {},
        {
            new Ecuacion(2, new int[]{2, 1, 2}, "H2", "O2", "H2O"),
            new Ecuacion(2, new int[]{1, 3, 2}, "N2", "H2", "NH3"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Na", "Cl2", "NaCl"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Mg", "O2", "MgO"),
            new Ecuacion(2, new int[]{1, 1, 2}, "H2", "Cl2", "HCl"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Ca", "O2", "CaO")
        },
        {
            new Ecuacion(2, new int[]{1, 2, 1, 2}, "CH4", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{4, 3, 2}, "Fe", "O2", "Fe2O3"),
            new Ecuacion(2, new int[]{4, 3, 2}, "Al", "O2", "Al2O3"),
            new Ecuacion(1, new int[]{2, 2, 1}, "H2O2", "H2O", "O2"),
            new Ecuacion(1, new int[]{2, 2, 3}, "KClO3", "KCl", "O2"),
            new Ecuacion(2, new int[]{1, 2, 1, 1}, "Zn", "HCl", "ZnCl2", "H2"),
            new Ecuacion(2, new int[]{2, 2, 2, 1}, "Na", "H2O", "NaOH", "H2")
        },
        {
            new Ecuacion(2, new int[]{2, 7, 4, 6}, "C2H6", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{1, 5, 3, 4}, "C3H8", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{2, 6, 2, 3}, "Al", "HCl", "AlCl3", "H2"),
            new Ecuacion(2, new int[]{1, 3, 2, 3}, "Fe2O3", "CO", "Fe", "CO2"),
            new Ecuacion(2, new int[]{4, 5, 4, 6}, "NH3", "O2", "NO", "H2O")
        }
    };

    public static final String[] NOMBRES_NIVEL_BAL = {
        "",
        "Ecuaciones cortas (ej. H2 + O2)",
        "Más sustancias (ej. CH4 + O2)",
        "Ecuaciones largas (ej. C3H8 + O2)"
    };

}
