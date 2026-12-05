package com.chemlab.game.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.quimica.MotorQuimico;
import com.chemlab.game.quimica.TablaPeriodica;

import com.chemlab.game.ui.ComponentesUI;

import java.util.ArrayList;
import java.util.List;

import static com.chemlab.game.ChemLabGame.*;

/** Laboratorio: mezcla de elementos y compuestos. */
public class LaboratorioScreen {

    private final ChemLabGame juego;

    public LaboratorioScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    // MOTOR DEL LABORATORIO QUÍMICO
    private final MotorQuimico motorQuimico = new MotorQuimico();

    public int indiceMetal = 0;

    public int indiceNoMetal = 0;

    private String resultadoFinal = "";

    private String explicacionFinal = "";

    // Widgets del laboratorio que se actualizan sin reconstruir la pantalla
    public Label labResultado;

    public Label labExplicacion;

    public Label labXP;

    public TextButton btnVer;

    // ELEMENTOS DISPONIBLES PARA EXPERIMENTAR (salen de la tabla periódica completa)
    public final List<Elemento> listaMetales = new ArrayList<>();

    public final List<Elemento> listaNoMetales = new ArrayList<>();

    public int indiceValencia = 0;

    public TextButton btnValencia;

    // Flechas ">" (siguiente elemento). Las usa también bloquearControles.
    public TextButton btnMetalSig;

    public TextButton btnNoMetalSig;

    public void cargarElementos() {

        TablaPeriodica tabla = new TablaPeriodica();

        for (Elemento e : tabla.getElementos()) {

            // Metales que pueden ceder electrones.
            if (e.esMetal() && e.getValenciasPositivas().length > 0) {
                listaMetales.add(e);
            }

            // Elementos que pueden captar electrones (valencia negativa).
            if (e.getValenciaNegativa() > 0) {
                listaNoMetales.add(e);
            }
        }

        indiceMetal = indiceDe(listaMetales, "Mg");
        indiceNoMetal = indiceDe(listaNoMetales, "Cl");
        indiceValencia = 0;
    }

