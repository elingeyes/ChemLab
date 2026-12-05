package com.chemlab.game.progreso;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.quimica.Elemento;

import static com.chemlab.game.ChemLabGame.*;

/** Dr. Chem: burbuja de consejos y avisos. */
public class DrChem {

    private final ChemLabGame juego;

    public DrChem(ChemLabGame juego) {
        this.juego = juego;
    }

    private Label labDrChem;

    private String drChemTexto = "";

    public void decir(String texto) {

        drChemTexto = texto;

        if (labDrChem != null) {
            labDrChem.setText(juego.bonita(texto));
        }
    }

    /** Burbuja con el avatar de Dr. Chem y su mensaje actual. */
    public Table crearBurbujaDrChem(float interior) {

        Table burbuja = juego.componentesUI.crearTarjeta();
        burbuja.pad(10f);

        Table avatar = new Table();

        avatar.setBackground(juego.skin.getDrawable("avatar"));
        avatar.add(juego.componentesUI.crearLabel("DC", "texto", 0.9f));

        labDrChem = juego.componentesUI.crearParrafo(juego.bonita(drChemTexto), "texto");
        labDrChem.setAlignment(Align.left);

        burbuja.add(avatar).size(44f).padRight(10f);
        burbuja.add(labDrChem).width(interior - 74f);

        return burbuja;
    }

    public String consejoNivel() {

        switch (juego.constructorScreen.ctNivel) {
            case 1:
                return "Nivel 1: las dos cargas valen 1. ¿Cuántos átomos necesitas de cada uno?";
            case 2:
                return "Nivel 2: ahora una carga es 2. Cuenta cuántos huecos hay que llenar.";
            case 3:
                return "Nivel 3: aparece una carga de 3. Haz que todos los electrones tengan lugar.";
            default:
                return "Nivel 4: a veces la fórmula se puede escribir más corta. ¡Simplifica!";
        }
    }

    public String nombreCompuestoActual() {

        Elemento m = juego.laboratorioScreen.listaMetales.get(juego.laboratorioScreen.indiceMetal);
        Elemento n = juego.laboratorioScreen.listaNoMetales.get(juego.laboratorioScreen.indiceNoMetal);

        int[] v = m.getValenciasPositivas();

        return juego.explicacionQuimica.nombreCompuesto(
            m.getSimbolo(), n.getSimbolo(), v[juego.laboratorioScreen.indiceValencia % v.length]);
    }

    /** Cartel que aparece arriba unos segundos. */
    public void mostrarAviso(String texto) {

        Table aviso = new Table();

        aviso.setBackground(juego.skin.getDrawable("badge"));
        aviso.pad(12f);
        aviso.setTouchable(Touchable.disabled);

        for (String linea : texto.split("\n")) {
            aviso.add(juego.componentesUI.crearLabel(linea, "texto", 1f)).padBottom(2f).row();
        }

        aviso.pack();

        aviso.setPosition(
            (juego.stage.getViewport().getWorldWidth() - aviso.getWidth()) / 2f,
            juego.stage.getViewport().getWorldHeight() - aviso.getHeight() - 20f
        );

        aviso.getColor().a = 0f;

        aviso.addAction(Actions.sequence(
            Actions.fadeIn(0.25f),
            Actions.delay(3.2f),
            Actions.fadeOut(0.4f),
            Actions.removeActor()
        ));

        juego.stage.addActor(aviso);
    }
}
