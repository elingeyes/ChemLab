package com.chemlab.game.sensores;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;

/**
 * Sensores del dispositivo (acelerómetro) para ChemLab.
 *
 * Usa solo la API de entrada de libGDX, así que no necesita librerías nuevas:
 * en un teléfono o tableta Android lee el acelerómetro; en PC no hay sensor y
 * la clase simplemente no hace nada (para probar en PC, F2 simula una sacudida).
 *
 * Qué hace:
 *  - AGITAR (LABORATORIO y REACCIONES): inicia la mezcla, como si agitaras el matraz.
 *  - INCLINAR (LABORATORIO, REACCIONES, SOLUCIONES, BALANCEO): mueve un poco la cámara
 *    3D para "mirar alrededor" del experimento. Se suma al giro con el dedo.
 *
 * Se puede apagar desde el menú (SENSORES: SÍ/NO), que guarda la opción en Progreso.
 */
public class SensoresJuego {

    // AJUSTES (si algo se siente al revés o muy sensible, cambia estos valores)

    /** Cambia a true si al inclinar a la derecha la escena se mueve hacia el lado contrario. */
    private static final boolean INVERTIR_INCLINACION_X = false;

    /** Cambia a true si al inclinar hacia arriba/abajo la escena se mueve al revés. */
    private static final boolean INVERTIR_INCLINACION_Y = false;

    private static final float GRAVEDAD = 9.81f;

    /** Cuánto se debe alejar la aceleración de la gravedad para contar como golpe (m/s²). */
    private static final float UMBRAL_SACUDIDA = 9f;

    /** Dos golpes dentro de este tiempo (s) forman una sacudida. */
    private static final float VENTANA_SACUDIDA = 0.8f;

    /** Tiempo mínimo entre dos golpes (s) para no contar el mismo golpe dos veces. */
    private static final float SEPARACION_GOLPES = 0.08f;

    /** Tiempo de espera (s) después de una sacudida. */
    private static final float ESPERA_SACUDIDA = 1.5f;

    /** Máximo giro por inclinación (grados). */
    private static final float MAX_YAW = 18f;
    private static final float MAX_PITCH = 12f;

    /** Cuántos grados de cámara por cada grado de inclinación del dispositivo. */
    private static final float GANANCIA_YAW = 0.6f;
    private static final float GANANCIA_PITCH = 0.4f;

    /** Inclinaciones menores a esto (grados) se ignoran (temblor de la mano). */
    private static final float ZONA_MUERTA = 2.5f;

    private final ChemLabGame juego;

    // Estado de la sacudida
    private float tiempo = 0f;
    private float ultimoGolpe = -10f;
    private int golpes = 0;
    private float primerGolpe = -10f;
    private float hastaPermitir = 0f;

    // Estado de la inclinación
    private boolean calibrado = false;
    private float rollBase;
    private float pitchBase;
    private float rollSuave;
    private float pitchSuave;
    private Pantalla pantallaPrevia = null;

    public SensoresJuego(ChemLabGame juego) {
        // Gdx.input todavía no existe aquí: todo se consulta después, en actualizar().
        this.juego = juego;
    }

    /** True si este dispositivo tiene acelerómetro (el menú solo muestra el botón si es así). */
    public boolean disponible() {
        return Gdx.input.isPeripheralAvailable(Input.Peripheral.Accelerometer);
    }

