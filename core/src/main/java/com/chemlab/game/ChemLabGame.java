package com.chemlab.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import com.chemlab.game.audio.Sonidos;
import com.chemlab.game.escena3d.Escenario3D;
import com.chemlab.game.escena3d.MezclaVisual;
import com.chemlab.game.escritura.PizarraEscritura;
import com.chemlab.game.escritura.ReconocedorTrazos;
import com.chemlab.game.sensores.SensoresJuego;
import com.chemlab.game.pantallas.AyudaScreen;
import com.chemlab.game.pantallas.BalanceoScreen;
import com.chemlab.game.pantallas.ConstructorScreen;
import com.chemlab.game.pantallas.ExploradorScreen;
import com.chemlab.game.pantallas.LaboratorioScreen;
import com.chemlab.game.pantallas.MenuScreen;
import com.chemlab.game.pantallas.PruebaScreen;
import com.chemlab.game.pantallas.ReaccionesScreen;
import com.chemlab.game.pantallas.RetosScreen;
import com.chemlab.game.pantallas.SolucionesScreen;
import com.chemlab.game.pantallas.SplashScreen;
import com.chemlab.game.progreso.DrChem;
import com.chemlab.game.progreso.GestorLogros;
import com.chemlab.game.progreso.Progreso;
import com.chemlab.game.quimica.ExplicacionQuimica;
import com.chemlab.game.ui.ComponentesUI;
import com.chemlab.game.ui.Confeti;
import com.chemlab.game.ui.EstilosUI;
import com.chemlab.game.ui.FondoAnimado;

public class ChemLabGame extends ApplicationAdapter {

    // ---- Módulos (cada uno vive en su propio archivo) ----
    public final Escenario3D escenario3D = new Escenario3D(this);
    public final MezclaVisual mezclaVisual = new MezclaVisual(this);
    public final SensoresJuego sensores = new SensoresJuego(this);
    public final EstilosUI estilosUI = new EstilosUI(this);
    public final ComponentesUI componentesUI = new ComponentesUI(this);
    public final Confeti efectoConfeti = new Confeti(this);
    public final FondoAnimado fondoAnimado = new FondoAnimado();
    public final SplashScreen splashScreen = new SplashScreen(this);
    public final MenuScreen menuScreen = new MenuScreen(this);
    public final LaboratorioScreen laboratorioScreen = new LaboratorioScreen(this);
    public final ReaccionesScreen reaccionesScreen = new ReaccionesScreen(this);
    public final SolucionesScreen solucionesScreen = new SolucionesScreen(this);
    public final ExploradorScreen exploradorScreen = new ExploradorScreen(this);
    public final PruebaScreen pruebaScreen = new PruebaScreen(this);
    public final BalanceoScreen balanceoScreen = new BalanceoScreen(this);
    public final RetosScreen retosScreen = new RetosScreen(this);
    public final ConstructorScreen constructorScreen = new ConstructorScreen(this);
    public final AyudaScreen ayudaScreen = new AyudaScreen(this);
    public final DrChem drChem = new DrChem(this);
    public final GestorLogros gestorLogros = new GestorLogros(this);
    public final Progreso estadoProgreso = new Progreso(this);
    public final Sonidos sonidosJuego = new Sonidos(this);
    public final PizarraEscritura pizarraEscritura = new PizarraEscritura(this);

    /** Reconocedor de escritura a mano. Es null en PC; en Android lo entrega AndroidLauncher (ML Kit). */
    public ReconocedorTrazos reconocedor;

    public ChemLabGame() {
    }

    public ChemLabGame(ReconocedorTrazos reconocedor) {
        this.reconocedor = reconocedor;
    }

    public static final String[] CONSEJOS = {
        "¡Hola! Estoy aquí para ayudarte a descubrir los secretos de la química.",
        "Consejo: el símbolo del oro es Au y el de la plata es Ag.",
        "¿Sabías que el sodio (Na) reacciona con el agua? Por eso se guarda en aceite.",
        "Recuerda: la valencia indica cuántos enlaces puede formar un átomo.",
        "El agua (H2O) se forma al combinar hidrógeno y oxígeno."
    };

