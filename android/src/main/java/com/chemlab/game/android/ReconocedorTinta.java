package com.chemlab.game.android;

import com.chemlab.game.escritura.ReconocedorTrazos;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizer;
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions;
import com.google.mlkit.vision.digitalink.recognition.Ink;
import com.google.mlkit.vision.digitalink.recognition.RecognitionContext;
import com.google.mlkit.vision.digitalink.recognition.WritingArea;

import java.util.ArrayList;
import java.util.List;

/**
 * Reconocimiento de escritura a mano con ML Kit (Digital Ink Recognition).
 * El modelo se descarga la primera vez (necesita internet y Google Play Services);
 * después funciona sin conexión.
 */
public class ReconocedorTinta implements ReconocedorTrazos {

    private DigitalInkRecognitionModel modelo;

    // Se crea cuando el modelo ya está en el teléfono (no antes).
    private DigitalInkRecognizer reconocedor;

    private volatile boolean modeloListo = false;
    private volatile boolean descargando = false;

    /** Último error de ML Kit, para mostrarlo en pantalla y saber qué falla. */
    private volatile String ultimoError = "";

    public ReconocedorTinta() {

        try {

            DigitalInkRecognitionModelIdentifier id =
                DigitalInkRecognitionModelIdentifier.fromLanguageTag("es");

            if (id == null) {
                id = DigitalInkRecognitionModelIdentifier.fromLanguageTag("en-US");
            }

            if (id != null) {
                modelo = DigitalInkRecognitionModel.builder(id).build();
            }

        } catch (Throwable e) {
            // Sin ML Kit el juego sigue igual, solo que sin escribir a mano.
            ultimoError = String.valueOf(e);
            modelo = null;
        }
    }

    @Override
    public boolean disponible() {
        return modelo != null;
    }

    @Override
    public String diagnostico() {

        String error = ultimoError.isEmpty() ? "" : " - error: " + ultimoError;

        // Marca de versión: si no se ve "v5" en pantalla, el teléfono tiene una instalación vieja.
        error = " [v5]" + error;

        if (!disponible()) {
            return "ML Kit no arrancó" + error;
        }

        if (modeloListo) {
            return "Modelo: listo" + error;
        }

        if (descargando) {
            return "Modelo: descargando..." + error;
        }

        return "Modelo: sin descargar" + error;
    }

    @Override
    public void prepararModelo() {

        if (!disponible() || modeloListo || descargando) {
            return;
        }

        descargando = true;

        try {

            RemoteModelManager.getInstance().isModelDownloaded(modelo)
                .addOnSuccessListener(ya -> {

                    if (Boolean.TRUE.equals(ya)) {
                        modeloListo = true;
                        descargando = false;
                    } else {
                        descargar();
                    }
                })
                .addOnFailureListener(e -> {
                    ultimoError = String.valueOf(e);
                    descargando = false;
                });

        } catch (Throwable e) {
            ultimoError = String.valueOf(e);
            descargando = false;
        }
    }

    private void descargar() {

        try {

            RemoteModelManager.getInstance()
                .download(modelo, new DownloadConditions.Builder().build())
                .addOnSuccessListener(v -> {
                    modeloListo = true;
                    descargando = false;
                })
                .addOnFailureListener(e -> {
                    ultimoError = String.valueOf(e);
                    descargando = false;
                });

        } catch (Throwable e) {
            ultimoError = String.valueOf(e);
            descargando = false;
        }
    }

    @Override
    public void reconocer(List<List<float[]>> trazos, float ancho, float alto, final Respuesta respuesta) {

        if (!disponible()) {
            respuesta.error("Este teléfono no puede leer escritura a mano. " + ultimoError);
            return;
        }

        if (!modeloListo) {

            prepararModelo();

            if (!ultimoError.isEmpty()) {
                respuesta.error("No se pudo descargar el modelo: " + ultimoError
                    + ". Revisa internet y que el teléfono tenga Google Play Services.");
            } else {
                respuesta.error("Estoy descargando el modelo de escritura (solo la primera vez, necesita internet). "
                    + "Espera unos segundos y pulsa COMPROBAR otra vez.");
            }

            return;
        }

        try {

            // El reconocedor se crea ahora que el modelo ya está descargado.
            if (reconocedor == null) {
                reconocedor = DigitalInkRecognition.getClient(
                    DigitalInkRecognizerOptions.builder(modelo).build()
                );
            }

            Ink.Builder tinta = Ink.builder();

            for (List<float[]> trazo : trazos) {

                if (trazo.isEmpty()) {
                    continue;
                }

                Ink.Stroke.Builder linea = Ink.Stroke.builder();

                for (float[] p : trazo) {
                    linea.addPoint(Ink.Point.create(p[0], p[1], (long) p[2]));
                }

                tinta.addStroke(linea.build());
            }

            Ink ink = tinta.build();

            // El contexto es opcional. Si no se puede armar, se lee sin él.
            RecognitionContext contexto = null;

            try {
                contexto = RecognitionContext.builder()
                    .setPreContext("")
                    .setWritingArea(new WritingArea(ancho, alto))
                    .build();
            } catch (Throwable e) {
                ultimoError = "contexto: " + e;
            }

            if (contexto != null) {

                reconocedor.recognize(ink, contexto)
                    .addOnSuccessListener(resultado -> {

                        List<String> textos = new ArrayList<>();

                        for (int i = 0; i < resultado.getCandidates().size(); i++) {
                            textos.add(resultado.getCandidates().get(i).getText());
                        }

                        respuesta.listo(textos);
                    })
                    .addOnFailureListener(e -> {
                        ultimoError = String.valueOf(e);
                        respuesta.error("No pude leer la escritura: " + e);
                    });

            } else {

                reconocedor.recognize(ink)
                    .addOnSuccessListener(resultado -> {

                        List<String> textos = new ArrayList<>();

                        for (int i = 0; i < resultado.getCandidates().size(); i++) {
                            textos.add(resultado.getCandidates().get(i).getText());
                        }

                        respuesta.listo(textos);
                    })
                    .addOnFailureListener(e -> {
                        ultimoError = String.valueOf(e);
                        respuesta.error("No pude leer la escritura: " + e);
                    });
            }

        } catch (Throwable e) {
            ultimoError = String.valueOf(e);
            respuesta.error("No pude leer la escritura: " + e);
        }
    }
}
