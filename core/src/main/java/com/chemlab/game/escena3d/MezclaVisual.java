package com.chemlab.game.escena3d;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.escena3d.Escenario3D;

import static com.chemlab.game.ChemLabGame.*;

/** Lógica y animación de la mezcla en 3D (vertido, burbujas, gotas, corriente). */
public class MezclaVisual {

    private final ChemLabGame juego;

    public MezclaVisual(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final float VASO_BASE_Y = 0.2f;  // la base del vaso apoya en la mesa

    private static final float ALTO_LIQUIDO_VASO = 1.25f;  // altura del líquido con nivel = 1

    private static final float CUELLO_TOPE = CUELLO_Y + 0.55f;

    private static final float RADIO_LIQUIDO_MATRAZ = 0.575f;

    // Borde (labio) del vaso, en coordenadas locales del vaso
    private static final float LABIO_X = 0.55f;

    private static final float LABIO_Y = 1.7f;

    // Punto del espacio donde debe quedar el labio al verter
    private static final float LABIO_OBJETIVO_X = Escenario3D.MATRAZ_X - 0.05f;

    private static final float LABIO_OBJETIVO_Y = CUELLO_TOPE + 0.35f;

    private static final float ANGULO_VERTIDO_INI = 62f;

    private static final float ANGULO_VERTIDO_FIN = 82f;

    private static final float T_ACERCAR = 1.3f;

    private static final float T_VERTER = 3.4f;

    private static final float T_REGRESAR = 1.3f;

    private static final float NIVEL_VASO_INI = 0.75f;

    private static final float NIVEL_VASO_FIN = 0.04f;

    private static final float NIVEL_MATRAZ_INI = 0.40f;

    private static final float NIVEL_MATRAZ_FIN = 0.95f;

    public final float[] burbMRad = new float[NUM_BURBUJAS_MATRAZ];

    private boolean reaccionTerminada = false;

    public float tiempoMezcla = 0f;

    // Pose del vaso
    private float vasoX = VASO_X;

    private float vasoY = VASO_BASE_Y;

    private float vasoAng = 0f;

    public float nivelVaso = NIVEL_VASO_INI;

    public float nivelMatraz = NIVEL_MATRAZ_INI;

    public float envFlujo = 0f;  // intensidad del chorro (0..1)

    public float efervescencia = 0f;  // intensidad de las burbujas del matraz (0..1)

    private float flotaMatraz = 0f;

    private float temblorMatraz = 0f;

    public final Color colorA = new Color(Color.WHITE);  // reactivo del vaso

    public final Color colorB = new Color(Color.WHITE);  // reactivo del matraz

    public final Color colorP = new Color(Color.WHITE);  // producto

    public final Color colorMatraz = new Color(Color.WHITE);

    private final Matrix4 matVaso = new Matrix4();

    private final Vector3 tmpV = new Vector3();

    // REACCIONES REALES (segundo modo del laboratorio)
    public boolean modoReacciones = false;  // true mientras la mezcla en curso es una reacción real

    public boolean reacGas = false;

    public boolean reacSolido = false;

    /** Deja la escena lista con los reactivos seleccionados. */
    public void reiniciarEscena() {

        modoReacciones = false;
        reacGas = false;
        reacSolido = false;

        juego.mezclando = false;
        reaccionTerminada = false;
        tiempoMezcla = 0f;
        faseSonido = -1;

        vasoX = VASO_X;
        vasoY = VASO_BASE_Y;
        vasoAng = 0f;

        nivelVaso = NIVEL_VASO_INI;
        nivelMatraz = NIVEL_MATRAZ_INI;

        envFlujo = 0f;
        efervescencia = 0f;

        colorA.set(juego.laboratorioScreen.colorElemento(juego.laboratorioScreen.listaMetales.get(juego.laboratorioScreen.indiceMetal)));
        colorB.set(juego.laboratorioScreen.colorElemento(juego.laboratorioScreen.listaNoMetales.get(juego.laboratorioScreen.indiceNoMetal)));
        colorP.set(colorA).lerp(colorB, 0.5f).lerp(Color.WHITE, 0.40f);
        colorMatraz.set(colorB);

        setEstado("Listo para mezclar.");
        bloquearControles(false);
    }

    public void setEstado(String texto) {

        if (!texto.equals(juego.estadoMezcla)) {
            juego.estadoMezcla = texto;

            if (juego.labEstado != null) {
                juego.labEstado.setText(texto);
            }
        }
    }

    public void bloquearControles(boolean bloqueado) {

        TextButton[] botones = {juego.btnMetal, juego.btnNoMetal, juego.btnMetalPrev, juego.btnNoMetalPrev, juego.laboratorioScreen.btnMetalSig, juego.laboratorioScreen.btnNoMetalSig, juego.laboratorioScreen.btnValencia, juego.laboratorioScreen.btnVer, juego.btnMezclar,
            juego.reaccionesScreen.btnPred1, juego.reaccionesScreen.btnPred2, juego.reaccionesScreen.btnPred3, juego.reaccionesScreen.btnPista};

        for (TextButton boton : botones) {
            if (boton != null) {
                boton.setDisabled(bloqueado);
                boton.getColor().a = bloqueado ? 0.5f : 1f;
            }
        }
    }

    /**
     * Posición de la base del vaso para que su labio quede sobre el matraz,
     * con una inclinación dada (en grados).
     */
    private void poseVertido(float grados, Vector3 salida) {

        float r = grados * MathUtils.degreesToRadians;
        float c = MathUtils.cos(r);
        float s = MathUtils.sin(r);

        // Posición del labio al girar el vaso "grados" hacia la derecha.
        float dx = LABIO_X * c + LABIO_Y * s;
        float dy = -LABIO_X * s + LABIO_Y * c;

        salida.set(LABIO_OBJETIVO_X - dx, LABIO_OBJETIVO_Y - dy, 0f);
    }

    /** Avanza la animación: acercar, verter (con reacción) y regresar. */
    // Fase de la mezcla cuyo sonido ya sonó (-1 = ninguna).
    private int faseSonido = -1;

    private void sonarFase(int fase) {

        if (faseSonido >= fase) return;

        faseSonido = fase;

        com.chemlab.game.audio.Sonidos so = juego.sonidosJuego;

        if (fase == 0) {

            so.reproducir(so.sndVidrio, 0.7f);

        } else if (fase == 1) {

            so.reproducir(so.sndVerter, 0.8f);

            if (juego.reaccionesScreen.hayEfectoMatraz()) {
                so.reproducir(modoReacciones && reacGas ? so.sndEfervescencia : so.sndBurbujas, 0.6f);
            }

        } else if (fase == 2) {

            so.reproducir(so.sndVidrio, 0.5f);
        }
    }

    private void actualizarMezcla(float delta) {

        float objetivoEfer = 0f;
        float objetivoFlujo = 0f;

        if (juego.mezclando) {

            tiempoMezcla += delta;

            float t = tiempoMezcla;
            float finVertido = T_ACERCAR + T_VERTER;
            float fin = finVertido + T_REGRESAR;

            if (t < T_ACERCAR) {

                // 1) El vaso se acerca al matraz y se inclina.
                sonarFase(0);
                float k = Interpolation.smooth.apply(t / T_ACERCAR);

                poseVertido(ANGULO_VERTIDO_INI, tmpV);

                vasoX = MathUtils.lerp(VASO_X, tmpV.x, k);
                vasoY = MathUtils.lerp(VASO_BASE_Y, tmpV.y, k);
                vasoAng = MathUtils.lerp(0f, ANGULO_VERTIDO_INI, k);

                setEstado("Acercando el vaso al matraz...");

            } else if (t < finVertido) {

                // 2) Vertido: el nivel baja en el vaso, sube en el matraz y cambia el color.
                sonarFase(1);
                float p = (t - T_ACERCAR) / T_VERTER;

                float angulo = MathUtils.lerp(ANGULO_VERTIDO_INI, ANGULO_VERTIDO_FIN, p);

                poseVertido(angulo, tmpV);

                vasoX = tmpV.x;
                vasoY = tmpV.y;
                vasoAng = angulo;

                nivelVaso = MathUtils.lerp(NIVEL_VASO_INI, NIVEL_VASO_FIN, p);
                nivelMatraz = MathUtils.lerp(NIVEL_MATRAZ_INI, NIVEL_MATRAZ_FIN, p);

                // El chorro aparece y desaparece suavemente.
                objetivoFlujo = MathUtils.clamp(Math.min(p / 0.12f, (1f - p) / 0.12f), 0f, 1f);
                objetivoEfer = juego.reaccionesScreen.hayEfectoMatraz() ? 1f : 0f;

                float reaccion = Interpolation.fade.apply(p);

                colorMatraz.set(colorB).lerp(colorP, reaccion);

                setEstado("Vertiendo... ¡la reacción está ocurriendo!");

            } else if (t < fin) {

                // 3) El vaso regresa a su sitio.
                sonarFase(2);
                float k = Interpolation.smooth.apply((t - finVertido) / T_REGRESAR);

                poseVertido(ANGULO_VERTIDO_FIN, tmpV);

                vasoX = MathUtils.lerp(tmpV.x, VASO_X, k);
                vasoY = MathUtils.lerp(tmpV.y, VASO_BASE_Y, k);
                vasoAng = MathUtils.lerp(ANGULO_VERTIDO_FIN, 0f, k);

                nivelVaso = NIVEL_VASO_FIN;
                nivelMatraz = NIVEL_MATRAZ_FIN;
                colorMatraz.set(colorP);

                objetivoEfer = juego.reaccionesScreen.hayEfectoMatraz() ? 0.6f : 0f;

                setEstado("Terminando la reacción...");

            } else {

                // 4) Fin.
                juego.mezclando = false;
                faseSonido = -1;
                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndReaccion, 0.7f);
                reaccionTerminada = true;

                vasoX = VASO_X;
                vasoY = VASO_BASE_Y;
                vasoAng = 0f;

                if (modoReacciones) {

                    juego.reaccionesScreen.terminarReaccion();

                } else {

                    juego.laboratorioScreen.registrarDescubrimiento();
                    juego.laboratorioScreen.publicarResultado();

                    juego.drChem.decir("¡Se formó " + juego.drChem.nombreCompuestoActual() + "! Practica su fórmula en el Constructor.");
                }

                setEstado("¡Reacción completada!");
                bloquearControles(false);
            }
        }

        // Un precipitado se queda cayendo despacio al terminar la reacción.
        if (reaccionTerminada && modoReacciones && reacSolido && !reacGas) {
            objetivoEfer = 0.35f;
        }

        // Suaviza la intensidad del chorro y de la efervescencia.
        envFlujo += (objetivoFlujo - envFlujo) * Math.min(1f, delta * 12f);
        efervescencia += (objetivoEfer - efervescencia) * Math.min(1f, delta * 2.5f);

        if (envFlujo < 0.001f) envFlujo = 0f;
        if (efervescencia < 0.001f) efervescencia = 0f;
    }