    private static final String[] ITEMS_RETOS = {
        "Identifica los elementos químicos.",
        "Combina elementos para formar compuestos.",
        "Resuelve ejercicios de valencias.",
        "Practica la nomenclatura.",
        "Supera desafíos químicos."
    };

    public static final float VASO_X = -1.7f;

    public static final float MATRAZ_Y = 0.95f;

    public static final float CUELLO_Y = 2.05f;

    public static final int NUM_BURBUJAS = 7;

    public static final int NUM_BURBUJAS_MATRAZ = 10;

    public static final int NUM_GOTAS = 6;

    // Tamaño de todas las letras, elegido por el jugador (botón TEXTO del menú).
    // 1.0 = tamaño original. Más bajo = letras más chicas.
    public static final float[] TAMANOS_TEXTO = {0.70f, 0.85f, 1.00f};

    public static final String TXT_RESULTADO_INICIAL = "¡Prepara tu primer experimento!";

    public static final String TXT_EXPLICACION_INICIAL =
        "Dr. Chem: Elige un metal y un no metal, y pulsa MEZCLAR EN 3D.";

    private static final Color AZUL_FONDO = new Color(0.015f, 0.025f, 0.065f, 1f);

    private static final String SUBINDICES = "₀₁₂₃₄₅₆₇₈₉";

    public PerspectiveCamera camera3D;

    public ModelInstance matrazCuerpo;

    public ModelInstance matrazCuello;

    public ModelInstance matrazLiquido;

    public ModelInstance vasoCristal3D;

    public ModelInstance vasoLiquido3D;

    // Burbujas del vaso
    public final ModelInstance[] burbujas = new ModelInstance[NUM_BURBUJAS];

    public final float[] burbujaFase = new float[NUM_BURBUJAS];

    public final float[] burbujaVelocidad = new float[NUM_BURBUJAS];

    public final float[] burbujaRadio = new float[NUM_BURBUJAS];

    public final float[] burbujaEscala = new float[NUM_BURBUJAS];

    // Burbujas del matraz (efervescencia de la reacción). No están en "instances":
    // solo se dibujan mientras hay reacción.
    public final Array<ModelInstance> burbujasMatraz = new Array<>();

    public final float[] burbMFase = new float[NUM_BURBUJAS_MATRAZ];

    public final float[] burbMVel = new float[NUM_BURBUJAS_MATRAZ];

    // Chorro de líquido (también fuera de "instances")
    public ModelInstance corriente;

    public final ModelInstance[] gotas = new ModelInstance[NUM_GOTAS];

    public float tiempo;

    public boolean mezclando = false;

    public Stage stage;

    private ScreenViewport viewportUI;

    public Skin skin;

    public BitmapFont fuente;

    public Pantalla pantallaActual = Pantalla.MENU;

    // Escala de la fuente antes de aplicar el tamaño elegido (depende de la pantalla).
    public float escalaBaseFuente = 1f;

    public Pantalla ultimaPantallaDr;

    // Espacio de pantalla (en unidades del stage) ocupado por el panel del laboratorio
    public float reservaDerecha = 0f;

    public float reservaAbajo = 0f;

    public final ExplicacionQuimica explicacionQuimica = new ExplicacionQuimica();

    public String resultadoExperimento = TXT_RESULTADO_INICIAL;

    public String explicacionExperimento = TXT_EXPLICACION_INICIAL;

    public String estadoMezcla = "Listo para mezclar.";

    public Label labEstado;

    public TextButton btnMetal;

    public TextButton btnNoMetal;

    public TextButton btnMezclar;

    public TextButton btnMetalPrev;

    public TextButton btnNoMetalPrev;

    public final Color colorSolido = new Color(Color.WHITE);

    public ModelInstance mesaInstancia;

    // Toques sobre la escena 3D (solo cuando no tocan un botón)
    // Giro de la escena con el dedo: un solo dedo a la vez.
    private int punteroOrbita = -1;
    private int orbitaX;
    private int orbitaY;
    private int orbitaIniX;
    private int orbitaIniY;
    private boolean orbitaMovida;
    private long ultimoToque3D = 0L;

