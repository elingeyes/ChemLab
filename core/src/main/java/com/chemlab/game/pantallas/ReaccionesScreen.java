package com.chemlab.game.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.quimica.ReaccionesQuimicas;
import com.chemlab.game.ui.ComponentesUI;

import java.util.ArrayList;
import java.util.List;

import static com.chemlab.game.ChemLabGame.*;

/** Reacciones reales (segundo modo del laboratorio). */
public class ReaccionesScreen {

    private final ChemLabGame juego;

    public ReaccionesScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final String TXT_REAC_INICIAL = "¡Elige dos sustancias!";

    private static final String TXT_REAC_EXPLICACION =
        "Dr. Chem: Paso 2: toca GAS, SÓLIDO o NADA. Paso 3: pulsa MEZCLAR EN 3D.";

    public int reacA = 0;  // sustancia del vaso

    public int reacB = 2;  // sustancia del matraz

    public int reacPrediccion = ReaccionesQuimicas.P_NINGUNA;

    public int reacPista = 0;

    public TextButton btnPred1;

    public TextButton btnPred2;

    public TextButton btnPred3;

    public TextButton btnPista;

    /** En el modo normal siempre hay burbujas; en reacciones solo si hay gas o sólido. */
    public boolean hayEfectoMatraz() {
        return !juego.mezclaVisual.modoReacciones || juego.mezclaVisual.reacGas || juego.mezclaVisual.reacSolido;
    }

    private String textoSustancia(int i) {

        ReaccionesQuimicas.Sustancia s = ReaccionesQuimicas.get(i);

        return juego.bonita(s.nombre + " (" + s.formula + ")");
    }

    private void refrescarSustancias() {

        if (juego.btnMetal != null) {
            juego.btnMetal.setText(textoSustancia(reacA));
        }

        if (juego.btnNoMetal != null) {
            juego.btnNoMetal.setText(textoSustancia(reacB));
        }
    }

    private void refrescarPredicciones() {

        if (btnPred1 != null) {
            btnPred1.setText(reacPrediccion == ReaccionesQuimicas.P_GAS ? "[ GAS ]" : "GAS");
        }

        if (btnPred2 != null) {
            btnPred2.setText(reacPrediccion == ReaccionesQuimicas.P_SOLIDO ? "[ SÓLIDO ]" : "SÓLIDO");
        }

        if (btnPred3 != null) {
            btnPred3.setText(reacPrediccion == ReaccionesQuimicas.P_NADA ? "[ NADA ]" : "NADA");
        }

        if (btnPista != null) {
            btnPista.setText(reacPista == 0 ? "PISTA" : "PISTA (" + reacPista + "/3)");
        }
    }

    /** Deja la escena 3D lista con las dos sustancias elegidas y el resultado ya calculado. */
    private void reiniciarEscenaReaccion() {

        juego.mezclaVisual.reiniciarEscena();

        juego.mezclaVisual.modoReacciones = true;

        ReaccionesQuimicas.Resultado r = ReaccionesQuimicas.resultado(reacA, reacB);

        Color.rgb888ToColor(juego.mezclaVisual.colorA, ReaccionesQuimicas.get(reacA).color);
        Color.rgb888ToColor(juego.mezclaVisual.colorB, ReaccionesQuimicas.get(reacB).color);
        Color.rgb888ToColor(juego.mezclaVisual.colorP, r.colorLiquido);
        Color.rgb888ToColor(juego.colorSolido, r.colorSolido);

        // Con un sólido el líquido se ve turbio: se mezcla un poco con el color del sólido.
        if (r.solido) {
            juego.mezclaVisual.colorP.lerp(juego.colorSolido, 0.45f);
        }

        juego.mezclaVisual.colorMatraz.set(juego.mezclaVisual.colorB);

        juego.mezclaVisual.reacGas = r.gas;
        juego.mezclaVisual.reacSolido = r.solido;
    }

