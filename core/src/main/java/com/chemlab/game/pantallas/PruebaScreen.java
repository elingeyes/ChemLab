package com.chemlab.game.pantallas;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.escritura.PizarraEscritura;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.quimica.TablaPeriodica;

import java.util.ArrayList;
import java.util.List;

import static com.chemlab.game.ChemLabGame.*;

/** Prueba del capítulo 1 (símbolos de los elementos). */
public class PruebaScreen {

    private final ChemLabGame juego;

    public PruebaScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    // Prueba del capítulo 1: cada vez se arman 10 preguntas distintas al azar
    // con 30 elementos comunes (símbolo -> nombre y nombre -> símbolo).
    private static final int NUM_PREGUNTAS_PRUEBA = 10;

    private static final String[] ELEMENTOS_PRUEBA = {
        "H", "He", "Li", "B", "C", "N", "O", "F", "Ne", "Na",
        "Mg", "Al", "Si", "P", "S", "Cl", "K", "Ca", "Fe", "Ni",
        "Cu", "Zn", "Br", "Ag", "Sn", "I", "Ba", "Au", "Hg", "Pb"
    };

    private final String[] quizPregunta = new String[NUM_PREGUNTAS_PRUEBA];

    private final String[][] quizOpciones = new String[NUM_PREGUNTAS_PRUEBA][4];

    private final String[] quizCorrecta = new String[NUM_PREGUNTAS_PRUEBA];

    private final String[] quizCuriosidad = new String[NUM_PREGUNTAS_PRUEBA];

    // Estado de la prueba
    private int quizIndice = 0;

    private int quizPuntos = 0;

    private int quizSeleccion = -1;

    private int quizXpGanado = 0;

    private boolean quizRespondida = false;

    // Escritura a mano: qué preguntas piden un símbolo, si la respuesta fue correcta y qué se leyó.
    private final boolean[] quizPideSimbolo = new boolean[NUM_PREGUNTAS_PRUEBA];

    private boolean quizAcierto = false;

    private String quizEscrito = null;

    // Si la escritura falla por un problema técnico, esa pregunta vuelve a usar opciones.
    private final boolean[] quizOpcionesLibres = new boolean[NUM_PREGUNTAS_PRUEBA];

    public void iniciarPrueba() {

        quizIndice = 0;
        quizPuntos = 0;
        quizSeleccion = -1;
        quizRespondida = false;
        quizXpGanado = 0;
        quizAcierto = false;
        quizEscrito = null;
        java.util.Arrays.fill(quizOpcionesLibres, false);

        // Si se puede escribir a mano, el modelo se baja mientras el estudiante responde.
        if (juego.pizarraEscritura.disponible()) {
            juego.reconocedor.prepararModelo();
        }

        generarPrueba();

        juego.irA(Pantalla.PRUEBA);
    }

    private String nombreElementoPrueba(String simbolo) {

        Elemento e = TablaPeriodica.buscar(simbolo);

        return e != null ? e.getNombre() : simbolo;
    }

    /** Dato curioso para los símbolos que vienen del latín o del griego. */
    private String curiosidadSimbolo(String simbolo) {

        switch (simbolo) {
            case "Au": return "Dato: Au viene del latín aurum, que significa oro.";
            case "Ag": return "Dato: Ag viene del latín argentum, que significa plata.";
            case "Fe": return "Dato: Fe viene del latín ferrum, que significa hierro.";
            case "Cu": return "Dato: Cu viene del latín cuprum, que significa cobre.";
            case "Na": return "Dato: Na viene del latín natrium, que significa sodio.";
            case "K": return "Dato: K viene del latín kalium, que significa potasio.";
            case "Pb": return "Dato: Pb viene del latín plumbum, que significa plomo.";
            case "Sn": return "Dato: Sn viene del latín stannum, que significa estaño.";
            case "Hg": return "Dato: Hg viene del griego hydrargyrum, que significa plata líquida.";
            default: return null;
        }
    }

