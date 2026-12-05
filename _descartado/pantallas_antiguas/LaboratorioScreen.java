
package com.chemlab.game.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.chemlab.game.quimica.MotorQuimico;

public class LaboratorioScreen implements Screen {

    private ShapeRenderer formas;
    private BitmapFont fuente;
    private GlyphLayout texto;
    private MotorQuimico motor;

    private int elemento1 = 0;
    private int elemento2 = 0;
    private String resultado = "¡Prepara tu primer experimento!";
    private String historia =
        "Dr. Chem: ¡Bienvenido, aprendiz! "
            + "El Gran Laboratorio ha perdido su equilibrio. "
            + "Necesitamos recuperar el conocimiento de los elementos.";

    private final String[] metales = {
        "Magnesio (Mg)", "Sodio (Na)", "Calcio (Ca)", "Hierro (Fe)"
    };

    private final String[] noMetales = {
        "Cloro (Cl)", "Oxigeno (O)", "Azufre (S)"
    };

    private final Color fondo = new Color(0.055f, 0.09f, 0.16f, 1);
    private final Color panel = new Color(0.10f, 0.16f, 0.25f, 1);
    private final Color azul = new Color(0.12f, 0.55f, 0.95f, 1);
    private final Color verde = new Color(0.15f, 0.78f, 0.55f, 1);
    private final Color blanco = Color.WHITE;

    private float ancho;
    private float alto;
    private float tiempo;

    @Override
    public void show() {
        formas = new ShapeRenderer();
        fuente = new BitmapFont();
        fuente.getData().setScale(1.15f);
        texto = new GlyphLayout();
        motor = new MotorQuimico();

        ancho = Gdx.graphics.getWidth();
        alto = Gdx.graphics.getHeight();

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                float mx = x;
                float my = alto - y;

                if (dentro(mx, my, 35, 300, 260, 65)) {
                    elemento1 = (elemento1 + 1) % metales.length;
                    return true;
                }

                if (dentro(mx, my, 35, 210, 260, 65)) {
                    elemento2 = (elemento2 + 1) % noMetales.length;
                    return true;
                }

                if (dentro(mx, my, 35, 115, 260, 65)) {
                    combinar();
                    return true;
                }

                if (dentro(mx, my, 35, 35, 260, 55)) {
                    resultado = "¡Experimento reiniciado!";
                    historia = "Dr. Chem: ¡Inténtalo de nuevo, aprendiz!";
                    return true;
                }

                return true;
            }
        });
    }

    private boolean dentro(float x, float y,
                           float rx, float ry, float rw, float rh) {
        return x >= rx && x <= rx + rw
            && y >= ry && y <= ry + rh;
    }

    private void combinar() {
        String simbolo1 = extraerSimbolo(metales[elemento1]);
        String simbolo2 = extraerSimbolo(noMetales[elemento2]);

        String formula = motor.formarCompuesto(simbolo1, simbolo2);

        resultado = simbolo1 + " + " + simbolo2
            + " = " + formula;

        historia = "Dr. Chem: ";

        if (formula.startsWith("ERROR")) {
            historia += "Hay algo que debemos revisar. "
                + "Comprueba las valencias e inténtalo otra vez.";
        } else {
            historia += "¡Excelente trabajo! Has formado "
                + formula + ". Las valencias nos ayudan "
                + "a encontrar los subíndices correctos.";
        }
    }

    private String extraerSimbolo(String opcion) {
        int inicio = opcion.indexOf("(");
        int fin = opcion.indexOf(")");
        if (inicio == -1 || fin == -1) return "";
        return opcion.substring(inicio + 1, fin);
    }

    private void rect(float x, float y, float w, float h, Color color) {
        formas.setColor(color);
        formas.rect(x, y, w, h);
    }

    private void dibujarTexto(String mensaje, float x, float y,
                              Color color) {
        fuente.setColor(color);
        fuente.draw(Gdx.graphics.getGL20() == null
            ? null : getBatch(), mensaje, x, y);
    }

    private com.badlogic.gdx.graphics.g2d.SpriteBatch batch;

    private com.badlogic.gdx.graphics.g2d.SpriteBatch getBatch() {
        return batch;
    }

    @Override
    public void render(float delta) {
        tiempo += delta;

        ScreenUtils.clear(fondo);

        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        formas.begin(ShapeRenderer.ShapeType.Filled);

        rect(0, 0, w, h, fondo);

        // Encabezado
        rect(0, h - 75, w, 75, panel);

        // Tarjeta de historia
        rect(25, h - 205, w - 50, 105, panel);

        // Panel de laboratorio
        rect(25, 20, w - 50, h - 230, panel);

        // Botones
        rect(35, 300, 260, 65, azul);
        rect(35, 210, 260, 65, azul);
        rect(35, 115, 260, 65, verde);
        rect(35, 35, 260, 55, azul);

        // Tubos decorativos
        for (int i = 0; i < 5; i++) {
            float bx = w - 110 + i * 15;
            float by = 100 + (float)Math.sin(tiempo * 2 + i) * 12;
            rect(bx, by, 8, 45, verde);
        }

        formas.end();

        if (batch == null) {
            batch = new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        }

        batch.begin();

        fuente.setColor(blanco);
        fuente.getData().setScale(1.7f);
        fuente.draw(batch, "CHEMLAB", 35, h - 30);

        fuente.getData().setScale(0.85f);
        fuente.draw(batch, "EL DESAFIO DE LOS ELEMENTOS", 180, h - 30);

        fuente.getData().setScale(1.05f);
        fuente.draw(batch, "LA HISTORIA", 40, h - 125);

        fuente.getData().setScale(0.9f);
        fuente.draw(batch, historia, 40, h - 155, w - 90,
            com.badlogic.gdx.utils.Align.left, true);

        fuente.getData().setScale(1.3f);
        fuente.draw(batch, "LABORATORIO MOLECULAR", 35, h - 240);

        fuente.getData().setScale(1.0f);
        fuente.draw(batch, "Primer elemento:", 35, 390);
        fuente.draw(batch, "Segundo elemento:", 35, 295);

        fuente.setColor(blanco);
        fuente.draw(batch, metales[elemento1], 50, 340);
        fuente.draw(batch, noMetales[elemento2], 50, 250);

        fuente.getData().setScale(1.0f);
        fuente.draw(batch, "COMBINAR ELEMENTOS", 55, 153);
        fuente.draw(batch, "REINICIAR EXPERIMENTO", 55, 69);

        fuente.getData().setScale(1.1f);
        fuente.draw(batch, resultado, 330, 310);

        fuente.getData().setScale(0.8f);
        fuente.draw(batch, "Selecciona los botones para cambiar los elementos.",
            330, 260);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        ancho = width;
        alto = height;
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (formas != null) formas.dispose();
        if (fuente != null) fuente.dispose();
        if (batch != null) batch.dispose();
    }
}
