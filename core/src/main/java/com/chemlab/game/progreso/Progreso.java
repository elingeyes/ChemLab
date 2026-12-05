package com.chemlab.game.progreso;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.MathUtils;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.quimica.DesafioFormula;
import com.chemlab.game.quimica.ReaccionesQuimicas;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

import static com.chemlab.game.ChemLabGame.*;

/** Progreso guardado, experiencia (XP) y nivel del jugador. */
public class Progreso {

    private final ChemLabGame juego;

    public Progreso(ChemLabGame juego) {
        this.juego = juego;
    }

    public int experiencia = 35;

    // Progreso del jugador (se guarda en el dispositivo)
    public Preferences prefs;

    public boolean sonidoActivo = true;

    /** Sensores del dispositivo (agitar e inclinar). */
    public boolean sensoresActivos = true;

    public int tamanoTexto = 1;

    // La pantalla CÓMO SE JUEGA se abre sola la primera vez.
    public boolean ayudaVista = false;

    public int nivelDesbloqueado = 1;

    public int ctMejorRacha = 0;

    public final int[] aciertosNivel = new int[DesafioFormula.NIVELES + 1];

    // Logros (medallas) y Dr. Chem
    public final HashSet<String> logrosGanados = new HashSet<>();

    public final HashSet<String> combosDescubiertos = new HashSet<>();

    public final HashSet<String> reaccionesDescubiertas = new HashSet<>();

    public final HashSet<String> reaccionesAcertadas = new HashSet<>();

    public int ctAciertos = 0;

    public int balNivelDesbloqueado = 1;

    public int balMejorRacha = 0;

    public int balAciertos = 0;

    public final int[] aciertosBal = new int[4];

    public int quizMejor = 0;

    public boolean solVioLeccion = false;

    public int solNivelDes = 1;

    public int solAciertos = 0;

    public final int[] aciertosSol = new int[4];

    public final HashSet<String> elementosVistos = new HashSet<>();

    /** Borra todo el progreso guardado y vuelve al menú. */
    public void reiniciarProgreso() {

        experiencia = 0;
        quizMejor = 0;
        ctAciertos = 0;
        ctMejorRacha = 0;
        juego.constructorScreen.ctRacha = 0;
        nivelDesbloqueado = 1;
        juego.constructorScreen.ctNivel = 1;

        balAciertos = 0;
        balMejorRacha = 0;
        juego.balanceoScreen.balRacha = 0;
        balNivelDesbloqueado = 1;
        juego.balanceoScreen.balNivel = 1;

        for (int i = 0; i < aciertosNivel.length; i++) aciertosNivel[i] = 0;
        for (int i = 0; i < aciertosBal.length; i++) aciertosBal[i] = 0;

        combosDescubiertos.clear();
        elementosVistos.clear();
        logrosGanados.clear();
        reaccionesDescubiertas.clear();
        reaccionesAcertadas.clear();

        juego.solucionesScreen.solNivel = 1;
        solNivelDes = 1;
        solAciertos = 0;
        juego.solucionesScreen.solRacha = 0;

        for (int i = 0; i < aciertosSol.length; i++) aciertosSol[i] = 0;

        solVioLeccion = false;
        juego.solucionesScreen.solModo = 0;
        juego.solucionesScreen.solPagina = 0;

        juego.solucionesScreen.solDesafio = null;
        juego.solucionesScreen.solResuelto = false;

        juego.reaccionesScreen.reacA = 0;
        juego.reaccionesScreen.reacB = 2;
        juego.reaccionesScreen.reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        juego.reaccionesScreen.reacPista = 0;

        // Los desafíos se vuelven a generar desde el nivel 1.
        juego.constructorScreen.ctDesafio = null;
        juego.constructorScreen.ctResuelto = false;
        juego.balanceoScreen.balEc = null;
        juego.balanceoScreen.balResuelto = false;

        if (prefs != null) {
            prefs.clear();
        }

        guardarProgreso();

        juego.irA(Pantalla.MENU);

        juego.drChem.mostrarAviso("Progreso reiniciado");
    }

    public int nivelJugador() {
        return 1 + experiencia / 100;
    }

    public String textoXp() {
        return (experiencia % 100) + " / 100 XP";
    }