    /** Se llama al tocar "REACCIONES REALES" en el laboratorio. */
    public void entrarReacciones() {

        if (juego.mezclando) {
            return;
        }

        reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        reacPista = 0;

        reiniciarEscenaReaccion();

        juego.resultadoExperimento = TXT_REAC_INICIAL;
        juego.explicacionExperimento = TXT_REAC_EXPLICACION;

        juego.irA(Pantalla.REACCIONES);
    }

    private void cambiarSustancia(boolean esA, int paso) {

        if (juego.mezclando) {
            return;
        }

        int n = ReaccionesQuimicas.cantidad();

        int actual = esA ? reacA : reacB;
        int otra = esA ? reacB : reacA;

        int nuevo = Math.floorMod(actual + paso, n);

        // No se puede mezclar una sustancia consigo misma.
        if (nuevo == otra) {
            nuevo = Math.floorMod(nuevo + paso, n);
        }

        if (esA) {
            reacA = nuevo;
        } else {
            reacB = nuevo;
        }

        refrescarSustancias();
        alCambiarSustancias();
    }

    /** Elige una sustancia por su posición (lista desplegable). */
    private void elegirSustancia(boolean esA, int indice) {

        if (juego.mezclando) {
            return;
        }

        int actual = esA ? reacA : reacB;
        int otra = esA ? reacB : reacA;

        // Tocar la que ya estaba elegida no reinicia nada.
        if (indice == actual) {
            return;
        }

        // No se puede mezclar una sustancia consigo misma.
        if (indice == otra) {
            juego.drChem.decir(ReaccionesQuimicas.get(indice).nombre
                + " ya está en " + (esA ? "el matraz" : "el vaso") + ". Elige una sustancia distinta.");
            return;
        }

        if (esA) {
            reacA = indice;
        } else {
            reacB = indice;
        }

        refrescarSustancias();
        alCambiarSustancias();
    }

    private void abrirListaSustancias(final boolean esA) {

        if (juego.mezclando) {
            return;
        }

        List<String> nombres = new ArrayList<>();

        for (int i = 0; i < ReaccionesQuimicas.cantidad(); i++) {
            ReaccionesQuimicas.Sustancia s = ReaccionesQuimicas.get(i);
            nombres.add(s.nombre + " (" + s.formula + ")");
        }

        juego.componentesUI.abrirSelector(
            esA ? "SUSTANCIA DEL VASO" : "SUSTANCIA DEL MATRAZ",
            nombres,
            esA ? reacA : reacB,
            new ComponentesUI.AlElegir() {
                @Override
                public void elegir(int indice) {
                    elegirSustancia(esA, indice);
                }
            });
    }

    private void alCambiarSustancias() {

        reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        reacPista = 0;

        reiniciarEscenaReaccion();

        juego.resultadoExperimento = TXT_REAC_INICIAL;
        juego.explicacionExperimento = "Dr. Chem: Elegiste "
            + ReaccionesQuimicas.get(reacA).nombre.toLowerCase() + " y "
            + ReaccionesQuimicas.get(reacB).nombre.toLowerCase()
            + ". Paso 2: ¿qué crees que pasará? Toca GAS, SÓLIDO o NADA.";

        juego.drChem.decir("Elegiste " + ReaccionesQuimicas.get(reacA).nombre.toLowerCase() + " y "
            + ReaccionesQuimicas.get(reacB).nombre.toLowerCase()
            + ". Paso 2: ¿qué crees que pasará? Toca GAS, SÓLIDO o NADA.");

        juego.laboratorioScreen.mostrarResultado();
        refrescarPredicciones();
    }

    private void elegirPrediccion(int prediccion) {

        if (juego.mezclando) {
            return;
        }

        reacPrediccion = (reacPrediccion == prediccion) ? ReaccionesQuimicas.P_NINGUNA : prediccion;

        refrescarPredicciones();
    }

