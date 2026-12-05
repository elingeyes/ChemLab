package com.chemlab.game.visor3d;

/** Datos químicos que el HUD muestra para cada objeto 3D. */
public class ChemInfo {
    public final String name;
    public final String formula;
    public final String category;
    public final String description;
    public final String[] properties;

    public ChemInfo(String name, String formula, String category,
                    String description, String... properties) {
        this.name = name;
        this.formula = formula;
        this.category = category;
        this.description = description;
        this.properties = properties;
    }
}
