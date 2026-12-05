package com.chemlab.game.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.quimica.SolucionesQuimicas;

import static com.chemlab.game.ChemLabGame.*;

/** Soluciones: molaridad y diluciones. */
public class SolucionesScreen {

    private final ChemLabGame juego;

    public SolucionesScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final String[][] SOL_LECCION = {
        {
            "1. ¿QUÉ ES UNA SOLUCIÓN?",
            "Una solución es una mezcla donde todo se ve igual en todas partes, como el agua con sal.\n\n"
                + "El SOLUTO es lo que se disuelve (la sal).\n"
                + "El DISOLVENTE es donde se disuelve (el agua).\n\n"
                + "Mira el vaso: cuanto más color, más soluto hay en el mismo volumen. "
                + "Eso es estar más CONCENTRADA."
        },
        {
            "2. ¿QUÉ ES UN MOL?",
            "Las partículas son tan pequeñas que se cuentan en paquetes gigantes. "
                + "Un MOL es un paquete de 6,02 x 10^23 partículas, igual que una docena es un paquete de 12.\n\n"
                + "Cada sustancia pesa distinto por mol. Ese peso se llama MASA MOLAR.\n"
                + "Ejemplo: 1 mol de NaCl pesa 58,5 g."
        },
        {
            "3. ¿QUÉ ES LA MOLARIDAD?",
            "La molaridad (M) dice cuántos moles hay en cada litro de solución:\n\n"
                + "M = moles ÷ litros\n\n"
                + "Si disuelves 1 mol de NaCl y completas 1 litro, tienes una solución 1 M.\n"
                + "Si completas solo medio litro, hay más soluto en menos agua: queda 2 M, más concentrada."
        },
        {
            "4. EJEMPLO PASO A PASO",
            "Reto: preparar 500 mL de NaOH 0,2 M.\n\n"
                + "Paso 1: moles = M × litros = 0,2 × 0,5 = 0,1 mol.\n"
                + "Paso 2: gramos = moles × masa molar = 0,1 × 40 = 4 g.\n\n"
                + "Pesas 4 g de NaOH, los disuelves en agua y completas hasta 500 mL. ¡Listo!\n\n"
                + "Ahora te voy a guiar con preguntas. Si te equivocas, te explico por qué."
        }
    };

    private static final int SOL_ACIERTOS_PARA_SUBIR = 3;

    public int solModo = 0;  // 0 = lección, 1 = retos

    public int solPagina = 0;

    public int solNivel = 1;

    public int solRacha = 0;

    public SolucionesQuimicas.Desafio solDesafio;

    private SolucionesQuimicas.Paso[] solPasos;

    private int solPaso = 0;

    private int solErrores = 0;

    private final boolean[] solMalas = new boolean[3];

    public boolean solResuelto = false;

    private String solMensaje = "";

    private final Color solTmp = new Color();

    private final Color solPalido = new Color(0.80f, 0.90f, 0.95f, 1f);

    private final Color solTmpA = new Color();

    private final Color solTmpB = new Color();

    private Label solLabNivel;

    private Label solLabEnunciado;

    private Label solLabPaso;

    private Label solLabPregunta;

    private Label solLabFormula;

    private Label solLabMensaje;

    private Label solLabEstad;

    private final TextButton[] solBtnNivel = new TextButton[4];

    private final TextButton[] solBtnOpcion = new TextButton[3];

    private TextButton solBtnSiguiente;

    private String consejoSol() {

        switch (solNivel) {
            case 1:
                return "Nivel 1: un litro de solución. Sigue los 2 pasos y usa la fórmula que te muestro.";
            case 2:
                return "Nivel 2: ahora el volumen no es un litro. ¡Pasa los mL a litros!";
            default:
                return "Nivel 3: diluciones. Al agregar agua, los moles de soluto no cambian.";
        }
    }

    private void nuevoDesafioSol() {

        java.util.Random azar = new java.util.Random();

        solDesafio = SolucionesQuimicas.aleatorio(solNivel, azar);
        solPasos = SolucionesQuimicas.pasos(solDesafio, azar);

        solPaso = 0;
        solErrores = 0;
        solResuelto = false;

        for (int i = 0; i < 3; i++) {
            solMalas[i] = false;
        }

        solMensaje = "Elige la respuesta que crees correcta.";

        juego.drChem.decir(consejoSol());
    }