    private void darPista() {

        if (juego.mezclando) {
            return;
        }

        reacPista = Math.min(reacPista + 1, 3);

        String pista = ReaccionesQuimicas.pista(reacA, reacB, reacPista);

        juego.drChem.decir("Pista " + reacPista + ": " + pista);

        // La pista se muestra en la franja grande debajo de la escena 3D, donde sí se ve.
        juego.resultadoExperimento = "PISTA " + reacPista + " DE 3";
        juego.explicacionExperimento = "Dr. Chem: " + pista;
        juego.laboratorioScreen.mostrarResultado();

        if (juego.componentesUI.labTituloFranja != null) {
            juego.componentesUI.labTituloFranja.setText("PISTA");
        }

        refrescarPredicciones();
    }

    /** Agitar el dispositivo (sensor) equivale a pulsar el botón de mezclar. */
    public void mezclarPorSensor() {
        iniciarMezclaReaccion();
    }

    private void iniciarMezclaReaccion() {

        if (juego.mezclando) {
            return;
        }

        reiniciarEscenaReaccion();

        juego.resultadoExperimento = "Mezclando...";
        juego.explicacionExperimento = "Dr. Chem: Observa con atención qué pasa.";
        juego.laboratorioScreen.mostrarResultado();

        juego.mezclando = true;
        juego.mezclaVisual.tiempoMezcla = 0f;

        juego.drChem.decir("¡Observa con atención!");

        juego.mezclaVisual.bloquearControles(true);
    }

    private String nombrePrediccion() {

        switch (reacPrediccion) {
            case ReaccionesQuimicas.P_GAS:
                return "gas";
            case ReaccionesQuimicas.P_SOLIDO:
                return "un sólido";
            default:
                return "ningún cambio visible";
        }
    }

    /** Se llama cuando termina la animación de una reacción real. */
    public void terminarReaccion() {

        ReaccionesQuimicas.Resultado r = ReaccionesQuimicas.resultado(reacA, reacB);

        String clave = ReaccionesQuimicas.clave(reacA, reacB);

        boolean nueva = r.hayReaccion && juego.estadoProgreso.reaccionesDescubiertas.add(clave);

        StringBuilder texto = new StringBuilder("Dr. Chem: ");
        texto.append(r.explicacion);

        if (r.calor) {
            texto.append(" (Calor: el recipiente se sentiría tibio.)");
        }

        if (reacPrediccion != ReaccionesQuimicas.P_NINGUNA) {

            if (ReaccionesQuimicas.acierta(reacA, reacB, reacPrediccion)) {

                texto.append("\n¡Acertaste tu predicción!");

                if (juego.estadoProgreso.reaccionesAcertadas.add(clave)) {
                    juego.estadoProgreso.ganarXp(3);
                }

            } else {

                texto.append("\nTu predicción: ").append(nombrePrediccion())
                    .append(". Lo que se ve: ").append(ReaccionesQuimicas.queSeVe(reacA, reacB))
                    .append(". ¡Equivocarse también enseña!");
            }
        }

        if (reacPrediccion == ReaccionesQuimicas.P_NINGUNA) {
            texto.append("\nConsejo: la próxima vez adivina antes de mezclar y gana +3 XP.");
        }

        if (nueva) {
            juego.estadoProgreso.ganarXp(5);
        }

        juego.resultadoExperimento = r.hayReaccion ? r.ecuacion : "Sin cambio visible";
        juego.explicacionExperimento = texto.toString();

        juego.laboratorioScreen.mostrarResultado();

        if (r.hayReaccion) {
            juego.drChem.decir("¡Reacción real! Se ve: " + ReaccionesQuimicas.queSeVe(reacA, reacB) + ".");
        } else {
            juego.drChem.decir("Aquí no pasa nada visible. ¡Saber qué NO reacciona también es ciencia!");
        }

        juego.estadoProgreso.guardarProgreso();
        juego.gestorLogros.revisarLogros();
    }