    private final InputAdapter entrada3D = new InputAdapter() {
        @Override
        public boolean touchDown(int sx, int sy, int pointer, int button) {

            // Primero el Constructor (arrastrar átomos).
            if (constructorScreen.constructorToque(sx, sy, pointer)) {
                return true;
            }

            // Si no, un toque sobre la escena 3D empieza a girarla.
            if (punteroOrbita == -1 && escenario3D.orbitaPermitida()) {
                punteroOrbita = pointer;
                orbitaX = sx;
                orbitaY = sy;
                orbitaIniX = sx;
                orbitaIniY = sy;
                orbitaMovida = false;
                return true;
            }

            return false;
        }

        @Override
        public boolean touchDragged(int sx, int sy, int pointer) {

            if (constructorScreen.constructorArrastre(sx, sy, pointer)) {
                return true;
            }

            if (pointer == punteroOrbita) {

                // Arrastrar toda la altura de la pantalla gira unos 220 grados.
                float grados = 220f / Math.max(1, Gdx.graphics.getHeight());

                // Derecha: la escena gira hacia la derecha. Abajo: se ve más desde arriba.
                escenario3D.girar(-(sx - orbitaX) * grados, (sy - orbitaY) * grados);

                orbitaX = sx;
                orbitaY = sy;

                if (Math.abs(sx - orbitaIniX) > 12 || Math.abs(sy - orbitaIniY) > 12) {
                    orbitaMovida = true;
                }

                return true;
            }

            return false;
        }

        @Override
        public boolean touchUp(int sx, int sy, int pointer, int button) {

            if (constructorScreen.constructorSoltar(pointer)) {
                return true;
            }

            if (pointer == punteroOrbita) {

                punteroOrbita = -1;

                // Dos toques seguidos (sin arrastrar) devuelven la vista original.
                if (!orbitaMovida) {

                    long ahora = System.currentTimeMillis();

                    if (ahora - ultimoToque3D < 350L) {
                        escenario3D.reiniciarOrbita();
                        ultimoToque3D = 0L;
                    } else {
                        ultimoToque3D = ahora;
                    }
                }

                return true;
            }

            return false;
        }
    };

    public ModelInstance balFlecha1;

    public ModelInstance balFlecha2;

    /**
     * La interfaz está diseñada para unos 560 px de alto.
     * En pantallas con más píxeles (casi todos los teléfonos) se amplía
     * para que no se vea diminuta. En una ventana pequeña de PC queda en 1.
     */
    private boolean fuenteConSubindices = false;

