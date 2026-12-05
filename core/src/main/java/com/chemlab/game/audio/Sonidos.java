package com.chemlab.game.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;

import com.chemlab.game.ChemLabGame;

import static com.chemlab.game.ChemLabGame.*;

/** Efectos de sonido (se generan al iniciar). */
public class Sonidos {

    private final ChemLabGame juego;

    public Sonidos(ChemLabGame juego) {
        this.juego = juego;
    }

    // Sonidos (se generan al iniciar, no hace falta ningún archivo)
    public Sound sndClic;

    public Sound sndSoltar;

    public Sound sndOk;

    public Sound sndError;

    public Sound sndEquilibrio;

    public Sound sndNivel;

    // Sonidos de laboratorio (archivos en assets/sonidos)
    public Sound sndVidrio;

    public Sound sndVerter;

    public Sound sndBurbujas;

    public Sound sndEfervescencia;

    public Sound sndReaccion;

    public void reproducir(Sound sonido) {

        if (juego.estadoProgreso.sonidoActivo && sonido != null) {
            sonido.play(0.8f);
        }
    }

    /** Reproduce un sonido con un volumen propio (0..1). */
    public void reproducir(Sound sonido, float volumen) {

        if (juego.estadoProgreso.sonidoActivo && sonido != null) {
            sonido.play(volumen);
        }
    }

    private Sound cargar(String archivo) {

        try {
            return Gdx.audio.newSound(Gdx.files.internal("sonidos/" + archivo));
        } catch (Exception e) {
            // Si falta el archivo o el dispositivo no puede reproducirlo, el juego sigue sin él.
            return null;
        }
    }

    /** Libera todos los sonidos. */
    public void liberar() {

        Sound[] todos = {sndClic, sndSoltar, sndOk, sndError, sndEquilibrio, sndNivel,
            sndVidrio, sndVerter, sndBurbujas, sndEfervescencia, sndReaccion};

        for (Sound sonido : todos) {
            if (sonido != null) {
                sonido.dispose();
            }
        }
    }

    public void crearSonidos() {

        sndVidrio = cargar("vidrio.wav");
        sndVerter = cargar("verter.wav");
        sndBurbujas = cargar("burbujas.wav");
        sndEfervescencia = cargar("efervescencia.wav");
        sndReaccion = cargar("reaccion.wav");

        sndClic = juego.estadoProgreso.crearSonido("clic.wav", new float[]{900f}, 0.04f, 0.25f, false);
        sndSoltar = juego.estadoProgreso.crearSonido("soltar.wav", new float[]{520f}, 0.09f, 0.40f, false);
        sndOk = juego.estadoProgreso.crearSonido("ok.wav", new float[]{523f, 659f, 784f, 1047f}, 0.11f, 0.50f, false);
        sndError = juego.estadoProgreso.crearSonido("error.wav", new float[]{200f, 150f}, 0.16f, 0.45f, true);
        sndEquilibrio = juego.estadoProgreso.crearSonido("equilibrio.wav", new float[]{880f, 1175f}, 0.14f, 0.40f, false);
        sndNivel = juego.estadoProgreso.crearSonido("nivel.wav",
            new float[]{523f, 659f, 784f, 1047f, 1319f}, 0.12f, 0.50f, false);
    }
}