    public void construirReacciones() {

        juego.stage.clear();

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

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

        if (juego.ultimaPantallaDr != Pantalla.REACCIONES) {
            juego.ultimaPantallaDr = Pantalla.REACCIONES;
            juego.drChem.decir("¡Hola! Aquí juntas dos líquidos y ves qué pasa de verdad. No necesitas saber química: ¡adivina! Toca EJEMPLO FÁCIL para empezar.");
        }

        tarjeta.add(juego.componentesUI.crearLabel("REACCIONES REALES", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(juego.drChem.crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(
                "¿CÓMO SE JUEGA?\nJuntas dos líquidos y ves qué pasa. Antes de mezclar, adivina:\n"
                    + "GAS = salen burbujas\nSÓLIDO = algo cae al fondo\nNADA = no se ve ningún cambio\n"
                    + "Si te equivocas no pasa nada: ¡así se aprende!\nToca el nombre de una sustancia para ver la lista. Arrastra sobre la escena 3D para girarla.",
                "detalle"))
            .width(interior)
            .padBottom(10f).row();

        TextButton btnEjemplo = juego.componentesUI.crearBoton("EJEMPLO FÁCIL", "jugar");

        tarjeta.add(btnEjemplo).width(interior).height(44f).padBottom(12f).row();

        tarjeta.add(juego.componentesUI.crearLabel("1. ELIGE DOS SUSTANCIAS", "titulo", 0.9f)).padBottom(6f).row();

        tarjeta.add(juego.componentesUI.crearLabel("Va en el vaso:", "detalle", 0.9f)).padBottom(3f).row();

        // Sustancia del vaso
        juego.btnMetalPrev = juego.componentesUI.crearBoton("<", "jugar");
        juego.btnMetal = juego.componentesUI.crearBoton(textoSustancia(reacA), "jugar");
        juego.laboratorioScreen.btnMetalSig = juego.componentesUI.crearBoton(">", "jugar");

        Table filaA = new Table();

        filaA.add(juego.btnMetalPrev).width(46f).height(46f).padRight(6f);
        filaA.add(juego.btnMetal).width(interior - 104f).height(46f);
        filaA.add(juego.laboratorioScreen.btnMetalSig).width(46f).height(46f).padLeft(6f);

        tarjeta.add(filaA).width(interior).padBottom(8f).row();

        // Sustancia del matraz
        tarjeta.add(juego.componentesUI.crearLabel("Va en el matraz:", "detalle", 0.9f)).padBottom(3f).row();

        juego.btnNoMetalPrev = juego.componentesUI.crearBoton("<", "aprender");
        juego.btnNoMetal = juego.componentesUI.crearBoton(textoSustancia(reacB), "aprender");
        juego.laboratorioScreen.btnNoMetalSig = juego.componentesUI.crearBoton(">", "aprender");

        Table filaB = new Table();

        filaB.add(juego.btnNoMetalPrev).width(46f).height(46f).padRight(6f);
        filaB.add(juego.btnNoMetal).width(interior - 104f).height(46f);
        filaB.add(juego.laboratorioScreen.btnNoMetalSig).width(46f).height(46f).padLeft(6f);

        tarjeta.add(filaB).width(interior).padBottom(12f).row();

        // Predicción
        tarjeta.add(juego.componentesUI.crearLabel("2. ADIVINA QUÉ PASARÁ", "titulo", 0.9f)).padBottom(6f).row();

        btnPred1 = juego.componentesUI.crearBoton("GAS", "volver");
        btnPred2 = juego.componentesUI.crearBoton("SÓLIDO", "volver");
        btnPred3 = juego.componentesUI.crearBoton("NADA", "volver");

        float anchoPred = (interior - 16f) / 3f;

        Table filaPred = new Table();

        filaPred.add(btnPred1).width(anchoPred).height(42f).padRight(8f);
        filaPred.add(btnPred2).width(anchoPred).height(42f).padRight(8f);
        filaPred.add(btnPred3).width(anchoPred).height(42f);

        tarjeta.add(filaPred).width(interior).padBottom(8f).row();

        btnPista = juego.componentesUI.crearBoton("PISTA", "volver");

        tarjeta.add(btnPista).width(interior).height(40f).padBottom(12f).row();

        tarjeta.add(juego.componentesUI.crearLabel("3. MEZCLA Y COMPARA", "titulo", 0.9f)).padBottom(6f).row();

        juego.btnMezclar = juego.componentesUI.crearBoton("MEZCLAR EN 3D", "retos");

        tarjeta.add(juego.btnMezclar).width(interior).height(54f).padBottom(8f).row();

        TextButton btnReiniciar = juego.componentesUI.crearBoton("REINICIAR", "volver");

        tarjeta.add(btnReiniciar).width(interior).height(40f).padBottom(12f).row();

        juego.labEstado = juego.componentesUI.crearParrafo(juego.estadoMezcla, "texto", 1.3f);

        tarjeta.add(juego.labEstado).width(interior).padBottom(10f).row();

        // El resultado y la explicación van en una franja grande debajo de la escena 3D.
        juego.laboratorioScreen.labResultado = juego.componentesUI.crearParrafo(juego.bonita(juego.resultadoExperimento), "ok", 1.5f);
        juego.laboratorioScreen.labExplicacion = juego.componentesUI.crearParrafo(juego.bonita(juego.explicacionExperimento), "texto", 1.1f);

        juego.laboratorioScreen.labXP = juego.componentesUI.crearLabel("EXPERIENCIA: " + juego.estadoProgreso.textoXp(), "titulo", 0.85f);

        tarjeta.add(juego.laboratorioScreen.labXP).padBottom(10f).row();

        TextButton btnCompuestos = juego.componentesUI.crearBoton("LABORATORIO DE COMPUESTOS", "jugar");

        tarjeta.add(btnCompuestos).width(interior).height(46f).padBottom(10f).row();

        juego.componentesUI.agregarVolver(tarjeta, interior, 46f);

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

        juego.componentesUI.agregarFranjaResultado(juego.laboratorioScreen.labResultado,
            juego.laboratorioScreen.labExplicacion, horizontal, panelAncho, panelAlto);

        juego.stage.setScrollFocus(scroll);

        // Eventos
        juego.btnMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(true, -1);
            }
        });