    @Override
    public void create() {

        estadoProgreso.prefs = Gdx.app.getPreferences("chemlab");
        estadoProgreso.cargarProgreso();
        sonidosJuego.crearSonidos();

        laboratorioScreen.cargarElementos();

        escenario3D.crearEscenario3D();

        viewportUI = new ScreenViewport();
        viewportUI.setUnitsPerPixel(1f / calcularEscalaUI(Gdx.graphics.getHeight()));

        stage = new Stage(viewportUI);

        estilosUI.crearSkin();

        fondoAnimado.crear();

        // ESC (PC) y Atrás (Android).
        // Se usa un InputAdapter porque stage.clear() elimina los listeners del root.
        InputAdapter teclado = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && pizarraEscritura.abierta()) {
                    pizarraEscritura.cerrar();
                    return true;
                }
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && componentesUI.selectorAbierto()) {
                    componentesUI.cerrarSelector();
                    return true;
                }
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && exploradorScreen.fichaAbierta()) {
                    exploradorScreen.cerrarFicha();
                    return true;
                }
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && pantallaActual == Pantalla.PORTADA) {
                    entrarAlJuego();
                    return true;
                }
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && pantallaActual != Pantalla.MENU) {
                    irA(Pantalla.MENU);
                    return true;
                }
                return false;
            }
        };

        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, teclado, entrada3D));

        // Primero se muestra la carátula; el botón COMENZAR llama a entrarAlJuego().
        irA(Pantalla.PORTADA);
    }

    /**
     * Sale de la carátula. La primera vez se muestra CÓMO SE JUEGA;
     * después se entra directo al menú.
     */
    public void entrarAlJuego() {

        if (!estadoProgreso.ayudaVista) {
            estadoProgreso.ayudaVista = true;
            estadoProgreso.guardarProgreso();
            irA(Pantalla.AYUDA);
        } else {
            irA(Pantalla.MENU);
        }
    }

    /**
     * Usa assets/fuente.ttf (nítida, con flechas y subíndices) si FreeType está
     * instalado. Si no, usa la fuente simple y el juego funciona igual.
     */
    public BitmapFont crearFuente() {

        try {
            float escala = calcularEscalaUI(Gdx.graphics.getHeight());

            Object resultado = Class.forName("com.chemlab.game.FuenteTTF")
                .getMethod("crear", float.class)
                .invoke(null, escala);

            fuenteConSubindices = true;

            return (BitmapFont) resultado;

        } catch (Throwable e) {
            fuenteConSubindices = false;

            return new BitmapFont();
        }
    }

    /** Con la fuente TTF escribe H₂O y →; con la fuente simple deja el texto igual. */
    public String bonita(String texto) {

        if (!fuenteConSubindices || texto == null) {
            return texto;
        }

        StringBuilder sb = new StringBuilder(texto.length());

        boolean trasLetra = false;

        for (int i = 0; i < texto.length(); i++) {

            char c = texto.charAt(i);

            if (c == '-' && i + 1 < texto.length() && texto.charAt(i + 1) == '>') {
                sb.append('→');
                i++;
                trasLetra = false;
                continue;
            }

            if (c >= '0' && c <= '9' && trasLetra) {
                sb.append(SUBINDICES.charAt(c - '0'));
                continue;
            }

            trasLetra = Character.isLetter(c) || c == ')';

            sb.append(c);
        }

        return sb.toString();
    }

    private float calcularEscalaUI(int altoPx) {
        return MathUtils.clamp(altoPx / 560f, 1f, 4f);
    }

    public void irA(Pantalla destino) {

        // Al salir de Soluciones, la escena 3D vuelve a su estado normal.
        if (pantallaActual == Pantalla.SOLUCIONES && destino != Pantalla.SOLUCIONES) {
            mezclaVisual.reiniciarEscena();
        }

        // Cada pantalla empieza con la vista original de la escena.
        if (destino != pantallaActual) {
            escenario3D.reiniciarOrbita();
            punteroOrbita = -1;
        }

        pantallaActual = destino;

        if (destino != Pantalla.CONSTRUCTOR && destino != Pantalla.LABORATORIO
            && destino != Pantalla.BALANCEO && destino != Pantalla.REACCIONES
            && destino != Pantalla.SOLUCIONES) {
            ultimaPantallaDr = null;
        }

        if (destino == Pantalla.MENU) {
            menuScreen.consejoActual = MathUtils.random(CONSEJOS.length - 1);
        }

        reconstruir();
    }

    public void reconstruir() {

        switch (pantallaActual) {

            case PORTADA:
                splashScreen.construirSplash();
                break;

            case MENU:
                menuScreen.construirMenu();
                break;

            case LABORATORIO:
                laboratorioScreen.construirLaboratorio();
                break;

            case APRENDER:
                exploradorScreen.construirAprendizaje();
                break;

            case PRUEBA:
                pruebaScreen.construirPrueba();
                break;

            case CONSTRUCTOR:
                constructorScreen.construirConstructor();
                break;

            case BALANCEO:
                balanceoScreen.construirBalanceo();
                break;

            case REACCIONES:
                reaccionesScreen.construirReacciones();
                break;

            case SOLUCIONES:
                solucionesScreen.construirSoluciones();
                break;

            case RETOS:
                retosScreen.construirRetos();
                break;

            case AYUDA:
                ayudaScreen.construirAyuda();
                break;
        }
    }

    public void reconstruirSinAnimar() {
        boolean anterior = componentesUI.animarTransiciones;
        componentesUI.animarTransiciones = false;
        reconstruir();
        componentesUI.animarTransiciones = anterior;
    }

    @Override
    public void render() {

        float delta = Gdx.graphics.getDeltaTime();

        int anchoPx = Gdx.graphics.getBackBufferWidth();
        int altoPx = Gdx.graphics.getBackBufferHeight();

        // Zona de la pantalla donde se dibuja la escena 3D.
        // En el laboratorio se deja libre el espacio del panel.
        int vx = 0;
        int vy = 0;
        int vw = anchoPx;
        int vh = altoPx;

        if (pantallaActual == Pantalla.LABORATORIO || pantallaActual == Pantalla.CONSTRUCTOR
            || pantallaActual == Pantalla.BALANCEO || pantallaActual == Pantalla.REACCIONES
            || pantallaActual == Pantalla.SOLUCIONES) {

            float mundoAncho = stage.getViewport().getWorldWidth();
            float mundoAlto = stage.getViewport().getWorldHeight();

            vw = Math.max(1, Math.round(anchoPx * (1f - reservaDerecha / mundoAncho)));
            vy = Math.round(altoPx * (reservaAbajo / mundoAlto));
            vh = Math.max(1, altoPx - vy);
        }

        camera3D.viewportWidth = vw;
        camera3D.viewportHeight = vh;

        constructorScreen.vistaX = vx;
        constructorScreen.vistaY = vy;
        constructorScreen.vistaW = vw;
        constructorScreen.vistaH = vh;
        constructorScreen.backW = anchoPx;
        constructorScreen.backH = altoPx;

        sensores.actualizar(delta);

        mezclaVisual.animarEscenario3D(delta);

        Gdx.gl.glClearColor(AZUL_FONDO.r, AZUL_FONDO.g, AZUL_FONDO.b, 1f);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        // Fondo con degradado y burbujas (más tenue si hay una escena 3D encima).
        boolean hayEscena3D = vw != anchoPx || vh != altoPx
            || pantallaActual == Pantalla.CONSTRUCTOR
            || pantallaActual == Pantalla.BALANCEO;

        fondoAnimado.dibujar(delta, anchoPx, altoPx, hayEscena3D ? 0.45f : 1f);

        Gdx.gl.glViewport(vx, vy, vw, vh);

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

        escenario3D.modelBatch.begin(camera3D);

        if (pantallaActual == Pantalla.CONSTRUCTOR) {
            escenario3D.modelBatch.render(constructorScreen.listaConstructor, escenario3D.environment);
        } else if (pantallaActual == Pantalla.BALANCEO) {
            escenario3D.modelBatch.render(balanceoScreen.listaBalanceo, escenario3D.environment);
        } else {
            escenario3D.modelBatch.render(escenario3D.instances, escenario3D.environment);

            // Efectos de la reacción (solo mientras están activos).
            if (mezclaVisual.envFlujo > 0.03f) {
                escenario3D.modelBatch.render(corriente, escenario3D.environment);

                for (ModelInstance gota : gotas) {
                    escenario3D.modelBatch.render(gota, escenario3D.environment);
                }
            }

            if (mezclaVisual.efervescencia > 0.03f) {
                escenario3D.modelBatch.render(burbujasMatraz, escenario3D.environment);
            }

        }

        escenario3D.modelBatch.end();

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);

        // Restaura el viewport completo para la interfaz.
        stage.getViewport().apply();

        constructorScreen.posicionarEtiquetas3D();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {

        if (width <= 0 || height <= 0) {
            return;
        }

        if (stage != null) {

            float anchoAntes = stage.getViewport().getWorldWidth();
            float altoAntes = stage.getViewport().getWorldHeight();

            viewportUI.setUnitsPerPixel(1f / calcularEscalaUI(height));
            stage.getViewport().update(width, height, true);

            boolean cambio =
                anchoAntes != stage.getViewport().getWorldWidth()
                    || altoAntes != stage.getViewport().getWorldHeight();

            // Los anchos se calculan al construir cada pantalla,
            // por eso se reconstruye (sin repetir la animación).
            if (cambio) {
                reconstruirSinAnimar();
            }
        }
    }

    @Override
    public void pause() {
        estadoProgreso.guardarProgreso();
    }

    @Override
    public void dispose() {

        estadoProgreso.guardarProgreso();

        splashScreen.dispose();

        fondoAnimado.dispose();

        sonidosJuego.liberar();

        if (escenario3D.modelBatch != null) {
            escenario3D.modelBatch.dispose();
        }

        for (Model modelo : escenario3D.modelos) {
            modelo.dispose();
        }

        escenario3D.modelos.clear();

        if (stage != null) {
            stage.dispose();
        }

        // Libera también las texturas y la fuente añadidas al skin.
        if (skin != null) {
            skin.dispose();
        }
    }
}
