package com.chemlab.game.quimica;

import com.chemlab.game.quimica.Elemento.Categoria;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TablaPeriodica {

    private static final String[] DATOS = {
        "1;H;Hidrógeno;NM;+1,-1", "2;He;Helio;GN;", "3;Li;Litio;AL;+1", "4;Be;Berilio;AT;+2",
        "5;B;Boro;ME;+3", "6;C;Carbono;NM;+4,+2,-4", "7;N;Nitrógeno;NM;-3,+3,+5", "8;O;Oxígeno;NM;-2",
        "9;F;Flúor;HA;-1", "10;Ne;Neón;GN;", "11;Na;Sodio;AL;+1", "12;Mg;Magnesio;AT;+2",
        "13;Al;Aluminio;PT;+3", "14;Si;Silicio;ME;+4,-4", "15;P;Fósforo;NM;-3,+3,+5", "16;S;Azufre;NM;-2,+4,+6",
        "17;Cl;Cloro;HA;-1,+1,+3,+5,+7", "18;Ar;Argón;GN;", "19;K;Potasio;AL;+1", "20;Ca;Calcio;AT;+2",
        "21;Sc;Escandio;TR;+3", "22;Ti;Titanio;TR;+4,+3", "23;V;Vanadio;TR;+5,+4,+3,+2", "24;Cr;Cromo;TR;+3,+2,+6",
        "25;Mn;Manganeso;TR;+2,+3,+4,+7", "26;Fe;Hierro;TR;+3,+2", "27;Co;Cobalto;TR;+2,+3", "28;Ni;Níquel;TR;+2,+3",
        "29;Cu;Cobre;TR;+2,+1", "30;Zn;Zinc;TR;+2", "31;Ga;Galio;PT;+3", "32;Ge;Germanio;ME;+4,+2",
        "33;As;Arsénico;ME;+3,+5,-3", "34;Se;Selenio;NM;-2,+4,+6", "35;Br;Bromo;HA;-1,+1,+3,+5,+7", "36;Kr;Kriptón;GN;",
        "37;Rb;Rubidio;AL;+1", "38;Sr;Estroncio;AT;+2", "39;Y;Itrio;TR;+3", "40;Zr;Circonio;TR;+4",
        "41;Nb;Niobio;TR;+5,+3", "42;Mo;Molibdeno;TR;+6,+4", "43;Tc;Tecnecio;TR;+7,+4", "44;Ru;Rutenio;TR;+3,+4",
        "45;Rh;Rodio;TR;+3", "46;Pd;Paladio;TR;+2,+4", "47;Ag;Plata;TR;+1", "48;Cd;Cadmio;TR;+2",
        "49;In;Indio;PT;+3", "50;Sn;Estaño;PT;+2,+4", "51;Sb;Antimonio;ME;+3,+5,-3", "52;Te;Telurio;ME;-2,+4,+6",
        "53;I;Yodo;HA;-1,+1,+3,+5,+7", "54;Xe;Xenón;GN;", "55;Cs;Cesio;AL;+1", "56;Ba;Bario;AT;+2",
        "57;La;Lantano;LA;+3", "58;Ce;Cerio;LA;+3,+4", "59;Pr;Praseodimio;LA;+3", "60;Nd;Neodimio;LA;+3",
        "61;Pm;Prometio;LA;+3", "62;Sm;Samario;LA;+3,+2", "63;Eu;Europio;LA;+3,+2", "64;Gd;Gadolinio;LA;+3",
        "65;Tb;Terbio;LA;+3", "66;Dy;Disprosio;LA;+3", "67;Ho;Holmio;LA;+3", "68;Er;Erbio;LA;+3",
        "69;Tm;Tulio;LA;+3", "70;Yb;Iterbio;LA;+3,+2", "71;Lu;Lutecio;LA;+3", "72;Hf;Hafnio;TR;+4",
        "73;Ta;Tántalo;TR;+5", "74;W;Wolframio;TR;+6,+4", "75;Re;Renio;TR;+7,+4", "76;Os;Osmio;TR;+4,+8",
        "77;Ir;Iridio;TR;+4,+3", "78;Pt;Platino;TR;+2,+4", "79;Au;Oro;TR;+3,+1", "80;Hg;Mercurio;TR;+2,+1",
        "81;Tl;Talio;PT;+1,+3", "82;Pb;Plomo;PT;+2,+4", "83;Bi;Bismuto;PT;+3,+5", "84;Po;Polonio;PT;+2,+4",
        "85;At;Astato;HA;-1", "86;Rn;Radón;GN;", "87;Fr;Francio;AL;+1", "88;Ra;Radio;AT;+2",
        "89;Ac;Actinio;AC;+3", "90;Th;Torio;AC;+4", "91;Pa;Protactinio;AC;+5,+4", "92;U;Uranio;AC;+6,+4",
        "93;Np;Neptunio;AC;+5", "94;Pu;Plutonio;AC;+4,+3", "95;Am;Americio;AC;+3", "96;Cm;Curio;AC;+3",
        "97;Bk;Berkelio;AC;+3,+4", "98;Cf;Californio;AC;+3", "99;Es;Einstenio;AC;+3", "100;Fm;Fermio;AC;+3",
        "101;Md;Mendelevio;AC;+3", "102;No;Nobelio;AC;+2,+3", "103;Lr;Lawrencio;AC;+3", "104;Rf;Rutherfordio;TR;+4",
        "105;Db;Dubnio;TR;+5", "106;Sg;Seaborgio;TR;+6", "107;Bh;Bohrio;TR;+7", "108;Hs;Hasio;TR;+8",
        "109;Mt;Meitnerio;TR;", "110;Ds;Darmstadtio;TR;", "111;Rg;Roentgenio;TR;", "112;Cn;Copernicio;TR;+2",
        "113;Nh;Nihonio;PT;", "114;Fl;Flerovio;PT;", "115;Mc;Moscovio;PT;", "116;Lv;Livermorio;PT;",
        "117;Ts;Teneso;HA;", "118;Og;Oganesón;GN;"
    };

    private static final List<Elemento> TODOS = new ArrayList<>();
    private static final Map<String, Elemento> POR_SIMBOLO = new HashMap<>();

    static {
        for (String linea : DATOS) {

            String[] p = linea.split(";", -1);

            Elemento e = new Elemento(
                Integer.parseInt(p[0]), p[1], p[2], categoria(p[3]), valencias(p[4])
            );

            TODOS.add(e);
            POR_SIMBOLO.put(e.getSimbolo(), e);
        }
    }

    private static Categoria categoria(String codigo) {
        switch (codigo) {
            case "AL": return Categoria.ALCALINO;
            case "AT": return Categoria.ALCALINOTERREO;
            case "TR": return Categoria.TRANSICION;
            case "PT": return Categoria.POSTRANSICION;
            case "LA": return Categoria.LANTANIDO;
            case "AC": return Categoria.ACTINIDO;
            case "ME": return Categoria.METALOIDE;
            case "HA": return Categoria.HALOGENO;
            case "GN": return Categoria.GAS_NOBLE;
            default:   return Categoria.NO_METAL;
        }
    }

    private static int[] valencias(String texto) {

        if (texto.isEmpty()) {
            return new int[0];
        }

        String[] partes = texto.split(",");
        int[] r = new int[partes.length];

        for (int i = 0; i < partes.length; i++) {
            r[i] = Integer.parseInt(partes[i].trim());
        }

        return r;
    }

    public List<Elemento> getElementos() {
        return Collections.unmodifiableList(TODOS);
    }

    public static Elemento buscar(String simbolo) {
        return POR_SIMBOLO.get(simbolo);
    }

    /** Compatibilidad con el código anterior. */
    public Elemento buscarPorSimbolo(String simbolo) {

        for (Elemento elemento : TODOS) {
            if (elemento.getSimbolo().equalsIgnoreCase(simbolo)) {
                return elemento;
            }
        }

        return null;
    }
}