    /** Arma 10 preguntas nuevas: elementos distintos, tipo y posición de la respuesta al azar. */
    private void generarPrueba() {

        int n = ELEMENTOS_PRUEBA.length;

        int[] orden = new int[n];

        for (int i = 0; i < n; i++) {
            orden[i] = i;
        }

        for (int i = n - 1; i > 0; i--) {
            int j = MathUtils.random(i);
            int t = orden[i];
            orden[i] = orden[j];
            orden[j] = t;
        }

        for (int q = 0; q < NUM_PREGUNTAS_PRUEBA; q++) {

            String simbolo = ELEMENTOS_PRUEBA[orden[q]];
            String nombre = nombreElementoPrueba(simbolo);

            boolean pideSimbolo = MathUtils.randomBoolean();

            quizPideSimbolo[q] = pideSimbolo;

            quizPregunta[q] = pideSimbolo
                ? "¿Cuál es el símbolo de " + nombre + "?"
                : "¿Qué elemento tiene el símbolo " + simbolo + "?";

            quizCorrecta[q] = pideSimbolo ? simbolo : nombre;
            quizCuriosidad[q] = curiosidadSimbolo(simbolo);

            // Respuestas falsas: hasta 2 parecidas (misma letra inicial) y el resto al azar.
            ArrayList<String> parecidos = new ArrayList<>();
            ArrayList<String> resto = new ArrayList<>();

            for (int i = 0; i < n; i++) {

                String otro = ELEMENTOS_PRUEBA[i];

                if (otro.equals(simbolo)) {
                    continue;
                }

                if (otro.charAt(0) == simbolo.charAt(0)) {
                    parecidos.add(otro);
                } else {
                    resto.add(otro);
                }
            }

            java.util.Collections.shuffle(parecidos);

            ArrayList<String> falsos = new ArrayList<>();

            for (int i = 0; i < parecidos.size() && falsos.size() < 2; i++) {
                falsos.add(parecidos.get(i));
            }

            ArrayList<String> sobran = new ArrayList<>();

            for (int i = 2; i < parecidos.size(); i++) {
                sobran.add(parecidos.get(i));
            }

            sobran.addAll(resto);
            java.util.Collections.shuffle(sobran);

            for (int i = 0; i < sobran.size() && falsos.size() < 3; i++) {
                falsos.add(sobran.get(i));
            }

            int posCorrecta = MathUtils.random(3);
            int k = 0;

            for (int slot = 0; slot < 4; slot++) {

                if (slot == posCorrecta) {
                    quizOpciones[q][slot] = quizCorrecta[q];
                } else {
                    String f = falsos.get(k++);
                    quizOpciones[q][slot] = pideSimbolo ? f : nombreElementoPrueba(f);
                }
            }
        }
    }

    /**
     * Respuesta escrita a mano. El reconocedor da varias lecturas posibles: se acepta si alguna
     * coincide con el símbolo. No se distinguen mayúsculas porque a mano C y c (o O y o) se ven iguales.
     */
    private void responderEscrito(List<String> candidatos, String correcta) {

        if (quizRespondida || candidatos == null || candidatos.isEmpty()) {
            return;
        }

        quizRespondida = true;
        quizSeleccion = -1;
        quizAcierto = false;
        quizEscrito = candidatos.get(0).trim();

        for (String candidato : candidatos) {

            if (candidato.replaceAll("\\s+", "").equalsIgnoreCase(correcta)) {
                quizAcierto = true;
                quizEscrito = correcta;
                break;
            }
        }

        if (quizAcierto) {
            quizPuntos++;
        }

        juego.reconstruirSinAnimar();
    }

    public void construirPrueba() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float ancho = Math.min(
            650f,
            juego.stage.getViewport().getWorldWidth() - 32f
        );

        float interior = ancho - 44f;

        Table tarjeta = juego.componentesUI.crearTarjeta();

