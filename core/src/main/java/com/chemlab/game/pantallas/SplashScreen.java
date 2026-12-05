package com.chemlab.game.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;

import com.chemlab.game.ChemLabGame;

/**
 * Carátula de inicio: sello de la institución, nombre del juego y
 * los temas que se trabajan. Se muestra antes del menú principal.
 *
 * PARA PERSONALIZARLA:
 *  - Pon la imagen del sello en  assets/ui/sello.png  (se recomienda PNG cuadrado,
 *    con fondo transparente, de unos 512 x 512 píxeles).
 *  - Cuando tengas el logo del juego, ponlo en  assets/ui/logo_juego.png  (PNG con fondo
 *    transparente, horizontal; por ejemplo 800 x 300 px). Mientras no exista se muestra
 *    el logo de texto "CHEM LAB".
 *  - Cambia el nombre de la institución en NOMBRE_INSTITUCION y DETALLE_INSTITUCION.
 *  - Cambia la asignatura en ASIGNATURA y el grado/nivel en GRADO.
 *  - Edita la lista TEMAS para añadir o quitar temas.
 */
public class SplashScreen {

    // ---------- Datos de la institución (edítalos) ----------
    public static final String NOMBRE_INSTITUCION = "INSTITUTO INCOS SANTA CRUZ";
    public static final String DETALLE_INSTITUCION = "Proyecto educativo";

    /** Asignatura a la que pertenece el juego. */
    public static final String ASIGNATURA = "QUÍMICA";

    /** Grado o nivel al que va dirigido (ej.: "SECUNDARIA", "4TO DE SECUNDARIA"). */
    public static final String GRADO = "3RO A 6TO DE SECUNDARIA";

    /** Ruta del sello dentro de la carpeta assets. */
    public static final String ARCHIVO_SELLO = "ui/sello.png";

    /** Ruta del logo del juego (opcional). Si no existe se usa el logo de texto. */
    public static final String ARCHIVO_LOGO_JUEGO = "ui/logo_juego.png";

    /** Temas que trabaja el juego. */
    public static final String[] TEMAS = {
        "Tabla periódica: símbolos, números atómicos y valencias.",
        "Laboratorio: mezcla de metales y no metales para formar compuestos.",
        "Reacciones químicas reales y sus productos.",
        "Soluciones: molaridad y diluciones.",
        "Constructor molecular en 3D: átomos, enlaces y electrones.",
        "Balanceo de ecuaciones químicas.",
        "Retos, logros y experiencia."
    };

    private final ChemLabGame juego;

    private Texture sello;
    private Texture logoJuego;
    private boolean selloIntentado = false;
    private boolean logoIntentado = false;

    public SplashScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    /** Carga una imagen de assets. Si el archivo no existe o falla, devuelve null. */
    private Texture leerTextura(String ruta) {

        try {
            if (Gdx.files.internal(ruta).exists()) {
                Texture t = new Texture(Gdx.files.internal(ruta));
                t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                return t;
            }
        } catch (Exception e) {
            // Se ignora: la carátula usa un reemplazo.
        }

        return null;
    }

    /** Carga el sello una sola vez. */
    private Texture cargarSello() {

        if (!selloIntentado) {
            selloIntentado = true;
            sello = leerTextura(ARCHIVO_SELLO);
        }

        return sello;
    }

    /** Carga el logo del juego una sola vez. */
    private Texture cargarLogoJuego() {

        if (!logoIntentado) {
            logoIntentado = true;
            logoJuego = leerTextura(ARCHIVO_LOGO_JUEGO);
        }

        return logoJuego;
    }