    private int indiceDe(List<Elemento> lista, String simbolo) {

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getSimbolo().equals(simbolo)) {
                return i;
            }
        }

        return 0;
    }

    /** Color del reactivo: algunos conocidos y, si no, uno por categoría. */
    public Color colorElemento(Elemento e) {

        switch (e.getSimbolo()) {
            case "Cl": return new Color(0.65f, 0.90f, 0.25f, 1f);
            case "O":  return new Color(0.40f, 0.75f, 1.00f, 1f);
            case "S":  return new Color(0.95f, 0.88f, 0.20f, 1f);
            case "Na": return new Color(0.95f, 0.85f, 0.35f, 1f);
            case "Fe": return new Color(0.55f, 0.60f, 0.72f, 1f);
            case "Cu": return new Color(0.20f, 0.75f, 0.65f, 1f);
            case "Au": return new Color(1.00f, 0.84f, 0.20f, 1f);
            case "Br": return new Color(0.75f, 0.25f, 0.10f, 1f);
            case "I":  return new Color(0.55f, 0.20f, 0.75f, 1f);
            case "F":  return new Color(0.80f, 0.95f, 0.50f, 1f);
            case "H":  return new Color(0.90f, 0.90f, 1.00f, 1f);
            case "C":  return new Color(0.30f, 0.30f, 0.35f, 1f);
            case "N":  return new Color(0.60f, 0.70f, 1.00f, 1f);
            default:   break;
        }

        switch (e.getCategoria()) {
            case ALCALINO:       return new Color(0.95f, 0.80f, 0.40f, 1f);
            case ALCALINOTERREO: return new Color(0.90f, 0.85f, 0.70f, 1f);
            case TRANSICION:     return new Color(0.60f, 0.70f, 0.80f, 1f);
            case POSTRANSICION:  return new Color(0.75f, 0.80f, 0.70f, 1f);
            case LANTANIDO:      return new Color(0.70f, 0.90f, 0.80f, 1f);
            case ACTINIDO:       return new Color(0.80f, 0.90f, 0.50f, 1f);
            case METALOIDE:      return new Color(0.70f, 0.65f, 0.55f, 1f);
            case HALOGENO:       return new Color(0.70f, 0.90f, 0.40f, 1f);
            case GAS_NOBLE:      return new Color(0.80f, 0.60f, 0.95f, 1f);
            default:             return new Color(0.60f, 0.85f, 0.90f, 1f);
        }
    }

    private String textoMetal() {
        Elemento e = listaMetales.get(indiceMetal);
        return "METAL: " + e.getNombre() + " (" + e.getSimbolo() + ")";
    }

    private String textoNoMetal() {
        Elemento e = listaNoMetales.get(indiceNoMetal);
        return "NO METAL: " + e.getNombre() + " (" + e.getSimbolo() + ")";
    }

    private String textoValencia() {

        int[] v = listaMetales.get(indiceMetal).getValenciasPositivas();
        int actual = v[indiceValencia % v.length];

        return "CARGA DEL METAL: +" + actual
            + (v.length > 1 ? "  (toca para cambiar)" : "");
    }

    private void refrescarSelectores() {

        if (juego.btnMetal != null) juego.btnMetal.setText(textoMetal());
        if (juego.btnNoMetal != null) juego.btnNoMetal.setText(textoNoMetal());

        if (btnValencia != null) {
            btnValencia.setText(textoValencia());
        }
    }

    private void cambiarMetal(int paso) {

        elegirMetal(Math.floorMod(indiceMetal + paso, listaMetales.size()));
    }

    private void cambiarNoMetal(int paso) {

        elegirNoMetal(Math.floorMod(indiceNoMetal + paso, listaNoMetales.size()));
    }

    /** Elige un metal por su posición en la lista (flechas o lista desplegable). */
    private void elegirMetal(int indice) {

        if (juego.mezclando) return;

        indiceMetal = indice;
        indiceValencia = 0;

        refrescarSelectores();
        alCambiarReactivos();
    }

    private void elegirNoMetal(int indice) {

        if (juego.mezclando) return;

        indiceNoMetal = indice;

        refrescarSelectores();
        alCambiarReactivos();
    }

    private List<String> nombresDe(List<Elemento> lista) {

        List<String> nombres = new ArrayList<>();

        for (Elemento e : lista) {
            nombres.add(e.getNombre() + " (" + e.getSimbolo() + ")");
        }

        return nombres;
    }

    private void abrirListaMetales() {

        if (juego.mezclando) return;

        juego.componentesUI.abrirSelector("ELIGE UN METAL", nombresDe(listaMetales), indiceMetal,
            new ComponentesUI.AlElegir() {
                @Override
                public void elegir(int indice) {
                    // Si toca el mismo elemento no se reinicia la escena.
                    if (indice != indiceMetal) elegirMetal(indice);
                }
            });
    }

    private void abrirListaNoMetales() {

        if (juego.mezclando) return;

        juego.componentesUI.abrirSelector("ELIGE UN NO METAL", nombresDe(listaNoMetales), indiceNoMetal,
            new ComponentesUI.AlElegir() {
                @Override
                public void elegir(int indice) {
                    if (indice != indiceNoMetal) elegirNoMetal(indice);
                }
            });
    }

    private void cambiarValencia() {

        if (juego.mezclando) return;

        int n = listaMetales.get(indiceMetal).getValenciasPositivas().length;

        indiceValencia = (indiceValencia + 1) % n;

        refrescarSelectores();
        alCambiarReactivos();
    }

    /**
     * Consulta al motor químico con la selección actual.
     * Guarda el resultado en resultadoFinal / explicacionFinal.
     * @return true si el compuesto se puede formar.
     */
    private boolean calcularCompuesto() {

        String simbolo1 = listaMetales.get(indiceMetal).getSimbolo();
        String simbolo2 = listaNoMetales.get(indiceNoMetal).getSimbolo();

        String formula = motorQuimico.formarCompuesto(simbolo1, simbolo2, indiceValencia);

        boolean valido = formula != null && !formula.startsWith("ERROR");

        if (valido) {

            resultadoFinal = simbolo1 + " + " + simbolo2 + " = " + formula;

            explicacionFinal = "Dr. Chem: "
                + juego.explicacionQuimica.explicar(simbolo1, simbolo2, indiceValencia);

        } else {

            resultadoFinal = simbolo1 + " + " + simbolo2 + " = ?";

            explicacionFinal = "Dr. Chem: No podemos formar este compuesto "
                + "con las valencias disponibles. Inténtalo nuevamente.";
        }

        return valido;
    }

    /** Suma experiencia solo la primera vez que se descubre cada combinación. */
    public void registrarDescubrimiento() {

        String clave = indiceMetal + "-" + indiceNoMetal + "-" + indiceValencia;

        if (juego.estadoProgreso.combosDescubiertos.add(clave)) {
            juego.estadoProgreso.ganarXp(5);
            juego.gestorLogros.revisarLogros();
        }
    }

    public void publicarResultado() {

        juego.resultadoExperimento = resultadoFinal;
        juego.explicacionExperimento = explicacionFinal;

        mostrarResultado();
    }

    public void mostrarResultado() {

        if (juego.componentesUI.labTituloFranja != null) {
            juego.componentesUI.labTituloFranja.setText("RESULTADO");
        }

        if (labResultado != null) {
            labResultado.setText(juego.bonita(juego.resultadoExperimento));
        }

        if (labExplicacion != null) {
            labExplicacion.setText(juego.bonita(juego.explicacionExperimento));
        }

        if (labXP != null) {
            labXP.setText("EXPERIENCIA: " + juego.estadoProgreso.textoXp());
        }
    }

    private void verCompuesto() {

        if (juego.mezclando) {
            return;
        }

        if (calcularCompuesto()) {
            registrarDescubrimiento();
        }

        publicarResultado();
    }

    /** Agitar el dispositivo (sensor) equivale a pulsar MEZCLAR EN 3D. */
    public void mezclarPorSensor() {
        iniciarMezcla();
    }

    private void iniciarMezcla() {

        if (juego.mezclando) {
            return;
        }

        if (!calcularCompuesto()) {
            publicarResultado();
            juego.mezclaVisual.setEstado("Esta combinación no forma un compuesto.");
            return;
        }

        juego.mezclaVisual.reiniciarEscena();

        juego.resultadoExperimento = "Mezclando...";
        juego.explicacionExperimento = "Dr. Chem: Observa cómo reaccionan los reactivos.";
        mostrarResultado();

        juego.mezclando = true;
        juego.mezclaVisual.tiempoMezcla = 0f;

        juego.drChem.decir("¡Observa cómo reaccionan los reactivos!");

        juego.mezclaVisual.bloquearControles(true);
    }

    public void alCambiarReactivos() {

        juego.mezclaVisual.reiniciarEscena();

        juego.resultadoExperimento = TXT_RESULTADO_INICIAL;
        juego.explicacionExperimento = TXT_EXPLICACION_INICIAL;

        juego.drChem.decir("Elegiste " + listaMetales.get(indiceMetal).getNombre() + " y "
            + listaNoMetales.get(indiceNoMetal).getNombre()
            + ". ¿Qué compuesto crees que se formará?");

        mostrarResultado();
    }

    public void construirLaboratorio() {

        juego.stage.clear();

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

        // Pantalla ancha: panel a la derecha. Pantalla alta: panel abajo.
        // El resto queda libre para ver la mezcla en 3D.
        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            juego.reservaDerecha = panelAncho + 16f;
            juego.reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.42f;
            juego.reservaDerecha = 0f;
            juego.reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        Table tarjeta = juego.componentesUI.crearTarjeta();
        tarjeta.pad(16f);

        if (juego.ultimaPantallaDr != Pantalla.LABORATORIO) {
            juego.ultimaPantallaDr = Pantalla.LABORATORIO;
            juego.drChem.decir("¡Bienvenido al laboratorio! Elige un metal y un no metal, y pulsa MEZCLAR EN 3D.");
        }

        tarjeta.add(juego.componentesUI.crearLabel("LABORATORIO MOLECULAR", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(juego.drChem.crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(
                "¿CÓMO SE JUEGA?\n1. Toca el nombre de cada elemento para elegirlo de la lista (o usa < y >).\n2. Pulsa MEZCLAR EN 3D.\n3. Mira qué compuesto se forma.\nArrastra sobre la escena 3D para girarla; toca dos veces para volver.",
                "detalle"))
            .width(interior)
            .padBottom(12f).row();

        // Selectores: el botón central abre la lista completa; "<" y ">" pasan al anterior o al siguiente.
        juego.btnMetalPrev = juego.componentesUI.crearBoton("<", "jugar");
        juego.btnMetal = juego.componentesUI.crearBoton(textoMetal(), "jugar");
        btnMetalSig = juego.componentesUI.crearBoton(">", "jugar");

        Table filaMetal = new Table();

        filaMetal.add(juego.btnMetalPrev).width(46f).height(46f).padRight(6f);
        filaMetal.add(juego.btnMetal).width(interior - 104f).height(46f);
        filaMetal.add(btnMetalSig).width(46f).height(46f).padLeft(6f);

        tarjeta.add(filaMetal).width(interior).padBottom(8f).row();

        juego.btnNoMetalPrev = juego.componentesUI.crearBoton("<", "aprender");
        juego.btnNoMetal = juego.componentesUI.crearBoton(textoNoMetal(), "aprender");
        btnNoMetalSig = juego.componentesUI.crearBoton(">", "aprender");

        Table filaNoMetal = new Table();

        filaNoMetal.add(juego.btnNoMetalPrev).width(46f).height(46f).padRight(6f);
        filaNoMetal.add(juego.btnNoMetal).width(interior - 104f).height(46f);
        filaNoMetal.add(btnNoMetalSig).width(46f).height(46f).padLeft(6f);

        tarjeta.add(filaNoMetal).width(interior).padBottom(8f).row();

        btnValencia = juego.componentesUI.crearBoton(textoValencia(), "volver");

        tarjeta.add(btnValencia).width(interior).height(40f).padBottom(12f).row();

        juego.btnMezclar = juego.componentesUI.crearBoton("MEZCLAR EN 3D", "retos");
        tarjeta.add(juego.btnMezclar).width(interior).height(54f).padBottom(8f).row();

        btnVer = juego.componentesUI.crearBoton("VER COMPUESTO", "jugar");
        TextButton btnReiniciar = juego.componentesUI.crearBoton("REINICIAR", "volver");

        Table fila = new Table();

        fila.add(btnVer).width(interior / 2f - 4f).height(44f).padRight(8f);
        fila.add(btnReiniciar).width(interior / 2f - 4f).height(44f);

        tarjeta.add(fila).width(interior).padBottom(12f).row();

        juego.labEstado = juego.componentesUI.crearParrafo(juego.estadoMezcla, "texto", 1.3f);

        tarjeta.add(juego.labEstado).width(interior).padBottom(10f).row();

        // El resultado y la explicación van en una franja grande debajo de la escena 3D.
        labResultado = juego.componentesUI.crearParrafo(juego.bonita(juego.resultadoExperimento), "ok", 1.5f);
        labExplicacion = juego.componentesUI.crearParrafo(juego.bonita(juego.explicacionExperimento), "texto", 1.1f);

        labXP = juego.componentesUI.crearLabel("EXPERIENCIA: " + juego.estadoProgreso.textoXp(), "titulo", 0.85f);

        tarjeta.add(labXP).padBottom(10f).row();

        TextButton btnIrReacciones = juego.componentesUI.crearBoton("REACCIONES REALES", "retos");

        tarjeta.add(btnIrReacciones).width(interior).height(46f).padBottom(10f).row();

        btnIrReacciones.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.reaccionesScreen.entrarReacciones();
            }
        });

        TextButton btnIrSoluciones = juego.componentesUI.crearBoton("SOLUCIONES (MOLARIDAD)", "aprender");

        tarjeta.add(btnIrSoluciones).width(interior).height(46f).padBottom(10f).row();

        btnIrSoluciones.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.solucionesScreen.entrarSoluciones();
            }
        });

        juego.componentesUI.agregarVolver(tarjeta, interior, 46f);

        // Panel con scroll (por si la pantalla es pequeña).
        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        juego.stage.addActor(raiz);

        juego.componentesUI.agregarFranjaResultado(labResultado, labExplicacion, horizontal, panelAncho, panelAlto);

        juego.stage.setScrollFocus(scroll);

        // Eventos
        juego.btnMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarMetal(-1);
            }
        });

        juego.btnMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                abrirListaMetales();
            }
        });

        btnMetalSig.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarMetal(1);
            }
        });

        juego.btnNoMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarNoMetal(-1);
            }
        });

        juego.btnNoMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                abrirListaNoMetales();
            }
        });

        btnNoMetalSig.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarNoMetal(1);
            }
        });

        btnValencia.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarValencia();
            }
        });

        btnVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                verCompuesto();
            }
        });

        juego.btnMezclar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                iniciarMezcla();
            }
        });

        btnReiniciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                alCambiarReactivos();
            }
        });

        juego.mezclaVisual.bloquearControles(juego.mezclando);
    }
}