        // ---------- PANTALLA FINAL ----------
        if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {

            tarjeta.add(
                juego.componentesUI.crearLabel("¡PRUEBA TERMINADA!", "titulo", 1.8f)
            ).padBottom(20f).row();

            tarjeta.add(
                juego.componentesUI.crearLabel(
                    "PUNTUACION: " + quizPuntos + " / " + NUM_PREGUNTAS_PRUEBA,
                    "titulo",
                    1.5f
                )
            ).padBottom(15f).row();

            tarjeta.add(
                juego.componentesUI.crearParrafo(
                    quizPuntos == NUM_PREGUNTAS_PRUEBA
                        ? "¡Excelente! Dominas los símbolos químicos."
                        : "¡Buen trabajo, aprendiz! Sigue practicando.",
                    "texto"
                )
            ).width(interior).padBottom(12f).row();

            if (quizXpGanado > 0) {
                tarjeta.add(
                    juego.componentesUI.crearLabel("+" + quizXpGanado + " XP", "titulo", 1.2f)
                ).padBottom(12f).row();
            }

            TextButton repetir = juego.componentesUI.crearBoton("REPETIR PRUEBA", "jugar");

            repetir.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    iniciarPrueba();
                }
            });

            tarjeta.add(repetir)
                .width(interior)
                .height(55f)
                .padBottom(10f)
                .row();

            TextButton volver = juego.componentesUI.crearBoton("VOLVER A APRENDER", "volver");

            volver.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    juego.irA(Pantalla.APRENDER);
                }
            });

            tarjeta.add(volver)
                .width(interior)
                .height(50f)
                .row();

            juego.componentesUI.colocarCentrado(tarjeta, ancho);
            return;
        }

        // ---------- PREGUNTA ----------
        final String correcta = quizCorrecta[quizIndice];

        tarjeta.add(
            juego.componentesUI.crearLabel("PRUEBA DE ELEMENTOS", "titulo", 1.7f)
        ).padBottom(15f).row();

        tarjeta.add(
            juego.componentesUI.crearLabel(
                "Pregunta " + (quizIndice + 1) + " de " + NUM_PREGUNTAS_PRUEBA,
                "titulo",
                1.1f
            )
        ).padBottom(15f).row();

        tarjeta.add(
            juego.componentesUI.crearParrafo(quizPregunta[quizIndice], "texto")
        ).width(interior).padBottom(20f).row();

        tarjeta.add(
            juego.componentesUI.crearLabel("Puntos: " + quizPuntos, "titulo", 1.1f)
        ).padBottom(15f).row();

        // En las preguntas que piden un símbolo NO hay opciones: hay que escribirlo a mano.
        // (Si el teléfono no puede leer escritura, o falla, se usan las opciones de siempre.)
        final boolean escribirObligatorio = quizPideSimbolo[quizIndice]
            && !quizOpcionesLibres[quizIndice]
            && juego.pizarraEscritura.disponible();

        for (int i = 0; i < 4 && !escribirObligatorio; i++) {

            final int indice = i;
            final String opcion = quizOpciones[quizIndice][i];

            // Tras responder: la correcta en verde y la elegida mal en naranja.
            String estilo = "jugar";

            if (quizRespondida) {
                if (opcion.equals(correcta)) {
                    estilo = "aprender";
                } else if (i == quizSeleccion) {
                    estilo = "retos";
                }
            }

            TextButton boton = juego.componentesUI.crearBoton(opcion, estilo);

            boton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (quizRespondida) {
                        return;
                    }

                    quizRespondida = true;
                    quizSeleccion = indice;

                    quizEscrito = null;
                    quizAcierto = quizOpciones[quizIndice][indice].equals(correcta);

                    if (quizAcierto) {
                        quizPuntos++;
                    }

                    juego.reconstruirSinAnimar();
                }
            });

            tarjeta.add(boton)
                .width(interior)
                .height(48f)
                .padBottom(8f)
                .row();
        }

        if (escribirObligatorio && !quizRespondida) {

            final String pregunta = quizPregunta[quizIndice];
            final int numPregunta = quizIndice;

            TextButton escribir = juego.componentesUI.crearBoton("ESCRIBIR EL SÍMBOLO", "jugar");

            escribir.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    juego.pizarraEscritura.abrir(
                        "ESCRIBE EL SÍMBOLO",
                        pregunta,
                        new PizarraEscritura.AlTerminar() {
                            @Override
                            public void listo(List<String> candidatos) {
                                responderEscrito(candidatos, correcta);
                            }
                        },
                        new Runnable() {
                            @Override
                            public void run() {
                                quizOpcionesLibres[numPregunta] = true;
                                juego.reconstruirSinAnimar();
                            }
                        }
                    );
                }
            });

            tarjeta.add(escribir)
                .width(interior)
                .height(56f)
                .padTop(4f)
                .row();
        }

        if (quizRespondida) {

            boolean acierto = quizAcierto;

            tarjeta.add(
                juego.componentesUI.crearParrafo(
                    (quizEscrito != null ? "Leí: " + quizEscrito + "\n" : "")
                        + (acierto
                        ? "¡CORRECTO! Ganaste un punto."
                        : "Incorrecto. La respuesta correcta es: " + correcta)
                        + (quizCuriosidad[quizIndice] != null ? "\n" + quizCuriosidad[quizIndice] : ""),
                    "texto"
                )
            ).width(interior).padTop(10f).row();

            TextButton siguiente = juego.componentesUI.crearBoton(
                quizIndice == NUM_PREGUNTAS_PRUEBA - 1
                    ? "VER RESULTADO"
                    : "SIGUIENTE PREGUNTA",
                "jugar"
            );

            siguiente.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    quizIndice++;
                    quizRespondida = false;
                    quizSeleccion = -1;
                    quizEscrito = null;
                    quizAcierto = false;

                    if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {
                        // Solo se gana XP si se mejora el mejor puntaje.
                        quizXpGanado = Math.max(0, quizPuntos - juego.estadoProgreso.quizMejor) * 3;
                        juego.estadoProgreso.quizMejor = Math.max(juego.estadoProgreso.quizMejor, quizPuntos);
                        juego.estadoProgreso.ganarXp(quizXpGanado);
                    }

                    juego.reconstruir();

                    if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {
                        juego.gestorLogros.revisarLogros();
                    }
                }
            });

            tarjeta.add(siguiente)
                .width(interior)
                .height(50f)
                .padTop(12f)
                .row();
        }

        juego.componentesUI.colocarCentrado(tarjeta, ancho);
    }
}
