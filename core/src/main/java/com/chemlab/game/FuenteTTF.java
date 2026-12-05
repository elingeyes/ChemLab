package com.chemlab.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

/**
 * Crea una fuente nítida a partir de assets/fuente.ttf (DejaVu Sans).
 * Esta clase es opcional: si falta FreeType o el archivo, el juego usa la fuente simple.
 */
public class FuenteTTF {

    /** Factor de resolución extra de la fuente (el tamaño visual no cambia). */
    private static final float SUPERMUESTREO = 1.8f;

    /** @param escala escala de la interfaz (alto de pantalla / 560). */
    public static BitmapFont crear(float escala) {

        FreeTypeFontGenerator generador =
            new FreeTypeFontGenerator(Gdx.files.internal("fuente.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter p =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        // La fuente se genera con el tamaño real en píxeles y luego se escala
        // al tamaño de la interfaz, así se ve nítida en cualquier pantalla.
        // Se genera a mayor resolución (SUPERMUESTREO) para que el texto agrandado no se vea borroso.
        p.size = Math.max(8, Math.round(15f * escala * SUPERMUESTREO));
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;
        p.characters = caracteres();

        BitmapFont fuente = generador.generateFont(p);

        generador.dispose();

        fuente.getData().setScale(1f / (escala * SUPERMUESTREO));
        fuente.setUseIntegerPositions(false);

        return fuente;
    }

    private static String caracteres() {

        StringBuilder sb = new StringBuilder();

        for (char c = 32; c < 127; c++) {
            sb.append(c);
        }

        // Letras del español, símbolos usados en el juego, flecha y subíndices.
        sb.append("áéíóúüñÁÉÍÓÚÜÑ¡¿·»°→₀₁₂₃₄₅₆₇₈₉");

        return sb.toString();
    }
}