    private float escalaLiquidoMatraz() {
        return 0.30f + 0.70f * nivelMatraz;
    }

    private float fondoLiquidoMatraz() {
        return MATRAZ_Y - 0.1f - RADIO_LIQUIDO_MATRAZ + flotaMatraz;
    }

    private void aplicarVaso() {

        // Base del vaso: traslación + inclinación hacia la derecha.
        matVaso.setToTranslation(vasoX, vasoY, 0f).rotate(Vector3.Z, -vasoAng);

        float h = Math.max(0.02f, ALTO_LIQUIDO_VASO * nivelVaso);

        juego.vasoCristal3D.transform.set(matVaso).translate(0f, 0.85f, 0f);

        juego.vasoLiquido3D.transform.set(matVaso)
            .translate(0f, 0.01f + h / 2f, 0f)
            .scale(1f, h, 1f);

        juego.escenario3D.colorear(juego.vasoLiquido3D, colorA);
    }

    private void aplicarBurbujasVaso() {

        float h = ALTO_LIQUIDO_VASO * nivelVaso;

        // Si casi no queda líquido las burbujas desaparecen.
        float visible = MathUtils.clamp((h - 0.15f) / 0.3f, 0f, 1f);

        for (int i = 0; i < NUM_BURBUJAS; i++) {

            float ciclo = (juego.tiempo * juego.burbujaVelocidad[i] + juego.burbujaFase[i]) % 1f;

            float yLocal = 0.12f + ciclo * Math.max(0.01f, h - 0.25f);

            float angulo = juego.tiempo * 2f + juego.burbujaFase[i] * MathUtils.PI2;

            float xLocal = MathUtils.sin(angulo) * juego.burbujaRadio[i];
            float zLocal = MathUtils.cos(angulo) * juego.burbujaRadio[i];

            // Las burbujas viajan con el vaso (también al inclinarse).
            tmpV.set(xLocal, yLocal, zLocal).mul(matVaso);

            float escala = Math.max(0.001f, juego.burbujaEscala[i] * visible);

            juego.burbujas[i].transform
                .setToTranslation(tmpV)
                .scale(escala, escala, escala);
        }
    }