        juego.btnMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                abrirListaSustancias(true);
            }
        });

        juego.laboratorioScreen.btnMetalSig.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(true, 1);
            }
        });

        juego.btnNoMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(false, -1);
            }
        });

        juego.btnNoMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                abrirListaSustancias(false);
            }
        });

        juego.laboratorioScreen.btnNoMetalSig.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(false, 1);
            }
        });

        btnPred1.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_GAS);
            }
        });

        btnPred2.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_SOLIDO);
            }
        });

        btnPred3.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_NADA);
            }
        });

        btnEjemplo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (juego.mezclando) {
                    return;
                }

                reacA = 0;
                reacB = 2;

                refrescarSustancias();
                alCambiarSustancias();

                juego.drChem.decir("Ejemplo: ácido con bicarbonato, como cuando algo hace espuma en la cocina. "
                    + "Paso 2: ¿qué crees que pasará? Toca GAS, SÓLIDO o NADA.");
            }
        });

        btnPista.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                darPista();
            }
        });

        juego.btnMezclar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                iniciarMezclaReaccion();
            }
        });

        btnReiniciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!juego.mezclando) {
                    alCambiarSustancias();
                }
            }
        });

        btnCompuestos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!juego.mezclando) {
                    juego.laboratorioScreen.alCambiarReactivos();
                    juego.irA(Pantalla.LABORATORIO);
                }
            }
        });

        refrescarPredicciones();
        juego.mezclaVisual.bloquearControles(juego.mezclando);
    }
}
