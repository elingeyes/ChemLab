package com.chemlab.game.modelo;

public class Logro {
    public final String id;
    public final String nombre;
    public final String desc;
    public final int meta;
    public final int premio;

    public Logro(String id, String nombre, String desc, int meta, int premio) {
        this.id = id;
        this.nombre = nombre;
        this.desc = desc;
        this.meta = meta;
        this.premio = premio;
    }
}