    private void aplicarMatraz() {

        flotaMatraz = MathUtils.sin(juego.tiempo * 1.6f) * 0.05f;
        temblorMatraz = MathUtils.sin(juego.tiempo * 45f) * 0.018f * efervescencia;

        float x = Escenario3D.MATRAZ_X + temblorMatraz;

        juego.matrazCuerpo.transform.setToTranslation(x, MATRAZ_Y + flotaMatraz, 0f);
        juego.matrazCuello.transform.setToTranslation(x, CUELLO_Y + flotaMatraz, 0f);

        float s = escalaLiquidoMatraz();

        juego.matrazLiquido.transform
            .setToTranslation(x, fondoLiquidoMatraz() + RADIO_LIQUIDO_MATRAZ * s, 0f)
            .scale(s, s, s);

        juego.escenario3D.colorear(juego.matrazLiquido, colorMatraz);
    }

    private void aplicarBurbujasMatraz() {

        if (efervescencia <= 0.03f) {
            return;
        }

        float s = escalaLiquidoMatraz();
        float radio = RADIO_LIQUIDO_MATRAZ * s;
        float fondo = fondoLiquidoMatraz();
        float alto = 2f * radio;

        // Las burbujas toman el color del producto, aclarado.
        boolean cae = reacSolido && !reacGas;

        Color colorBurbuja = cae
            ? new Color(juego.colorSolido)
            : new Color(colorMatraz).lerp(Color.WHITE, 0.6f);

        for (int i = 0; i < NUM_BURBUJAS_MATRAZ; i++) {

            ModelInstance burbuja = juego.burbujasMatraz.get(i);

            float ciclo = (juego.tiempo * juego.burbMVel[i] + juego.burbMFase[i]) % 1f;

            float avance = cae ? 1f - ciclo : ciclo;

            float y = fondo + 0.08f + avance * Math.max(0.05f, alto - 0.15f);

            // Radio disponible dentro de la esfera a esa altura.
            float dy = (y - fondo) - radio;
            float maxR = (float) Math.sqrt(Math.max(0f, radio * radio - dy * dy)) * 0.75f;

            float angulo = juego.tiempo * 3f + juego.burbMFase[i] * MathUtils.PI2;

            float x = Escenario3D.MATRAZ_X + temblorMatraz + MathUtils.sin(angulo) * maxR * burbMRad[i];
            float z = MathUtils.cos(angulo) * maxR * burbMRad[i];

            float escala = Math.max(0.001f, (0.7f + 0.6f * burbMRad[i]) * efervescencia);

            burbuja.transform.setToTranslation(x, y, z).scale(escala, escala, escala);

            juego.escenario3D.colorear(burbuja, colorBurbuja);
        }
    }