    /** Se llama al tocar "SOLUCIONES" en el laboratorio. */
    public void entrarSoluciones() {

        if (juego.mezclando) {
            return;
        }

        juego.mezclaVisual.reiniciarEscena();

        solModo = juego.estadoProgreso.solVioLeccion ? 1 : 0;
        solPagina = 0;

        if (solDesafio == null) {
            nuevoDesafioSol();
        }

        juego.irA(Pantalla.SOLUCIONES);
    }

    private void elegirOpcionSol(int indice) {

        if (solResuelto || solModo != 1 || solMalas[indice]) {
            return;
        }

        SolucionesQuimicas.Paso p = solPasos[solPaso];

        if (indice == p.correcta) {

            if (solPaso == 0) {

                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndSoltar);

                solMensaje = p.explicacionCorrecta;
                solPaso = 1;

                for (int i = 0; i < 3; i++) {
                    solMalas[i] = false;
                }

                juego.drChem.decir("¡Bien! Ahora el paso 2.");

            } else {

                int xp = solErrores == 0 ? 5 : (solErrores == 1 ? 3 : 1);

                solRacha = solErrores == 0 ? solRacha + 1 : 0;
                juego.estadoProgreso.solAciertos++;
                juego.estadoProgreso.aciertosSol[solNivel]++;
                solResuelto = true;

                boolean subioJugador = juego.estadoProgreso.ganarXp(xp);

                solMensaje = p.explicacionCorrecta + "\n" + solDesafio.resumenFinal()
                    + "  (+" + xp + " XP)";

                if (solNivel == juego.estadoProgreso.solNivelDes && solNivel < 3
                    && juego.estadoProgreso.aciertosSol[solNivel] >= SOL_ACIERTOS_PARA_SUBIR) {

                    juego.estadoProgreso.solNivelDes++;
                    solMensaje += "  ¡NIVEL " + juego.estadoProgreso.solNivelDes + " DESBLOQUEADO!";
                    juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);

                } else if (subioJugador) {
                    solMensaje += "  ¡Subiste al nivel " + juego.estadoProgreso.nivelJugador() + " de científico!";
                } else {
                    juego.sonidosJuego.reproducir(juego.sonidosJuego.sndOk);
                }

                juego.estadoProgreso.guardarProgreso();

                juego.drChem.decir(solErrores == 0
                    ? "¡Perfecto, sin errores! Mira cómo cambió el color del vaso."
                    : "¡Bien! La próxima vez intenta sin errores.");

                juego.gestorLogros.revisarLogros();
            }

        } else {

            solErrores++;
            solMalas[indice] = true;

            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndError);

            solMensaje = p.porque[indice] + " ¡Prueba otra opción!";

            juego.drChem.decir("No pasa nada, equivocarse enseña. Lee la fórmula y vuelve a intentar.");
        }

        actualizarSolucionUI();
    }

    private void actualizarSolucionUI() {

        if (solLabPregunta == null || solDesafio == null || solPasos == null) {
            return;
        }

        SolucionesQuimicas.Paso p = solPasos[solPaso];

        solLabEnunciado.setText(juego.bonita(solDesafio.enunciado()));

        solLabPaso.setText("PASO " + (solPaso + 1) + " DE 2");
        solLabPregunta.setText(juego.bonita(p.pregunta));
        solLabFormula.setText(juego.bonita("Fórmula: " + p.formula));
        solLabMensaje.setText(juego.bonita(solMensaje));

        solLabEstad.setText("Racha sin errores: " + solRacha + "   Resueltos: " + juego.estadoProgreso.solAciertos);

        for (int i = 0; i < 3; i++) {

            solBtnOpcion[i].setText(juego.bonita(p.opciones[i]));

            boolean bloqueada = solResuelto || solMalas[i];

            solBtnOpcion[i].setDisabled(bloqueada);
            solBtnOpcion[i].getColor().a = bloqueada ? 0.4f : 1f;
        }

        for (int i = 1; i <= 3; i++) {

            boolean abierto = i <= juego.estadoProgreso.solNivelDes;

            solBtnNivel[i].setText(!abierto ? "?" : (i == solNivel ? "[" + i + "]" : String.valueOf(i)));
            solBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == solNivel ? 1f : 0.75f);
        }

        String progreso = solNivel < 3
            ? "Aciertos: " + Math.min(juego.estadoProgreso.aciertosSol[solNivel], SOL_ACIERTOS_PARA_SUBIR)
            + " / " + SOL_ACIERTOS_PARA_SUBIR
            + (solNivel < juego.estadoProgreso.solNivelDes ? "  (superado)" : "")
            : "Aciertos: " + juego.estadoProgreso.aciertosSol[solNivel];

        solLabNivel.setText("NIVEL " + solNivel + ": "
            + (solNivel == 1 ? "Un litro" : solNivel == 2 ? "Otros volúmenes" : "Diluciones")
            + "\n" + progreso);

        solBtnSiguiente.setVisible(solResuelto);
    }

    /** Color del líquido: poco color = poco concentrada. */
    private void solColorMezcla(int soluto, float t, Color salida) {

        Color.rgb888ToColor(solTmp, SolucionesQuimicas.get(soluto).tinte);

        salida.set(solPalido).lerp(solTmp, 0.10f + 0.90f * Math.max(0f, Math.min(1f, t)));
    }

    /** Mueve el vaso y el matraz 3D (se llama cada cuadro en esta pantalla). */
    public void actualizarSolucion3D(float delta) {

        float k = Math.min(1f, delta * 5f);

        float nivelObjetivo;
        float concentracion;   // 0..1: qué tan coloreado se ve el vaso

        if (solModo == 0) {

            // Lección: la concentración sube y baja sola para que se vea la idea.
            nivelObjetivo = 0.50f;
            concentracion = 0.5f + 0.5f * MathUtils.sin(juego.tiempo * 0.8f);

            solColorMezcla(0, concentracion, solTmpA);
            solTmpB.set(solPalido);

        } else if (solDesafio != null) {

            nivelObjetivo = 0.20f + 0.55f * (float) Math.min(1.0, solDesafio.volumenMl / 1000.0);

            double escala = solDesafio.tipo == SolucionesQuimicas.PREPARAR ? 1.0 : solDesafio.stockM;

            // El vaso está vacío de soluto hasta resolver el reto; entonces toma el color final.
            concentracion = solResuelto ? (float) (solDesafio.meta / escala) : 0f;

            solColorMezcla(solDesafio.soluto, concentracion, solTmpA);

            if (solDesafio.tipo == SolucionesQuimicas.DILUIR) {
                // El matraz es la solución concentrada.
                solColorMezcla(solDesafio.soluto, 1f, solTmpB);
            } else {
                solTmpB.set(solPalido);
            }

            if (!solResuelto) {
                solTmpA.set(solPalido);
            }

        } else {
            return;
        }

        juego.mezclaVisual.nivelVaso += (nivelObjetivo - juego.mezclaVisual.nivelVaso) * k;
        juego.mezclaVisual.colorA.lerp(solTmpA, k);

        juego.mezclaVisual.nivelMatraz += (0.55f - juego.mezclaVisual.nivelMatraz) * k;
        juego.mezclaVisual.colorMatraz.lerp(solTmpB, k);
    }

    private void solIrALeccion() {

        solModo = 0;
        solPagina = 0;

        juego.reconstruirSinAnimar();
    }

    private void solTerminarLeccion() {

        juego.estadoProgreso.solVioLeccion = true;
        solModo = 1;

        juego.estadoProgreso.guardarProgreso();

        if (solDesafio == null) {
            nuevoDesafioSol();
        } else {
            juego.drChem.decir(consejoSol());
        }

        juego.reconstruirSinAnimar();
    }

    private void solCambiarPagina(int paso) {

        solPagina = MathUtils.clamp(solPagina + paso, 0, SOL_LECCION.length - 1);

        juego.drChem.decir("Lección " + (solPagina + 1) + " de " + SOL_LECCION.length + ". ¡Lee con calma!");

        juego.reconstruirSinAnimar();
    }

    public void construirSoluciones() {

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
            panelAlto = altoMundo * 0.52f;
            juego.reservaDerecha = 0f;
            juego.reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        if (solDesafio == null) {
            nuevoDesafioSol();
        }

        if (juego.ultimaPantallaDr != Pantalla.SOLUCIONES) {
            juego.ultimaPantallaDr = Pantalla.SOLUCIONES;
            juego.drChem.decir(solModo == 0
                ? "¡Soluciones! Primero una lección cortita. ¡Te va a servir para los retos!"
                : "¡Soluciones! " + consejoSol());
        }

        Table tarjeta = juego.componentesUI.crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(juego.componentesUI.crearLabel("SOLUCIONES Y MOLARIDAD", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(juego.drChem.crearBurbujaDrChem(interior)).width(interior).padBottom(10f).row();

        if (solModo == 0) {
            construirLeccionSol(tarjeta, interior);
        } else {
            construirRetosSol(tarjeta, interior);
        }

        TextButton btnCompuestos = juego.componentesUI.crearBoton("LABORATORIO DE COMPUESTOS", "jugar");

        btnCompuestos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.laboratorioScreen.alCambiarReactivos();
                juego.irA(Pantalla.LABORATORIO);
            }
        });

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

        juego.stage.setScrollFocus(scroll);

        if (solModo == 1) {
            actualizarSolucionUI();
        }
    }

    private void construirLeccionSol(Table tarjeta, float interior) {

        tarjeta.add(juego.componentesUI.crearLabel("LECCIÓN " + (solPagina + 1) + " DE " + SOL_LECCION.length, "detalle", 0.9f))
            .padBottom(4f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(juego.bonita(SOL_LECCION[solPagina][0]), "titulo"))
            .width(interior).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(juego.bonita(SOL_LECCION[solPagina][1]), "texto"))
            .width(interior).padBottom(12f).row();

        Table filaBotones = new Table();

        TextButton anterior = juego.componentesUI.crearBoton("ANTERIOR", "volver");

        boolean ultima = solPagina == SOL_LECCION.length - 1;

        TextButton siguiente = juego.componentesUI.crearBoton(ultima ? "¡A PRACTICAR!" : "SIGUIENTE", ultima ? "retos" : "aprender");

        anterior.setDisabled(solPagina == 0);
        anterior.getColor().a = solPagina == 0 ? 0.4f : 1f;

        anterior.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                solCambiarPagina(-1);
            }
        });

        siguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (solPagina == SOL_LECCION.length - 1) {
                    solTerminarLeccion();
                } else {
                    solCambiarPagina(1);
                }
            }
        });

        filaBotones.add(anterior).width(interior / 2f - 4f).height(48f).padRight(8f);
        filaBotones.add(siguiente).width(interior / 2f - 4f).height(48f);

        tarjeta.add(filaBotones).width(interior).padBottom(12f).row();
    }

    private void construirRetosSol(Table tarjeta, float interior) {

        // Niveles
        solLabNivel = juego.componentesUI.crearParrafo("", "titulo");

        tarjeta.add(solLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 12f) / 3f;

        for (int i = 1; i <= 3; i++) {

            final int nivel = i;

            solBtnNivel[i] = juego.componentesUI.crearBoton(String.valueOf(i), "jugar");

            solBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > juego.estadoProgreso.solNivelDes || nivel == solNivel) {
                        return;
                    }

                    solNivel = nivel;

                    juego.estadoProgreso.guardarProgreso();
                    nuevoDesafioSol();
                    actualizarSolucionUI();
                }
            });

            filaNivel.add(solBtnNivel[i])
                .width(anchoNivel)
                .height(40f)
                .padRight(i < 3 ? 6f : 0f);
        }

        tarjeta.add(filaNivel).width(interior).padBottom(10f).row();

        // Reto
        solLabEnunciado = juego.componentesUI.crearParrafo("", "texto", 1.4f);

        tarjeta.add(solLabEnunciado).width(interior).padBottom(10f).row();

        solLabPaso = juego.componentesUI.crearLabel("", "titulo", 1.4f);

        tarjeta.add(solLabPaso).padBottom(4f).row();

        solLabPregunta = juego.componentesUI.crearParrafo("", "texto", 1.4f);

        tarjeta.add(solLabPregunta).width(interior).padBottom(6f).row();

        solLabFormula = juego.componentesUI.crearParrafo("", "ok", 1.9f);

        tarjeta.add(juego.componentesUI.crearCajaResultado(solLabFormula, interior)).width(interior).padBottom(10f).row();

        // Opciones
        for (int i = 0; i < 3; i++) {

            final int indice = i;

            solBtnOpcion[i] = juego.componentesUI.crearBoton("", "jugar");

            solBtnOpcion[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    elegirOpcionSol(indice);
                }
            });

            tarjeta.add(solBtnOpcion[i]).width(interior).height(48f).padBottom(8f).row();
        }

        solLabMensaje = juego.componentesUI.crearParrafo("", "texto", 1.5f);

        tarjeta.add(solLabMensaje).width(interior).padTop(4f).padBottom(10f).row();

        solBtnSiguiente = juego.componentesUI.crearBoton("SIGUIENTE RETO", "aprender");

        solBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevoDesafioSol();
                actualizarSolucionUI();
            }
        });

        tarjeta.add(solBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        solLabEstad = juego.componentesUI.crearLabel("", "detalle", 0.9f);

        tarjeta.add(solLabEstad).padBottom(10f).row();

        TextButton verLeccion = juego.componentesUI.crearBoton("VER LA LECCIÓN OTRA VEZ", "volver");

        verLeccion.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                solIrALeccion();
            }
        });

        tarjeta.add(verLeccion).width(interior).height(42f).padBottom(10f).row();
    }
}