    /** Suma experiencia y guarda. Devuelve true si el jugador subió de nivel. */
    public boolean ganarXp(int cantidad) {

        int antes = nivelJugador();

        experiencia += cantidad;

        guardarProgreso();

        if (nivelJugador() > antes) {
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);
            return true;
        }

        return false;
    }

    private void leerConjunto(String clave, HashSet<String> conjunto) {

        String texto = prefs.getString(clave, "");

        if (texto.isEmpty()) {
            return;
        }

        for (String parte : texto.split(";")) {
            if (!parte.isEmpty()) {
                conjunto.add(parte);
            }
        }
    }

    private String unir(HashSet<String> conjunto) {

        StringBuilder sb = new StringBuilder();

        for (String valor : conjunto) {
            if (sb.length() > 0) sb.append(';');
            sb.append(valor);
        }

        return sb.toString();
    }

    public void cargarProgreso() {

        experiencia = prefs.getInteger("xp", experiencia);
        quizMejor = prefs.getInteger("quizMejor", 0);
        ctAciertos = prefs.getInteger("ctAciertos", 0);
        ctMejorRacha = prefs.getInteger("ctMejorRacha", 0);
        sonidoActivo = true; // sin botón en el menú: siempre activo
        sensoresActivos = true; // sin botón en el menú: siempre activo
        tamanoTexto = MathUtils.clamp(prefs.getInteger("tamanoTexto", 1), 0, TAMANOS_TEXTO.length - 1);
        ayudaVista = prefs.getBoolean("ayudaVista", false);

        nivelDesbloqueado = MathUtils.clamp(
            prefs.getInteger("nivelDesbloqueado", 1), 1, DesafioFormula.NIVELES);

        juego.constructorScreen.ctNivel = MathUtils.clamp(prefs.getInteger("ctNivel", 1), 1, nivelDesbloqueado);

        String[] aciertos = prefs.getString("aciertosNivel", "").split(",");

        for (int i = 0; i < aciertos.length && i + 1 < aciertosNivel.length; i++) {
            try {
                aciertosNivel[i + 1] = Integer.parseInt(aciertos[i].trim());
            } catch (NumberFormatException e) {
                aciertosNivel[i + 1] = 0;
            }
        }

        leerConjunto("combos", combosDescubiertos);
        leerConjunto("vistos", elementosVistos);
        leerConjunto("logros", logrosGanados);
        leerConjunto("reacDesc", reaccionesDescubiertas);
        leerConjunto("reacOk", reaccionesAcertadas);

        solNivelDes = MathUtils.clamp(prefs.getInteger("solNivelDes", 1), 1, 3);
        juego.solucionesScreen.solNivel = MathUtils.clamp(prefs.getInteger("solNivel", 1), 1, solNivelDes);
        solAciertos = prefs.getInteger("solAciertos", 0);
        solVioLeccion = prefs.getBoolean("solLeccion", false);

        String[] aciertosS = prefs.getString("aciertosSol", "").split(",");

        for (int i = 0; i < aciertosS.length && i + 1 < aciertosSol.length; i++) {
            try {
                aciertosSol[i + 1] = Integer.parseInt(aciertosS[i].trim());
            } catch (NumberFormatException e) {
                aciertosSol[i + 1] = 0;
            }
        }

        balAciertos = prefs.getInteger("balAciertos", 0);
        balMejorRacha = prefs.getInteger("balMejorRacha", 0);
        balNivelDesbloqueado = MathUtils.clamp(prefs.getInteger("balNivelDes", 1), 1, 3);
        juego.balanceoScreen.balNivel = MathUtils.clamp(prefs.getInteger("balNivel", 1), 1, balNivelDesbloqueado);

        String[] aciertosB = prefs.getString("aciertosBal", "").split(",");

        for (int i = 0; i < aciertosB.length && i + 1 < aciertosBal.length; i++) {
            try {
                aciertosBal[i + 1] = Integer.parseInt(aciertosB[i].trim());
            } catch (NumberFormatException e) {
                aciertosBal[i + 1] = 0;
            }
        }
    }

    public void guardarProgreso() {

        if (prefs == null) {
            return;
        }

        prefs.putInteger("xp", experiencia);
        prefs.putInteger("quizMejor", quizMejor);
        prefs.putInteger("ctAciertos", ctAciertos);
        prefs.putInteger("ctMejorRacha", ctMejorRacha);
        prefs.putInteger("nivelDesbloqueado", nivelDesbloqueado);
        prefs.putInteger("ctNivel", juego.constructorScreen.ctNivel);
        prefs.putBoolean("sonido", sonidoActivo);
        prefs.putBoolean("sensores", sensoresActivos);
        prefs.putInteger("tamanoTexto", tamanoTexto);
        prefs.putBoolean("ayudaVista", ayudaVista);

        StringBuilder sb = new StringBuilder();

        for (int i = 1; i < aciertosNivel.length; i++) {
            if (i > 1) sb.append(',');
            sb.append(aciertosNivel[i]);
        }

        prefs.putString("aciertosNivel", sb.toString());
        prefs.putString("combos", unir(combosDescubiertos));
        prefs.putString("vistos", unir(elementosVistos));
        prefs.putString("logros", unir(logrosGanados));
        prefs.putString("reacDesc", unir(reaccionesDescubiertas));
        prefs.putString("reacOk", unir(reaccionesAcertadas));

        prefs.putInteger("solNivelDes", solNivelDes);
        prefs.putInteger("solNivel", juego.solucionesScreen.solNivel);
        prefs.putInteger("solAciertos", solAciertos);
        prefs.putBoolean("solLeccion", solVioLeccion);
        prefs.putString("aciertosSol", aciertosSol[1] + "," + aciertosSol[2] + "," + aciertosSol[3]);

        prefs.putInteger("balAciertos", balAciertos);
        prefs.putInteger("balMejorRacha", balMejorRacha);
        prefs.putInteger("balNivelDes", balNivelDesbloqueado);
        prefs.putInteger("balNivel", juego.balanceoScreen.balNivel);
        prefs.putString("aciertosBal", aciertosBal[1] + "," + aciertosBal[2] + "," + aciertosBal[3]);

        prefs.flush();
    }

    /** Genera un sonido sencillo (notas con caída suave) y lo carga. */
    public Sound crearSonido(String archivo, float[] notas, float duracionNota,
                              float volumen, boolean cuadrada) {

        try {
            int hz = 22050;
            int porNota = (int) (hz * duracionNota);

            short[] muestras = new short[porNota * notas.length];

            for (int n = 0; n < notas.length; n++) {
                for (int i = 0; i < porNota; i++) {

                    float t = i / (float) hz;
                    float avance = i / (float) porNota;

                    float entrada = Math.min(1f, i / (hz * 0.004f));
                    float envolvente = (float) Math.exp(-3.5f * avance) * entrada;

                    float onda = MathUtils.sin(MathUtils.PI2 * notas[n] * t);

                    if (cuadrada) {
                        onda = onda >= 0f ? 0.6f : -0.6f;
                    }

                    muestras[n * porNota + i] = (short) (onda * envolvente * volumen * 32000f);
                }
            }

            int bytesDatos = muestras.length * 2;

            ByteBuffer buffer = ByteBuffer.allocate(44 + bytesDatos).order(ByteOrder.LITTLE_ENDIAN);

            buffer.put("RIFF".getBytes(StandardCharsets.US_ASCII));
            buffer.putInt(36 + bytesDatos);
            buffer.put("WAVE".getBytes(StandardCharsets.US_ASCII));
            buffer.put("fmt ".getBytes(StandardCharsets.US_ASCII));
            buffer.putInt(16);
            buffer.putShort((short) 1);
            buffer.putShort((short) 1);
            buffer.putInt(hz);
            buffer.putInt(hz * 2);
            buffer.putShort((short) 2);
            buffer.putShort((short) 16);
            buffer.put("data".getBytes(StandardCharsets.US_ASCII));
            buffer.putInt(bytesDatos);

            for (short muestra : muestras) {
                buffer.putShort(muestra);
            }

            FileHandle archivoSonido = Gdx.files.local("sfx/" + archivo);
            archivoSonido.writeBytes(buffer.array(), false);

            return Gdx.audio.newSound(archivoSonido);

        } catch (Exception e) {
            // Si el dispositivo no puede reproducir sonido, el juego sigue sin él.
            return null;
        }
    }
}