    private void aplicarCorriente() {

        if (envFlujo <= 0.03f) {
            return;
        }

        float x = LABIO_OBJETIVO_X;
        float yArriba = LABIO_OBJETIVO_Y;
        float yAbajo = fondoLiquidoMatraz() + 2f * RADIO_LIQUIDO_MATRAZ * escalaLiquidoMatraz();

        float largo = Math.max(0.05f, yArriba - yAbajo);

        float grosor = envFlujo * (1f + 0.15f * MathUtils.sin(juego.tiempo * 30f));

        juego.corriente.transform
            .setToTranslation(x, yAbajo + largo / 2f, 0f)
            .scale(grosor, largo, grosor);

        juego.escenario3D.colorear(juego.corriente, colorA);

        // Gotas que caen por el chorro para dar sensación de movimiento.
        for (int i = 0; i < NUM_GOTAS; i++) {

            float f = (juego.tiempo * 2.2f + i / (float) NUM_GOTAS) % 1f;

            float y = yArriba - f * largo;

            float gx = x + MathUtils.sin(i * 2.1f + juego.tiempo * 9f) * 0.03f;

            float escala = Math.max(0.001f, envFlujo * (0.7f + 0.3f * MathUtils.sin(i * 1.7f)));

            juego.gotas[i].transform.setToTranslation(gx, y, 0f).scale(escala, escala, escala);

            juego.escenario3D.colorear(juego.gotas[i], colorA);
        }
    }

    public void animarEscenario3D(float delta) {

        juego.tiempo += delta;

        float objetivo = (juego.pantallaActual == Pantalla.LABORATORIO
            || juego.pantallaActual == Pantalla.REACCIONES
            || juego.pantallaActual == Pantalla.SOLUCIONES) ? 1f : 0f;
        juego.escenario3D.enfoqueLab += (objetivo - juego.escenario3D.enfoqueLab) * Math.min(1f, delta * 3f);

        float objetivoCons = (juego.pantallaActual == Pantalla.CONSTRUCTOR
            || juego.pantallaActual == Pantalla.BALANCEO) ? 1f : 0f;
        juego.escenario3D.enfoqueCons += (objetivoCons - juego.escenario3D.enfoqueCons) * Math.min(1f, delta * 3f);

        juego.escenario3D.suavizarOrbita(delta);
        juego.escenario3D.actualizarCamara();
        actualizarMezcla(delta);

        if (juego.pantallaActual == Pantalla.SOLUCIONES) {
            juego.solucionesScreen.actualizarSolucion3D(delta);
        }

        aplicarVaso();
        aplicarBurbujasVaso();
        aplicarMatraz();
        aplicarBurbujasMatraz();
        aplicarCorriente();

        if (juego.pantallaActual == Pantalla.CONSTRUCTOR) {
            juego.constructorScreen.actualizarConstructor3D(delta);
        } else if (juego.pantallaActual == Pantalla.BALANCEO) {
            juego.balanceoScreen.actualizarBalanceo3D(delta);
        }
    }
}