    /** Se llama una vez por cuadro, antes de dibujar la escena 3D. */
    public void actualizar(float delta) {

        tiempo += delta;

        boolean activos = juego.estadoProgreso.sensoresActivos;

        // Al cambiar de pantalla se vuelve a tomar la posición actual como "recta".
        if (juego.pantallaActual != pantallaPrevia) {
            pantallaPrevia = juego.pantallaActual;
            calibrado = false;
        }

        boolean sacudida = false;
        float objetivoYaw = 0f;
        float objetivoPitch = 0f;

        if (activos && Gdx.input.isPeripheralAvailable(Input.Peripheral.Accelerometer)) {

            float ax = Gdx.input.getAccelerometerX();
            float ay = Gdx.input.getAccelerometerY();
            float az = Gdx.input.getAccelerometerZ();

            sacudida = detectarSacudida(ax, ay, az);

            // Aceleración en los ejes de la pantalla (derecha / arriba), según la rotación.
            float sx;
            float sy;

            switch (Gdx.input.getRotation()) {
                case 90:
                    sx = -ay;
                    sy = ax;
                    break;
                case 180:
                    sx = -ax;
                    sy = -ay;
                    break;
                case 270:
                    sx = ay;
                    sy = -ax;
                    break;
                default:
                    sx = ax;
                    sy = ay;
                    break;
            }

            float roll = MathUtils.asin(MathUtils.clamp(sx / GRAVEDAD, -1f, 1f)) * MathUtils.radiansToDegrees;
            float pitch = MathUtils.asin(MathUtils.clamp(sy / GRAVEDAD, -1f, 1f)) * MathUtils.radiansToDegrees;

            if (!calibrado) {
                rollBase = roll;
                pitchBase = pitch;
                rollSuave = roll;
                pitchSuave = pitch;
                calibrado = true;
            }

            // Filtro suave: quita el temblor de la mano.
            float k = Math.min(1f, delta * 6f);
            rollSuave += (roll - rollSuave) * k;
            pitchSuave += (pitch - pitchSuave) * k;

            float dx = conZonaMuerta(rollSuave - rollBase);
            float dy = conZonaMuerta(pitchSuave - pitchBase);

            objetivoYaw = MathUtils.clamp(dx * GANANCIA_YAW * (INVERTIR_INCLINACION_X ? -1f : 1f), -MAX_YAW, MAX_YAW);
            objetivoPitch = MathUtils.clamp(dy * GANANCIA_PITCH * (INVERTIR_INCLINACION_Y ? -1f : 1f), -MAX_PITCH, MAX_PITCH);
        }

        // Prueba en PC: F2 simula una sacudida.
        if (Gdx.app.getType() == Application.ApplicationType.Desktop && activos && Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            sacudida = true;
        }

        // La inclinación solo mueve la cámara donde se puede girar la escena.
        if (!juego.escenario3D.orbitaPermitida()) {
            objetivoYaw = 0f;
            objetivoPitch = 0f;
        }

        juego.escenario3D.inclinar(objetivoYaw, objetivoPitch);

        if (sacudida && tiempo >= hastaPermitir) {
            hastaPermitir = tiempo + ESPERA_SACUDIDA;
            alSacudir();
        }
    }

    private float conZonaMuerta(float grados) {

        if (Math.abs(grados) <= ZONA_MUERTA) {
            return 0f;
        }

        return grados - Math.signum(grados) * ZONA_MUERTA;
    }

    /** Cuenta golpes fuertes; dos golpes seguidos son una sacudida. */
    private boolean detectarSacudida(float ax, float ay, float az) {

        float magnitud = (float) Math.sqrt(ax * ax + ay * ay + az * az);

        if (Math.abs(magnitud - GRAVEDAD) < UMBRAL_SACUDIDA) {
            return false;
        }

        if (tiempo - ultimoGolpe < SEPARACION_GOLPES) {
            return false;
        }

        ultimoGolpe = tiempo;

        if (golpes == 0 || tiempo - primerGolpe > VENTANA_SACUDIDA) {
            golpes = 1;
            primerGolpe = tiempo;
            return false;
        }

        golpes = 0;
        return true;
    }

    /** Qué pasa al agitar el dispositivo, según la pantalla. */
    private void alSacudir() {

        switch (juego.pantallaActual) {

            case LABORATORIO:
                if (!juego.mezclando) {
                    juego.laboratorioScreen.mezclarPorSensor();
                }
                break;

            case REACCIONES:
                if (!juego.mezclando) {
                    juego.reaccionesScreen.mezclarPorSensor();
                }
                break;

            default:
                break;
        }
    }
}
