package com.chemlab.game.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

import com.chemlab.game.ChemLabGame;

import static com.chemlab.game.ChemLabGame.*;

/** Pantalla de ayuda ("Cómo se juega") y pantallas secundarias. */
public class AyudaScreen {

    private final ChemLabGame juego;

    public AyudaScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    public void construirAyuda() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float ancho = Math.min(540f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(juego.componentesUI.crearLabel("CÓMO SE JUEGA", "titulo", 1.8f))
            .padBottom(14f)
            .row();

        agregarSeccionAyuda(tarjeta, interior, "1. EN 30 SEGUNDOS",
            "ChemLab es un laboratorio de química en 3D. Mezclas elementos, armas "
                + "compuestos y resuelves retos con la ayuda de Dr. Chem.",
            "El objetivo: ganar XP, subir de nivel de científico y desbloquear logros.");

        agregarSeccionAyuda(tarjeta, interior, "2. PREPARACIÓN",
            "No necesitas nada más que este dispositivo. Tu progreso se guarda solo.",
            "Empiezas en el Nivel 1. Cada 100 XP subes un nivel.",
            "¿Las letras te parecen grandes o chicas? Cambia el tamaño con el botón TEXTO del menú.",
            "En el menú tienes ENTRAR AL LABORATORIO, APRENDER QUÍMICA y RETOS Y LOGROS.");

        agregarSeccionAyuda(tarjeta, interior, "3. CÓMO SE JUEGA (LABORATORIO)",
            "1. Toca el botón de metal para abrir la lista y elegir uno (las flechas < y > pasan al anterior o al siguiente).",
            "2. Elige un no metal de la misma forma, con su propia lista.",
            "3. Toca CARGA DEL METAL para cambiar la carga.",
            "4. Pulsa MEZCLAR EN 3D y mira la reacción.",
            "5. Lee el resultado y la explicación. Usa VER COMPUESTO o REINICIAR.",
            "Para ver mejor, arrastra el dedo (o el mouse) sobre la escena 3D y gírala. Toca dos veces para volver a la vista original.",
            "Sensores (teléfono o tableta): inclina el dispositivo para mover un poco la vista 3D y agítalo para mezclar en el LABORATORIO y en REACCIONES REALES. Puedes apagarlos con el botón SENSORES del menú.",
            "Otros modos: REACCIONES REALES (adivina GAS, SÓLIDO o NADA), SOLUCIONES "
                + "(molaridad) y, en APRENDER QUÍMICA, la tabla periódica, la prueba, "
                + "el Constructor y el Balanceo.");

        agregarSeccionAyuda(tarjeta, interior, "4. REGLAS CLAVE",
            "» Las cargas se cruzan: magnesio (+2) con cloro da 1 Mg y 2 Cl.",
            "» En el Laboratorio ganas 5 XP solo la primera vez que descubres cada combinación.",
            "» En el Constructor y en Soluciones: 5 XP al primer intento, 3 al segundo y 1 después.",
            "» En el Balanceo, los átomos de cada elemento deben ser iguales a los dos lados de la flecha.");

        agregarSeccionAyuda(tarjeta, interior, "5. EJEMPLO DE UN TURNO",
            "Ana y Luis comparten el teléfono y se turnan en el Constructor.",
            "1. Sale el desafío: formar cloruro de magnesio. Ana razona: el magnesio tiene "
                + "carga +2 y el cloro 1, así que se cruzan: 1 Mg y 2 Cl.",
            "2. Arrastra los átomos a la zona verde y pulsa COMPROBAR. ¡Acierta a la primera: +5 XP!",
            "3. Pulsa SIGUIENTE DESAFÍO y le pasa el teléfono a Luis.",
            "4. Luis se equivoca, pulsa VACIAR LA ZONA, lo intenta otra vez y acierta "
                + "al segundo intento: +3 XP.");

        juego.componentesUI.agregarVolver(tarjeta, interior, 58f);

        juego.componentesUI.colocarCentrado(tarjeta, ancho);
    }

    /** Un bloque de la ayuda: título cian y varias líneas de texto alineadas a la izquierda. */
    private void agregarSeccionAyuda(Table tarjeta, float interior, String titulo, String... lineas) {

        tarjeta.add(juego.componentesUI.crearLabel(titulo, "titulo", 1.1f))
            .left()
            .padTop(6f)
            .padBottom(6f)
            .row();

        for (String linea : lineas) {

            Label texto = new Label(linea, juego.skin, "texto");

            texto.setWrap(true);
            texto.setAlignment(Align.left);

            tarjeta.add(texto)
                .width(interior)
                .left()
                .padBottom(6f)
                .row();
        }

        tarjeta.add().height(8f).row();
    }

    private void construirSecundaria(String titulo, String intro, String[] items) {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float ancho = Math.min(540f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(juego.componentesUI.crearLabel(titulo, "titulo", 1.8f))
            .padBottom(14f)
            .row();

        tarjeta.add(juego.componentesUI.crearParrafo(intro, "detalle"))
            .width(interior)
            .padBottom(18f)
            .row();

        tarjeta.add(juego.componentesUI.crearLista(items, interior))
            .width(interior)
            .padBottom(14f)
            .row();

        juego.componentesUI.agregarVolver(tarjeta, interior, 58f);

        juego.componentesUI.colocarCentrado(tarjeta, ancho);
    }
}