    public void construirSplash() {

        juego.stage.clear();

        juego.reservaDerecha = 0f;
        juego.reservaAbajo = 0f;

        float anchoPanel = Math.min(570f, juego.stage.getViewport().getWorldWidth() - 32f);
        float interior = anchoPanel - 48f;

        // En pantallas bajas el sello se hace más pequeño para que quepa todo.
        float tamSello = Math.min(250f, juego.stage.getViewport().getWorldHeight() * 0.33f);

        Table panel = new Table();

        panel.setBackground(juego.skin.getDrawable("panel"));
        panel.pad(24f);

        // SELLO DE LA INSTITUCIÓN
        Texture textura = cargarSello();

        if (textura != null) {

            Image imagen = new Image(textura);
            imagen.setScaling(Scaling.fit);

            panel.add(imagen)
                .size(tamSello)
                .padBottom(12f)
                .row();

        } else {

            // Si todavía no hay sello, se muestra un círculo con la palabra SELLO.
            Table marcador = new Table();

            marcador.setBackground(juego.skin.getDrawable("avatar"));
            marcador.add(juego.componentesUI.crearLabel("SELLO", "texto", 1f));

            panel.add(marcador)
                .size(tamSello)
                .padBottom(12f)
                .row();
        }

        // NOMBRE DE LA INSTITUCIÓN
        panel.add(juego.componentesUI.crearParrafo(NOMBRE_INSTITUCION, "titulo"))
            .width(interior)
            .padBottom(4f)
            .row();

        panel.add(juego.componentesUI.crearParrafo(DETALLE_INSTITUCION, "detalle"))
            .width(interior)
            .padBottom(12f)
            .row();

        panel.add(juego.componentesUI.crearSeparador(interior))
            .padBottom(14f)
            .row();

        // LOGO DEL JUEGO (imagen si existe; si no, logo de texto)
        Texture texturaLogo = cargarLogoJuego();

        if (texturaLogo != null) {

            Image logo = new Image(texturaLogo);
            logo.setScaling(Scaling.fit);

            float altoLogo = Math.min(120f, juego.stage.getViewport().getWorldHeight() * 0.16f);

            panel.add(logo)
                .size(interior * 0.85f, altoLogo)
                .padBottom(4f)
                .row();

        } else {

            panel.add(juego.componentesUI.crearLogo(2.8f))
                .padBottom(4f)
                .row();
        }

        panel.add(juego.componentesUI.crearLabel("EXPLORA · EXPERIMENTA · APRENDE", "detalle", 0.85f))
            .padBottom(12f)
            .row();

        // ASIGNATURA
        Table asignatura = new Table();

        asignatura.setBackground(juego.skin.getDrawable("tarjeta"));
        asignatura.pad(8f, 26f, 8f, 26f);

        asignatura.add(juego.componentesUI.crearLabel("ASIGNATURA", "detalle", 0.8f))
            .padRight(12f);

        asignatura.add(juego.componentesUI.crearLabel(ASIGNATURA, "titulo", 1.4f))
            .row();

        // El grado va en su propia fila para que quepa también en pantallas angostas.
        asignatura.add(juego.componentesUI.crearLabel("GRADO", "detalle", 0.8f))
            .colspan(2)
            .padTop(6f)
            .row();

        asignatura.add(juego.componentesUI.crearParrafo(GRADO, "titulo", 1.0f))
            .colspan(2)
            .width(interior - 60f);

        panel.add(asignatura)
            .padBottom(16f)
            .row();

        // TEMAS
        Table tarjeta = juego.componentesUI.crearTarjeta();

        tarjeta.add(juego.componentesUI.crearLabel("TEMAS QUE VAS A TRABAJAR", "titulo", 1f))
            .padBottom(12f)
            .row();

        tarjeta.add(juego.componentesUI.crearLista(TEMAS, interior - 44f))
            .left()
            .row();

        panel.add(tarjeta)
            .width(interior)
            .padBottom(16f)
            .row();

        // BOTÓN PARA ENTRAR
        TextButton comenzar = juego.componentesUI.crearBoton("COMENZAR", "jugar");

        comenzar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.entrarAlJuego();
            }
        });

        panel.add(comenzar)
            .width(interior - 20f)
            .height(58f)
            .row();

        juego.componentesUI.colocarCentrado(panel, anchoPanel);
    }

    /** Libera las texturas del sello y del logo del juego. */
    public void dispose() {

        if (sello != null) {
            sello.dispose();
            sello = null;
        }

        selloIntentado = false;

        if (logoJuego != null) {
            logoJuego.dispose();
            logoJuego = null;
        }

        logoIntentado = false;
    }
}
