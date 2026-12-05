package com.chemlab.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.DepthTestAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.IntAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.chemlab.game.quimica.DesafioFormula;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.quimica.ExplicacionQuimica;
import com.chemlab.game.quimica.MotorQuimico;
import com.chemlab.game.quimica.ReaccionesQuimicas;
import com.chemlab.game.quimica.SolucionesQuimicas;
import com.chemlab.game.quimica.TablaPeriodica;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

public class ChemLabGame extends ApplicationAdapter {

    private enum Pantalla {
        MENU,
        LABORATORIO,
        APRENDER,
        PRUEBA,
        CONSTRUCTOR,
        BALANCEO,
        REACCIONES,
        SOLUCIONES,
        RETOS,
        AYUDA
    }

    // =====================================================
    // TEXTOS
    // =====================================================

    private static final String[] CONSEJOS = {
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

    // Prueba del capítulo 1: cada vez se arman 10 preguntas distintas al azar
    // con 30 elementos comunes (símbolo -> nombre y nombre -> símbolo).
    private static final int NUM_PREGUNTAS_PRUEBA = 10;

    private static final String[] ELEMENTOS_PRUEBA = {
        "H", "He", "Li", "B", "C", "N", "O", "F", "Ne", "Na",
        "Mg", "Al", "Si", "P", "S", "Cl", "K", "Ca", "Fe", "Ni",
        "Cu", "Zn", "Br", "Ag", "Sn", "I", "Ba", "Au", "Hg", "Pb"
    };

    private final String[] quizPregunta = new String[NUM_PREGUNTAS_PRUEBA];
    private final String[][] quizOpciones = new String[NUM_PREGUNTAS_PRUEBA][4];
    private final String[] quizCorrecta = new String[NUM_PREGUNTAS_PRUEBA];
    private final String[] quizCuriosidad = new String[NUM_PREGUNTAS_PRUEBA];

    // =====================================================
    // CONSTANTES DE LA ESCENA 3D
    // =====================================================

    private static final float VASO_X = -1.7f;
    private static final float VASO_BASE_Y = 0.2f;       // la base del vaso apoya en la mesa
    private static final float ALTO_LIQUIDO_VASO = 1.25f; // altura del líquido con nivel = 1

    private static final float MATRAZ_X = 1.6f;
    private static final float MATRAZ_Y = 0.95f;
    private static final float CUELLO_Y = 2.05f;
    private static final float CUELLO_TOPE = CUELLO_Y + 0.55f;
    private static final float RADIO_LIQUIDO_MATRAZ = 0.575f;

    // Borde (labio) del vaso, en coordenadas locales del vaso
    private static final float LABIO_X = 0.55f;
    private static final float LABIO_Y = 1.7f;

    // Punto del espacio donde debe quedar el labio al verter
    private static final float LABIO_OBJETIVO_X = MATRAZ_X - 0.05f;
    private static final float LABIO_OBJETIVO_Y = CUELLO_TOPE + 0.35f;

    private static final float ANGULO_VERTIDO_INI = 62f;
    private static final float ANGULO_VERTIDO_FIN = 82f;

    private static final float T_ACERCAR = 1.3f;
    private static final float T_VERTER = 3.4f;
    private static final float T_REGRESAR = 1.3f;

    private static final float NIVEL_VASO_INI = 0.75f;
    private static final float NIVEL_VASO_FIN = 0.04f;
    private static final float NIVEL_MATRAZ_INI = 0.40f;
    private static final float NIVEL_MATRAZ_FIN = 0.95f;

    private static final int NUM_BURBUJAS = 7;
    private static final int NUM_BURBUJAS_MATRAZ = 10;
    private static final int NUM_GOTAS = 6;

    // =====================================================
    // ESCENARIO 3D
    // =====================================================

    private PerspectiveCamera camera3D;
    private ModelBatch modelBatch;
    private Environment environment;

    private final Array<ModelInstance> instances = new Array<>();
    private final Array<Model> modelos = new Array<>();

    private ModelInstance matrazCuerpo;
    private ModelInstance matrazCuello;
    private ModelInstance matrazLiquido;
    private ModelInstance vasoCristal3D;
    private ModelInstance vasoLiquido3D;

    // Burbujas del vaso
    private final ModelInstance[] burbujas = new ModelInstance[NUM_BURBUJAS];
    private final float[] burbujaFase = new float[NUM_BURBUJAS];
    private final float[] burbujaVelocidad = new float[NUM_BURBUJAS];
    private final float[] burbujaRadio = new float[NUM_BURBUJAS];
    private final float[] burbujaEscala = new float[NUM_BURBUJAS];

    // Burbujas del matraz (efervescencia de la reacción). No están en "instances":
    // solo se dibujan mientras hay reacción.
    private final Array<ModelInstance> burbujasMatraz = new Array<>();
    private final float[] burbMFase = new float[NUM_BURBUJAS_MATRAZ];
    private final float[] burbMVel = new float[NUM_BURBUJAS_MATRAZ];
    private final float[] burbMRad = new float[NUM_BURBUJAS_MATRAZ];

    // Chorro de líquido (también fuera de "instances")
    private ModelInstance corriente;
    private final ModelInstance[] gotas = new ModelInstance[NUM_GOTAS];

    private float tiempo;
    private float enfoqueLab = 0f; // 0 = cámara de fondo, 1 = cámara de laboratorio

    // =====================================================
    // ESTADO DE LA MEZCLA
    // =====================================================

    private boolean mezclando = false;
    private boolean reaccionTerminada = false;
    private float tiempoMezcla = 0f;

    // Pose del vaso
    private float vasoX = VASO_X;
    private float vasoY = VASO_BASE_Y;
    private float vasoAng = 0f;

    private float nivelVaso = NIVEL_VASO_INI;
    private float nivelMatraz = NIVEL_MATRAZ_INI;

    private float envFlujo = 0f;       // intensidad del chorro (0..1)
    private float efervescencia = 0f;  // intensidad de las burbujas del matraz (0..1)
    private float flotaMatraz = 0f;
    private float temblorMatraz = 0f;

    private final Color colorA = new Color(Color.WHITE);   // reactivo del vaso
    private final Color colorB = new Color(Color.WHITE);   // reactivo del matraz
    private final Color colorP = new Color(Color.WHITE);   // producto
    private final Color colorMatraz = new Color(Color.WHITE);

    private final Matrix4 matVaso = new Matrix4();
    private final Vector3 tmpV = new Vector3();


    private Model modeloBurbuja;

    // =====================================================
    // INTERFAZ
    // =====================================================

    private Stage stage;
    private ScreenViewport viewportUI;
    private Skin skin;
    private BitmapFont fuente;

    private Pantalla pantallaActual = Pantalla.MENU;
    private boolean animarTransiciones = true;
    private int consejoActual;
    private int experiencia = 35;

    // Progreso del jugador (se guarda en el dispositivo)
    private Preferences prefs;
    private boolean sonidoActivo = true;

    // Tamaño de todas las letras, elegido por el jugador (botón TEXTO del menú).
    // 1.0 = tamaño original. Más bajo = letras más chicas.
    private static final float[] TAMANOS_TEXTO = {0.70f, 0.85f, 1.00f};
    private static final String[] NOMBRES_TEXTO = {"PEQUEÑO", "MEDIANO", "GRANDE"};
    private int tamanoTexto = 1;

    // Escala de la fuente antes de aplicar el tamaño elegido (depende de la pantalla).
    private float escalaBaseFuente = 1f;

    // La pantalla CÓMO SE JUEGA se abre sola la primera vez.
    private boolean ayudaVista = false;
    private int nivelDesbloqueado = 1;
    private int ctNivel = 1;
    private int ctMejorRacha = 0;
    private final int[] aciertosNivel = new int[DesafioFormula.NIVELES + 1];

    private static final int ACIERTOS_PARA_SUBIR = 4;

    private static final String[] NOMBRES_NIVEL = {
        "",
        "Cargas 1 y 1 (ej. NaCl)",
        "Cargas de 1 y 2 (ej. MgCl2)",
        "Con una carga de 3 (ej. Al2O3)",
        "Simplificar y hierro (ej. MgO, Fe2O3)"
    };

    // Sonidos (se generan al iniciar, no hace falta ningún archivo)
    private Sound sndClic;
    private Sound sndSoltar;
    private Sound sndOk;
    private Sound sndError;
    private Sound sndEquilibrio;
    private Sound sndNivel;

    // Logros (medallas) y Dr. Chem
    private static class Logro {
        final String id;
        final String nombre;
        final String desc;
        final int meta;
        final int premio;

        Logro(String id, String nombre, String desc, int meta, int premio) {
            this.id = id;
            this.nombre = nombre;
            this.desc = desc;
            this.meta = meta;
            this.premio = premio;
        }
    }

    private static final Logro[] LOGROS = {
        new Logro("primeros", "Primeros pasos", "Acierta tu primer desafío del Constructor.", 1, 5),
        new Logro("explorador", "Explorador", "Descubre 20 elementos en la tabla periódica.", 20, 10),
        new Logro("experimentador", "Experimentador", "Forma 5 compuestos distintos en el laboratorio.", 5, 10),
        new Logro("quimico", "Químico", "Forma 15 compuestos distintos en el laboratorio.", 15, 20),
        new Logro("memoria", "Memoria perfecta", "Responde bien las 10 preguntas de la prueba de símbolos.", 10, 15),
        new Logro("equilibrador", "Equilibrador", "Acierta 5 desafíos seguidos sin usar pistas.", 5, 15),
        new Logro("experto", "Constructor experto", "Acierta 25 desafíos del Constructor.", 25, 20),
        new Logro("maestro", "Maestro de cargas", "Desbloquea el nivel 4 del Constructor.", 4, 15),
        new Logro("equilibrista", "Equilibrista", "Balancea tu primera ecuación.", 1, 5),
        new Logro("balanceador", "Balanceador", "Balancea 10 ecuaciones.", 10, 20),
        new Logro("maestrobal", "Maestro de la balanza", "Desbloquea el nivel 3 del balanceo.", 3, 15),
        new Logro("reaccionista", "Reaccionista", "Descubre 4 reacciones reales.", 4, 10),
        new Logro("investigador", "Investigador", "Descubre las 8 reacciones reales.", 8, 20),
        new Logro("solucionista", "Solucionista", "Prepara 5 soluciones correctamente.", 5, 10),
        new Logro("maestrosol", "Maestro de soluciones", "Desbloquea el nivel 3 de soluciones (diluciones).", 3, 15)
    };

    private final HashSet<String> logrosGanados = new HashSet<>();

    private Label labDrChem;
    private String drChemTexto = "";
    private Pantalla ultimaPantallaDr;

    // Espacio de pantalla (en unidades del stage) ocupado por el panel del laboratorio
    private float reservaDerecha = 0f;
    private float reservaAbajo = 0f;

    // MOTOR DEL LABORATORIO QUÍMICO
    private final MotorQuimico motorQuimico = new MotorQuimico();
    private final ExplicacionQuimica explicacionQuimica = new ExplicacionQuimica();

    private int indiceMetal = 0;
    private int indiceNoMetal = 0;

    private final HashSet<String> combosDescubiertos = new HashSet<>();

    private static final String TXT_RESULTADO_INICIAL = "¡Prepara tu primer experimento!";
    private static final String TXT_EXPLICACION_INICIAL =
        "Dr. Chem: Elige un metal y un no metal, y pulsa MEZCLAR EN 3D.";

    private String resultadoExperimento = TXT_RESULTADO_INICIAL;
    private String explicacionExperimento = TXT_EXPLICACION_INICIAL;
    private String resultadoFinal = "";
    private String explicacionFinal = "";
    private String estadoMezcla = "Listo para mezclar.";

    // Widgets del laboratorio que se actualizan sin reconstruir la pantalla
    private Label labResultado;
    private Label labExplicacion;
    private Label labXP;
    private Label labEstado;
    private TextButton btnMetal;
    private TextButton btnNoMetal;
    private TextButton btnVer;
    private TextButton btnMezclar;

    // ELEMENTOS DISPONIBLES PARA EXPERIMENTAR (salen de la tabla periódica completa)
    private final List<Elemento> listaMetales = new ArrayList<>();
    private final List<Elemento> listaNoMetales = new ArrayList<>();
    private int indiceValencia = 0;

    private TextButton btnMetalPrev;
    private TextButton btnNoMetalPrev;
    private TextButton btnValencia;

    // REACCIONES REALES (segundo modo del laboratorio)
    private boolean modoReacciones = false;   // true mientras la mezcla en curso es una reacción real
    private int reacA = 0;                    // sustancia del vaso
    private int reacB = 2;                    // sustancia del matraz
    private int reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
    private int reacPista = 0;
    private boolean reacGas = false;
    private boolean reacSolido = false;
    private final Color colorSolido = new Color(Color.WHITE);
    private final HashSet<String> reaccionesDescubiertas = new HashSet<>();
    private final HashSet<String> reaccionesAcertadas = new HashSet<>();
    private TextButton btnPred1;
    private TextButton btnPred2;
    private TextButton btnPred3;
    private TextButton btnPista;

    // =====================================================
    // CONSTRUCTOR MOLECULAR 3D (capítulo 2)
    // =====================================================

    private static final int MAX_POR_TIPO = 6;
    private static final int MAX_TOTAL = 9;
    private static final int MAX_ELECTRONES = 24;
    private static final int MAX_HUECOS = 18;

    private static final float MESA_ARRIBA = 0.2f;
    private static final float ZONA_CX = 0f;
    private static final float ZONA_CZ = 0.3f;
    private static final float ZONA_MEDIO_X = 2.5f;
    private static final float ZONA_MEDIO_Z = 1.1f;
    private static final float ESTACION_M_X = -3.3f;
    private static final float ESTACION_N_X = 3.3f;
    private static final float PEDESTAL_ALTO = 0.3f;
    private static final float RADIO_METAL = 0.40f;
    private static final float RADIO_NOMETAL = 0.50f;

    private static final Color COLOR_ELEC_OK = new Color(1f, 0.85f, 0.20f, 1f);
    private static final Color COLOR_ELEC_SOBRA = new Color(1f, 0.30f, 0.12f, 1f);

    /** Un átomo dibujado en 3D (también se usa para los dos pedestales). */
    private static class AtomoVis {
        ModelInstance inst;
        Label etiqueta;
        boolean metal;
        boolean enZona;
        boolean arrastrando;
        float x, y, z;
        float tx, tz;
        float radio;
        float aparicion = 0f;
    }

    private final Array<AtomoVis> atomos = new Array<>();
    private final Array<AtomoVis> zonaM = new Array<>();
    private final Array<AtomoVis> zonaN = new Array<>();
    private final Array<AtomoVis> ordenZona = new Array<>();
    private int perFila = 1;

    private AtomoVis estacionMetal;
    private AtomoVis estacionNoMetal;
    private AtomoVis atomoArrastrado;
    private int punteroArrastre = -1;

    private Model modeloAtomo;
    private ModelInstance mesaInstancia;
    private ModelInstance zonaInstancia;
    private ModelInstance pedestalM;
    private ModelInstance pedestalN;

    private final ModelInstance[] electrones = new ModelInstance[MAX_ELECTRONES];
    private final float[] elecX = new float[MAX_ELECTRONES];
    private final float[] elecY = new float[MAX_ELECTRONES];
    private final float[] elecZ = new float[MAX_ELECTRONES];
    private int electronesActivos = 0;

    private final ModelInstance[] huecos = new ModelInstance[MAX_HUECOS];
    private int huecosActivos = 0;

    private final ModelInstance[] enlaces = new ModelInstance[MAX_TOTAL];
    private int enlacesActivos = 0;

    private final Array<ModelInstance> listaConstructor = new Array<>();

    private float brilloEquilibrio = 0f;
    private float sacudida = 0f;
    private float enfoqueCons = 0f;
    private boolean eqPrevio = false;

    private static final int MAX_CONFETI = 30;

    private static final Color[] COLORES_CONFETI = {
        new Color(1f, 0.85f, 0.2f, 1f),
        new Color(0.3f, 0.9f, 1f, 1f),
        new Color(1f, 0.4f, 0.6f, 1f),
        new Color(0.5f, 1f, 0.5f, 1f),
        new Color(0.8f, 0.6f, 1f, 1f),
        new Color(1f, 0.6f, 0.2f, 1f)
    };

    private final ModelInstance[] confeti = new ModelInstance[MAX_CONFETI];
    private final float[] confX = new float[MAX_CONFETI];
    private final float[] confY = new float[MAX_CONFETI];
    private final float[] confZ = new float[MAX_CONFETI];
    private final float[] confVX = new float[MAX_CONFETI];
    private final float[] confVY = new float[MAX_CONFETI];
    private final float[] confVZ = new float[MAX_CONFETI];
    private final float[] confVida = new float[MAX_CONFETI];

    private final Color colorM = new Color(Color.WHITE);
    private final Color colorN = new Color(Color.WHITE);
    private final Color colorZona = new Color(0.2f, 0.8f, 0.5f, 1f);

    private Group capaEtiquetas;

    // Zona de la pantalla donde se dibuja el 3D (para convertir toques en rayos)
    private int vistaX, vistaY, vistaW, vistaH, backW = 1, backH = 1;
    private final Ray rayo = new Ray();
    private final Vector3 tmpA = new Vector3();
    private final Vector3 tmpB = new Vector3();

    // Estado del desafío
    private DesafioFormula ctDesafio;
    private int ctSubMetal = 0;
    private int ctSubNoMetal = 0;
    private int ctIntentos = 0;
    private int ctRacha = 0;
    private int ctAciertos = 0;
    private boolean ctResuelto = false;
    private boolean ctModoNombre = false;
    private String ctMensaje = "";

    private Label ctLabEnunciado;
    private Label ctLabCargas;
    private Label ctLabNivel;
    private final TextButton[] ctBtnNivel = new TextButton[DesafioFormula.NIVELES + 1];
    private Label ctLabFormula;
    private Label ctLabMensaje;
    private Label ctLabEstadisticas;
    private TextButton ctBtnModo;
    private TextButton ctBtnComprobar;
    private TextButton ctBtnSiguiente;
    private TextButton ctBtnMasM;
    private TextButton ctBtnMenosM;
    private TextButton ctBtnMasN;
    private TextButton ctBtnMenosN;

    // Toques sobre la escena 3D (solo cuando no tocan un botón)
    private final InputAdapter entrada3D = new InputAdapter() {
        @Override
        public boolean touchDown(int sx, int sy, int pointer, int button) {
            return constructorToque(sx, sy, pointer);
        }

        @Override
        public boolean touchDragged(int sx, int sy, int pointer) {
            return constructorArrastre(sx, sy, pointer);
        }

        @Override
        public boolean touchUp(int sx, int sy, int pointer, int button) {
            return constructorSoltar(pointer);
        }
    };

    // =====================================================
    // BALANCEO DE ECUACIONES 3D (capítulo 3)
    // =====================================================

    private static final int BAL_MAX_ATOMOS = 320;
    private static final int BAL_MAX_COEF = 9;
    private static final int ACIERTOS_PARA_SUBIR_BAL = 3;

    private static class Ecuacion {
        final int reactivos;
        final int[] solucion;
        final String[] formulas;

        Ecuacion(int reactivos, int[] solucion, String... formulas) {
            this.reactivos = reactivos;
            this.solucion = solucion;
            this.formulas = formulas;
        }
    }

    /** Forma de una molécula: posición de cada átomo respecto a su centro. */
    private static class Molecula {
        String[] simbolos;
        float[] ox;
        float[] oy;
        float[] oz;
        float[] radio;
        float ancho;
    }

    private static final Ecuacion[][] ECUACIONES = {
        {},
        {
            new Ecuacion(2, new int[]{2, 1, 2}, "H2", "O2", "H2O"),
            new Ecuacion(2, new int[]{1, 3, 2}, "N2", "H2", "NH3"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Na", "Cl2", "NaCl"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Mg", "O2", "MgO"),
            new Ecuacion(2, new int[]{1, 1, 2}, "H2", "Cl2", "HCl"),
            new Ecuacion(2, new int[]{2, 1, 2}, "Ca", "O2", "CaO")
        },
        {
            new Ecuacion(2, new int[]{1, 2, 1, 2}, "CH4", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{4, 3, 2}, "Fe", "O2", "Fe2O3"),
            new Ecuacion(2, new int[]{4, 3, 2}, "Al", "O2", "Al2O3"),
            new Ecuacion(1, new int[]{2, 2, 1}, "H2O2", "H2O", "O2"),
            new Ecuacion(1, new int[]{2, 2, 3}, "KClO3", "KCl", "O2"),
            new Ecuacion(2, new int[]{1, 2, 1, 1}, "Zn", "HCl", "ZnCl2", "H2"),
            new Ecuacion(2, new int[]{2, 2, 2, 1}, "Na", "H2O", "NaOH", "H2")
        },
        {
            new Ecuacion(2, new int[]{2, 7, 4, 6}, "C2H6", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{1, 5, 3, 4}, "C3H8", "O2", "CO2", "H2O"),
            new Ecuacion(2, new int[]{2, 6, 2, 3}, "Al", "HCl", "AlCl3", "H2"),
            new Ecuacion(2, new int[]{1, 3, 2, 3}, "Fe2O3", "CO", "Fe", "CO2"),
            new Ecuacion(2, new int[]{4, 5, 4, 6}, "NH3", "O2", "NO", "H2O")
        }
    };

    private static final String[] NOMBRES_NIVEL_BAL = {
        "",
        "Ecuaciones cortas (ej. H2 + O2)",
        "Más sustancias (ej. CH4 + O2)",
        "Ecuaciones largas (ej. C3H8 + O2)"
    };

    // Estado del desafío
    private Ecuacion balEc;
    private int[] balCoef;
    private String[] balElementos;
    private int[][] balCuenta;
    private int balNivel = 1;
    private int balNivelDesbloqueado = 1;
    private int balIntentos = 0;
    private int balRacha = 0;
    private int balMejorRacha = 0;
    private int balAciertos = 0;
    private final int[] aciertosBal = new int[4];
    private boolean balResuelto = false;
    private boolean balEqPrevio = false;
    private String balMensaje = "";
    private float brilloBal = 0f;

    // Interfaz
    private Label balLabNivel;
    private Label balLabEcuacion;
    private Label balLabMensaje;
    private Label balLabEstad;
    private Label[] balLabCoef;
    private Label[] balLabElem;
    private final TextButton[] balBtnNivel = new TextButton[4];
    private TextButton balBtnComprobar;
    private TextButton balBtnSiguiente;

    // Escena 3D
    private final ModelInstance[] balAtomos = new ModelInstance[BAL_MAX_ATOMOS];
    private final String[] balSim = new String[BAL_MAX_ATOMOS];
    private final float[] balX = new float[BAL_MAX_ATOMOS];
    private final float[] balY = new float[BAL_MAX_ATOMOS];
    private final float[] balZ = new float[BAL_MAX_ATOMOS];
    private final float[] balEsc = new float[BAL_MAX_ATOMOS];
    private final float[] balTX = new float[BAL_MAX_ATOMOS];
    private final float[] balTY = new float[BAL_MAX_ATOMOS];
    private final float[] balTZ = new float[BAL_MAX_ATOMOS];
    private final float[] balTEsc = new float[BAL_MAX_ATOMOS];
    private ModelInstance balFlecha1;
    private ModelInstance balFlecha2;
    private final Array<ModelInstance> listaBalanceo = new Array<>();
    private final HashMap<String, Molecula> cacheMoleculas = new HashMap<>();
    private final HashMap<String, Color> cacheColorAtomo = new HashMap<>();

    // Estado de la prueba
    private int quizIndice = 0;
    private int quizPuntos = 0;
    private int quizSeleccion = -1;
    private int quizMejor = 0;
    private int quizXpGanado = 0;
    private boolean quizRespondida = false;

    private static final Color AZUL_FONDO = new Color(0.015f, 0.025f, 0.065f, 1f);
    private static final Color CIAN = new Color(0.10f, 0.85f, 1f, 1f);
    private static final Color BLANCO = new Color(0.94f, 0.97f, 1f, 1f);
    private static final Color GRIS_AZUL = new Color(0.65f, 0.80f, 0.91f, 1f);

    // =====================================================
    // INICIO
    // =====================================================

    @Override
    public void create() {

        prefs = Gdx.app.getPreferences("chemlab");
        cargarProgreso();
        crearSonidos();

        cargarElementos();

        crearEscenario3D();

        viewportUI = new ScreenViewport();
        viewportUI.setUnitsPerPixel(1f / calcularEscalaUI(Gdx.graphics.getHeight()));

        stage = new Stage(viewportUI);

        crearSkin();

        // ESC (PC) y Atrás (Android).
        // Se usa un InputAdapter porque stage.clear() elimina los listeners del root.
        InputAdapter teclado = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if ((keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK)
                    && fichaAbierta()) {
                    cerrarFicha();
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

        // La primera vez se muestra CÓMO SE JUEGA; después se entra directo al menú.
        if (!ayudaVista) {
            ayudaVista = true;
            guardarProgreso();
            irA(Pantalla.AYUDA);
        } else {
            irA(Pantalla.MENU);
        }
    }

    /**
     * La interfaz está diseñada para unos 560 px de alto.
     * En pantallas con más píxeles (casi todos los teléfonos) se amplía
     * para que no se vea diminuta. En una ventana pequeña de PC queda en 1.
     */
    private boolean fuenteConSubindices = false;

    /**
     * Usa assets/fuente.ttf (nítida, con flechas y subíndices) si FreeType está
     * instalado. Si no, usa la fuente simple y el juego funciona igual.
     */
    private BitmapFont crearFuente() {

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

    private static final String SUBINDICES = "₀₁₂₃₄₅₆₇₈₉";

    /** Con la fuente TTF escribe H₂O y →; con la fuente simple deja el texto igual. */
    private String bonita(String texto) {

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

    // =====================================================
    // NAVEGACIÓN
    // =====================================================

    private void irA(Pantalla destino) {

        // Al salir de Soluciones, la escena 3D vuelve a su estado normal.
        if (pantallaActual == Pantalla.SOLUCIONES && destino != Pantalla.SOLUCIONES) {
            reiniciarEscena();
        }

        pantallaActual = destino;

        if (destino != Pantalla.CONSTRUCTOR && destino != Pantalla.LABORATORIO
            && destino != Pantalla.BALANCEO && destino != Pantalla.REACCIONES
            && destino != Pantalla.SOLUCIONES) {
            ultimaPantallaDr = null;
        }

        if (destino == Pantalla.MENU) {
            consejoActual = MathUtils.random(CONSEJOS.length - 1);
        }

        reconstruir();
    }

    private void reconstruir() {

        switch (pantallaActual) {

            case MENU:
                construirMenu();
                break;

            case LABORATORIO:
                construirLaboratorio();
                break;

            case APRENDER:
                construirAprendizaje();
                break;

            case PRUEBA:
                construirPrueba();
                break;

            case CONSTRUCTOR:
                construirConstructor();
                break;

            case BALANCEO:
                construirBalanceo();
                break;

            case REACCIONES:
                construirReacciones();
                break;

            case SOLUCIONES:
                construirSoluciones();
                break;

            case RETOS:
                construirRetos();
                break;

            case AYUDA:
                construirAyuda();
                break;
        }
    }

    private void reconstruirSinAnimar() {
        boolean anterior = animarTransiciones;
        animarTransiciones = false;
        reconstruir();
        animarTransiciones = anterior;
    }

    // =====================================================
    // ESCENARIO 3D: CREACIÓN
    // =====================================================

    private void crearEscenario3D() {

        modelBatch = new ModelBatch();

        environment = new Environment();

        environment.set(
            new ColorAttribute(ColorAttribute.AmbientLight, 0.75f, 0.78f, 0.90f, 1f)
        );

        environment.add(
            new DirectionalLight().set(0.9f, 0.9f, 1f, -1f, -0.8f, -0.2f)
        );

        camera3D = new PerspectiveCamera(
            67,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        camera3D.near = 0.1f;
        camera3D.far = 100f;

        actualizarCamara();

        ModelBuilder builder = new ModelBuilder();

        long attr =
            VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal;

        // MESA
        Model mesa = registrar(
            builder.createBox(
                8f, 0.4f, 4f,
                crearMaterial(new Color(0.08f, 0.18f, 0.32f, 1f), 1f, 32f),
                attr
            )
        );

        mesaInstancia = agregarInstancia(mesa, 0f, 0f, 0f);

        // VASO DE PRECIPITADOS
        Model vasoCristal = registrar(
            builder.createCylinder(
                1.1f, 1.7f, 1.1f, 28,
                crearMaterial(new Color(0.70f, 0.92f, 1f, 1f), 0.28f, 64f),
                attr
            )
        );

        // El líquido mide 1.0 de alto: se escala en Y según el nivel.
        Model vasoLiquido = registrar(
            builder.createCylinder(
                0.98f, 1.0f, 0.98f, 28,
                crearMaterial(new Color(0.12f, 0.72f, 0.88f, 1f), 0.85f, 48f),
                attr
            )
        );

        vasoLiquido3D = agregarInstancia(vasoLiquido, VASO_X, 0.71f, 0f);
        vasoCristal3D = agregarInstancia(vasoCristal, VASO_X, 1.05f, 0f);

        // BURBUJAS
        modeloBurbuja = registrar(
            builder.createSphere(
                0.09f, 0.09f, 0.09f, 10, 10,
                crearMaterial(new Color(0.85f, 0.98f, 1f, 1f), 0.6f, 80f),
                attr
            )
        );

        for (int i = 0; i < NUM_BURBUJAS; i++) {

            burbujas[i] = agregarInstancia(modeloBurbuja, VASO_X, 0.4f, 0f);

            burbujaFase[i] = MathUtils.random();
            burbujaVelocidad[i] = MathUtils.random(0.12f, 0.28f);
            burbujaRadio[i] = MathUtils.random(0.08f, 0.32f);
            burbujaEscala[i] = MathUtils.random(0.6f, 1.4f);
        }

        for (int i = 0; i < NUM_BURBUJAS_MATRAZ; i++) {

            burbujasMatraz.add(new ModelInstance(modeloBurbuja));

            burbMFase[i] = MathUtils.random();
            burbMVel[i] = MathUtils.random(0.35f, 0.75f);
            burbMRad[i] = MathUtils.random(0.2f, 0.95f);
        }

        // MATRAZ
        Color cristalMatraz = new Color(0.80f, 0.70f, 1f, 1f);

        // El líquido del matraz mide 1.15 de diámetro: se escala según el nivel.
        Model matrazLiquidoModel = registrar(
            builder.createSphere(
                1.15f, 1.15f, 1.15f, 24, 24,
                crearMaterial(new Color(0.55f, 0.28f, 0.90f, 1f), 0.9f, 48f),
                attr
            )
        );

        Model cuerpoModel = registrar(
            builder.createSphere(
                1.5f, 1.5f, 1.5f, 24, 24,
                crearMaterial(cristalMatraz, 0.30f, 64f),
                attr
            )
        );

        Model cuelloModel = registrar(
            builder.createCylinder(
                0.55f, 1.1f, 0.55f, 20,
                crearMaterial(cristalMatraz, 0.30f, 64f),
                attr
            )
        );

        matrazLiquido = agregarInstancia(matrazLiquidoModel, MATRAZ_X, MATRAZ_Y - 0.1f, 0f);
        matrazCuerpo = agregarInstancia(cuerpoModel, MATRAZ_X, MATRAZ_Y, 0f);
        matrazCuello = agregarInstancia(cuelloModel, MATRAZ_X, CUELLO_Y, 0f);

        // CHORRO DE LÍQUIDO (cilindro de 1.0 de alto que se estira) Y GOTAS
        Model chorroModel = registrar(
            builder.createCylinder(
                0.10f, 1f, 0.10f, 12,
                crearMaterial(Color.WHITE, 0.9f, 60f),
                attr
            )
        );

        corriente = new ModelInstance(chorroModel);

        Model gotaModel = registrar(
            builder.createSphere(
                0.11f, 0.11f, 0.11f, 8, 8,
                crearMaterial(Color.WHITE, 0.9f, 60f),
                attr
            )
        );

        for (int i = 0; i < NUM_GOTAS; i++) {
            gotas[i] = new ModelInstance(gotaModel);
        }

        crearModelosConstructor(builder, attr);

        reiniciarEscena();
    }

    private Model registrar(Model modelo) {
        modelos.add(modelo);
        return modelo;
    }

    private ModelInstance agregarInstancia(Model modelo, float x, float y, float z) {
        ModelInstance instancia = new ModelInstance(modelo);
        instancia.transform.setToTranslation(x, y, z);
        instances.add(instancia);
        return instancia;
    }

    /** Material con brillo. Si alpha < 1 es translúcido (cristal / líquido / burbujas). */
    private Material crearMaterial(Color color, float alpha, float brillo) {

        Material m = new Material(
            ColorAttribute.createDiffuse(color),
            ColorAttribute.createSpecular(Color.WHITE),
            FloatAttribute.createShininess(brillo)
        );

        if (alpha < 1f) {

            m.set(new BlendingAttribute(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA,
                alpha
            ));

            m.set(IntAttribute.createCullFace(GL20.GL_NONE));

            // Los objetos translúcidos no escriben profundidad,
            // así el líquido se ve a través del cristal.
            m.set(new DepthTestAttribute(GL20.GL_LEQUAL, false));
        }

        return m;
    }

    /** Cambia el color difuso de una instancia sin crear objetos nuevos. */
    private void colorear(ModelInstance instancia, Color color) {

        ColorAttribute atributo =
            (ColorAttribute) instancia.materials.get(0).get(ColorAttribute.Diffuse);

        if (atributo != null) {
            atributo.color.set(color);
        }
    }

    private void actualizarCamara() {

        float x = MathUtils.sin(tiempo * 0.35f) * MathUtils.lerp(1.6f, 1.0f, enfoqueLab);
        float y = MathUtils.lerp(5f, 4.4f, enfoqueLab);
        float z = MathUtils.lerp(10f, 9.4f, enfoqueLab);
        float mirarY = MathUtils.lerp(0.8f, 1.7f, enfoqueLab);

        // Cámara del constructor: más centrada y desde arriba.
        x = MathUtils.lerp(x, 0f, enfoqueCons);
        y = MathUtils.lerp(y, 4.6f, enfoqueCons);
        z = MathUtils.lerp(z, 8.8f, enfoqueCons);
        mirarY = MathUtils.lerp(mirarY, 0.6f, enfoqueCons);

        camera3D.position.set(x, y, z);
        camera3D.up.set(0f, 1f, 0f);
        camera3D.lookAt(0f, mirarY, 0f);
        camera3D.update();
    }

    // =====================================================
    // MEZCLA EN 3D: LÓGICA
    // =====================================================

    /** Deja la escena lista con los reactivos seleccionados. */
    private void reiniciarEscena() {

        modoReacciones = false;
        reacGas = false;
        reacSolido = false;

        mezclando = false;
        reaccionTerminada = false;
        tiempoMezcla = 0f;

        vasoX = VASO_X;
        vasoY = VASO_BASE_Y;
        vasoAng = 0f;

        nivelVaso = NIVEL_VASO_INI;
        nivelMatraz = NIVEL_MATRAZ_INI;

        envFlujo = 0f;
        efervescencia = 0f;

        colorA.set(colorElemento(listaMetales.get(indiceMetal)));
        colorB.set(colorElemento(listaNoMetales.get(indiceNoMetal)));
        colorP.set(colorA).lerp(colorB, 0.5f).lerp(Color.WHITE, 0.40f);
        colorMatraz.set(colorB);

        setEstado("Listo para mezclar.");
        bloquearControles(false);
    }

    private void setEstado(String texto) {

        if (!texto.equals(estadoMezcla)) {
            estadoMezcla = texto;

            if (labEstado != null) {
                labEstado.setText(texto);
            }
        }
    }

    private void bloquearControles(boolean bloqueado) {

        TextButton[] botones = {btnMetal, btnNoMetal, btnMetalPrev, btnNoMetalPrev, btnValencia, btnVer, btnMezclar,
            btnPred1, btnPred2, btnPred3, btnPista};

        for (TextButton boton : botones) {
            if (boton != null) {
                boton.setDisabled(bloqueado);
                boton.getColor().a = bloqueado ? 0.5f : 1f;
            }
        }
    }

    /**
     * Posición de la base del vaso para que su labio quede sobre el matraz,
     * con una inclinación dada (en grados).
     */
    private void poseVertido(float grados, Vector3 salida) {

        float r = grados * MathUtils.degreesToRadians;
        float c = MathUtils.cos(r);
        float s = MathUtils.sin(r);

        // Posición del labio al girar el vaso "grados" hacia la derecha.
        float dx = LABIO_X * c + LABIO_Y * s;
        float dy = -LABIO_X * s + LABIO_Y * c;

        salida.set(LABIO_OBJETIVO_X - dx, LABIO_OBJETIVO_Y - dy, 0f);
    }

    /** Avanza la animación: acercar, verter (con reacción) y regresar. */
    private void actualizarMezcla(float delta) {

        float objetivoEfer = 0f;
        float objetivoFlujo = 0f;

        if (mezclando) {

            tiempoMezcla += delta;

            float t = tiempoMezcla;
            float finVertido = T_ACERCAR + T_VERTER;
            float fin = finVertido + T_REGRESAR;

            if (t < T_ACERCAR) {

                // 1) El vaso se acerca al matraz y se inclina.
                float k = Interpolation.smooth.apply(t / T_ACERCAR);

                poseVertido(ANGULO_VERTIDO_INI, tmpV);

                vasoX = MathUtils.lerp(VASO_X, tmpV.x, k);
                vasoY = MathUtils.lerp(VASO_BASE_Y, tmpV.y, k);
                vasoAng = MathUtils.lerp(0f, ANGULO_VERTIDO_INI, k);

                setEstado("Acercando el vaso al matraz...");

            } else if (t < finVertido) {

                // 2) Vertido: el nivel baja en el vaso, sube en el matraz y cambia el color.
                float p = (t - T_ACERCAR) / T_VERTER;

                float angulo = MathUtils.lerp(ANGULO_VERTIDO_INI, ANGULO_VERTIDO_FIN, p);

                poseVertido(angulo, tmpV);

                vasoX = tmpV.x;
                vasoY = tmpV.y;
                vasoAng = angulo;

                nivelVaso = MathUtils.lerp(NIVEL_VASO_INI, NIVEL_VASO_FIN, p);
                nivelMatraz = MathUtils.lerp(NIVEL_MATRAZ_INI, NIVEL_MATRAZ_FIN, p);

                // El chorro aparece y desaparece suavemente.
                objetivoFlujo = MathUtils.clamp(Math.min(p / 0.12f, (1f - p) / 0.12f), 0f, 1f);
                objetivoEfer = hayEfectoMatraz() ? 1f : 0f;

                float reaccion = Interpolation.fade.apply(p);

                colorMatraz.set(colorB).lerp(colorP, reaccion);

                setEstado("Vertiendo... ¡la reacción está ocurriendo!");

            } else if (t < fin) {

                // 3) El vaso regresa a su sitio.
                float k = Interpolation.smooth.apply((t - finVertido) / T_REGRESAR);

                poseVertido(ANGULO_VERTIDO_FIN, tmpV);

                vasoX = MathUtils.lerp(tmpV.x, VASO_X, k);
                vasoY = MathUtils.lerp(tmpV.y, VASO_BASE_Y, k);
                vasoAng = MathUtils.lerp(ANGULO_VERTIDO_FIN, 0f, k);

                nivelVaso = NIVEL_VASO_FIN;
                nivelMatraz = NIVEL_MATRAZ_FIN;
                colorMatraz.set(colorP);

                objetivoEfer = hayEfectoMatraz() ? 0.6f : 0f;

                setEstado("Terminando la reacción...");

            } else {

                // 4) Fin.
                mezclando = false;
                reaccionTerminada = true;

                vasoX = VASO_X;
                vasoY = VASO_BASE_Y;
                vasoAng = 0f;

                if (modoReacciones) {

                    terminarReaccion();

                } else {

                    registrarDescubrimiento();
                    publicarResultado();

                    decir("¡Se formó " + nombreCompuestoActual() + "! Practica su fórmula en el Constructor.");
                }

                setEstado("¡Reacción completada!");
                bloquearControles(false);
            }
        }

        // Un precipitado se queda cayendo despacio al terminar la reacción.
        if (reaccionTerminada && modoReacciones && reacSolido && !reacGas) {
            objetivoEfer = 0.35f;
        }

        // Suaviza la intensidad del chorro y de la efervescencia.
        envFlujo += (objetivoFlujo - envFlujo) * Math.min(1f, delta * 12f);
        efervescencia += (objetivoEfer - efervescencia) * Math.min(1f, delta * 2.5f);

        if (envFlujo < 0.001f) envFlujo = 0f;
        if (efervescencia < 0.001f) efervescencia = 0f;
    }

    // =====================================================
    // MEZCLA EN 3D: APLICAR POSES A LOS MODELOS
    // =====================================================

    private float escalaLiquidoMatraz() {
        return 0.30f + 0.70f * nivelMatraz;
    }

    private float fondoLiquidoMatraz() {
        return MATRAZ_Y - 0.1f - RADIO_LIQUIDO_MATRAZ + flotaMatraz;
    }

    private void aplicarVaso() {

        // Base del vaso: traslación + inclinación hacia la derecha.
        matVaso.setToTranslation(vasoX, vasoY, 0f).rotate(Vector3.Z, -vasoAng);

        float h = Math.max(0.02f, ALTO_LIQUIDO_VASO * nivelVaso);

        vasoCristal3D.transform.set(matVaso).translate(0f, 0.85f, 0f);

        vasoLiquido3D.transform.set(matVaso)
            .translate(0f, 0.01f + h / 2f, 0f)
            .scale(1f, h, 1f);

        colorear(vasoLiquido3D, colorA);
    }

    private void aplicarBurbujasVaso() {

        float h = ALTO_LIQUIDO_VASO * nivelVaso;

        // Si casi no queda líquido las burbujas desaparecen.
        float visible = MathUtils.clamp((h - 0.15f) / 0.3f, 0f, 1f);

        for (int i = 0; i < NUM_BURBUJAS; i++) {

            float ciclo = (tiempo * burbujaVelocidad[i] + burbujaFase[i]) % 1f;

            float yLocal = 0.12f + ciclo * Math.max(0.01f, h - 0.25f);

            float angulo = tiempo * 2f + burbujaFase[i] * MathUtils.PI2;

            float xLocal = MathUtils.sin(angulo) * burbujaRadio[i];
            float zLocal = MathUtils.cos(angulo) * burbujaRadio[i];

            // Las burbujas viajan con el vaso (también al inclinarse).
            tmpV.set(xLocal, yLocal, zLocal).mul(matVaso);

            float escala = Math.max(0.001f, burbujaEscala[i] * visible);

            burbujas[i].transform
                .setToTranslation(tmpV)
                .scale(escala, escala, escala);
        }
    }

    private void aplicarMatraz() {

        flotaMatraz = MathUtils.sin(tiempo * 1.6f) * 0.05f;
        temblorMatraz = MathUtils.sin(tiempo * 45f) * 0.018f * efervescencia;

        float x = MATRAZ_X + temblorMatraz;

        matrazCuerpo.transform.setToTranslation(x, MATRAZ_Y + flotaMatraz, 0f);
        matrazCuello.transform.setToTranslation(x, CUELLO_Y + flotaMatraz, 0f);

        float s = escalaLiquidoMatraz();

        matrazLiquido.transform
            .setToTranslation(x, fondoLiquidoMatraz() + RADIO_LIQUIDO_MATRAZ * s, 0f)
            .scale(s, s, s);

        colorear(matrazLiquido, colorMatraz);
    }

    private void aplicarBurbujasMatraz() {

        if (efervescencia <= 0.03f) {
            return;
        }

        float s = escalaLiquidoMatraz();
        float radio = RADIO_LIQUIDO_MATRAZ * s;
        float fondo = fondoLiquidoMatraz();
        float alto = 2f * radio;

        // Las burbujas toman el color del producto, aclarado.
        boolean cae = reacSolido && !reacGas;

        Color colorBurbuja = cae
            ? new Color(colorSolido)
            : new Color(colorMatraz).lerp(Color.WHITE, 0.6f);

        for (int i = 0; i < NUM_BURBUJAS_MATRAZ; i++) {

            ModelInstance burbuja = burbujasMatraz.get(i);

            float ciclo = (tiempo * burbMVel[i] + burbMFase[i]) % 1f;

            float avance = cae ? 1f - ciclo : ciclo;

            float y = fondo + 0.08f + avance * Math.max(0.05f, alto - 0.15f);

            // Radio disponible dentro de la esfera a esa altura.
            float dy = (y - fondo) - radio;
            float maxR = (float) Math.sqrt(Math.max(0f, radio * radio - dy * dy)) * 0.75f;

            float angulo = tiempo * 3f + burbMFase[i] * MathUtils.PI2;

            float x = MATRAZ_X + temblorMatraz + MathUtils.sin(angulo) * maxR * burbMRad[i];
            float z = MathUtils.cos(angulo) * maxR * burbMRad[i];

            float escala = Math.max(0.001f, (0.7f + 0.6f * burbMRad[i]) * efervescencia);

            burbuja.transform.setToTranslation(x, y, z).scale(escala, escala, escala);

            colorear(burbuja, colorBurbuja);
        }
    }

    private void aplicarCorriente() {

        if (envFlujo <= 0.03f) {
            return;
        }

        float x = LABIO_OBJETIVO_X;
        float yArriba = LABIO_OBJETIVO_Y;
        float yAbajo = fondoLiquidoMatraz() + 2f * RADIO_LIQUIDO_MATRAZ * escalaLiquidoMatraz();

        float largo = Math.max(0.05f, yArriba - yAbajo);

        float grosor = envFlujo * (1f + 0.15f * MathUtils.sin(tiempo * 30f));

        corriente.transform
            .setToTranslation(x, yAbajo + largo / 2f, 0f)
            .scale(grosor, largo, grosor);

        colorear(corriente, colorA);

        // Gotas que caen por el chorro para dar sensación de movimiento.
        for (int i = 0; i < NUM_GOTAS; i++) {

            float f = (tiempo * 2.2f + i / (float) NUM_GOTAS) % 1f;

            float y = yArriba - f * largo;

            float gx = x + MathUtils.sin(i * 2.1f + tiempo * 9f) * 0.03f;

            float escala = Math.max(0.001f, envFlujo * (0.7f + 0.3f * MathUtils.sin(i * 1.7f)));

            gotas[i].transform.setToTranslation(gx, y, 0f).scale(escala, escala, escala);

            colorear(gotas[i], colorA);
        }
    }

    private void animarEscenario3D(float delta) {

        tiempo += delta;

        float objetivo = (pantallaActual == Pantalla.LABORATORIO
            || pantallaActual == Pantalla.REACCIONES
            || pantallaActual == Pantalla.SOLUCIONES) ? 1f : 0f;
        enfoqueLab += (objetivo - enfoqueLab) * Math.min(1f, delta * 3f);

        float objetivoCons = (pantallaActual == Pantalla.CONSTRUCTOR
            || pantallaActual == Pantalla.BALANCEO) ? 1f : 0f;
        enfoqueCons += (objetivoCons - enfoqueCons) * Math.min(1f, delta * 3f);

        actualizarCamara();
        actualizarMezcla(delta);

        if (pantallaActual == Pantalla.SOLUCIONES) {
            actualizarSolucion3D(delta);
        }

        aplicarVaso();
        aplicarBurbujasVaso();
        aplicarMatraz();
        aplicarBurbujasMatraz();
        aplicarCorriente();

        if (pantallaActual == Pantalla.CONSTRUCTOR) {
            actualizarConstructor3D(delta);
        } else if (pantallaActual == Pantalla.BALANCEO) {
            actualizarBalanceo3D(delta);
        }
    }

    // =====================================================
    // SKIN Y ESTILOS
    // =====================================================

    private void crearSkin() {

        skin = new Skin();

        fuente = crearFuente();

        fuente.getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        fuente.setUseIntegerPositions(false);

        // Guarda la escala base y aplica el tamaño de texto elegido.
        escalaBaseFuente = fuente.getData().scaleX;
        aplicarTamanoTexto();

        skin.add("fuente", fuente);

        // PANELES Y TARJETAS
        agregarFondo("panel",
            new Color(0.025f, 0.055f, 0.13f, 0.90f),
            new Color(0.10f, 0.65f, 0.90f, 0.95f), 3f);

        agregarFondo("tarjeta",
            new Color(0.055f, 0.12f, 0.22f, 0.96f),
            new Color(0.12f, 0.48f, 0.70f, 0.85f), 2f);

        agregarFondo("badge",
            new Color(0.03f, 0.30f, 0.42f, 1f),
            new Color(0.12f, 0.80f, 1f, 1f), 2f);

        // BOTONES
        agregarFondo("botonCian",
            new Color(0.02f, 0.55f, 0.75f, 1f),
            new Color(0.35f, 0.93f, 1f, 1f), 3f);

        agregarFondo("botonVerde",
            new Color(0.06f, 0.50f, 0.30f, 1f),
            new Color(0.35f, 0.95f, 0.65f, 1f), 3f);

        agregarFondo("botonNaranja",
            new Color(0.75f, 0.30f, 0.05f, 1f),
            new Color(1f, 0.70f, 0.30f, 1f), 3f);

        agregarFondo("botonMorado",
            new Color(0.32f, 0.18f, 0.65f, 1f),
            new Color(0.70f, 0.55f, 1f, 1f), 3f);

        // BARRA DE EXPERIENCIA (parches pequeños: el mínimo es 16 px de alto)
        agregarFondo("barraFondo",
            new Color(0.025f, 0.07f, 0.13f, 1f),
            new Color(0.10f, 0.35f, 0.50f, 1f),
            2f, 24, 6f, 8);

        agregarFondo("barraProgreso",
            new Color(0.05f, 0.80f, 0.95f, 1f),
            new Color(0.40f, 0.95f, 1f, 1f),
            2f, 24, 6f, 8);

        // AVATAR
        agregarCirculo("avatar",
            new Color(0.05f, 0.65f, 0.85f, 1f),
            new Color(0.40f, 0.93f, 1f, 1f));

        // PIXEL BLANCO (se tiñe para oscurecer el fondo detrás de las ventanas)
        Pixmap pix = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pix.setColor(Color.WHITE);
        pix.fill();

        Texture texPixel = new Texture(pix);
        pix.dispose();

        skin.add("pixel_tex", texPixel);
        skin.add("pixel", new TextureRegionDrawable(new TextureRegion(texPixel)), Drawable.class);

        crearEstiloBoton("jugar", "botonCian");
        crearEstiloBoton("aprender", "botonVerde");
        crearEstiloBoton("retos", "botonNaranja");
        crearEstiloBoton("volver", "botonMorado");

        crearEstiloTexto("texto", BLANCO);
        crearEstiloTexto("titulo", CIAN);
        crearEstiloTexto("detalle", GRIS_AZUL);
        crearEstiloTexto("ok", new Color(0.40f, 1f, 0.60f, 1f));
        crearEstiloTexto("alerta", new Color(1f, 0.50f, 0.40f, 1f));
    }

    private void crearEstiloTexto(String nombre, Color color) {

        Label.LabelStyle estilo = new Label.LabelStyle();

        estilo.font = fuente;
        estilo.fontColor = color;

        skin.add(nombre, estilo);
    }

    private void crearEstiloBoton(String nombre, String fondo) {

        TextButton.TextButtonStyle estilo = new TextButton.TextButtonStyle();

        estilo.up = skin.getDrawable(fondo);

        // Al pasar el cursor el feedback es el zoom (ver crearBoton).
        // Al presionar se oscurece.
        estilo.down = skin.newDrawable(fondo, new Color(0.75f, 0.75f, 0.75f, 1f));

        estilo.font = fuente;
        estilo.fontColor = Color.WHITE;

        skin.add(nombre, estilo);
    }

    // =====================================================
    // FONDOS REDONDEADOS (NINEPATCH)
    // =====================================================

    private void agregarFondo(String nombre, Color relleno, Color borde, float grosor) {
        agregarFondo(nombre, relleno, borde, grosor, 64, 18f, 20);
    }

    private void agregarFondo(
        String nombre,
        Color relleno,
        Color borde,
        float grosor,
        int tam,
        float radio,
        int corte
    ) {

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float d = distanciaRedondeada(x + 0.5f, y + 0.5f, tam, tam, radio);

                // Cobertura de la forma (antialiasing de ~1 px).
                float cobertura = MathUtils.clamp(0.5f - d, 0f, 1f);

                // 0 = borde, 1 = relleno.
                float mezcla = MathUtils.clamp(-d - grosor + 0.5f, 0f, 1f);

                float r = MathUtils.lerp(borde.r, relleno.r, mezcla);
                float g = MathUtils.lerp(borde.g, relleno.g, mezcla);
                float b = MathUtils.lerp(borde.b, relleno.b, mezcla);
                float a = MathUtils.lerp(borde.a, relleno.a, mezcla) * cobertura;

                pixmap.setColor(r, g, b, a);
                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);

        textura.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();

        NinePatch patch = new NinePatch(textura, corte, corte, corte, corte);

        skin.add(nombre + "_tex", textura);
        skin.add(nombre, new NinePatchDrawable(patch), Drawable.class);
    }

    private float distanciaRedondeada(
        float x,
        float y,
        float ancho,
        float alto,
        float radio
    ) {

        float cx = ancho / 2f;
        float cy = alto / 2f;

        float qx = Math.abs(x - cx) - (cx - radio);
        float qy = Math.abs(y - cy) - (cy - radio);

        float ex = Math.max(qx, 0f);
        float ey = Math.max(qy, 0f);

        float exterior = (float) Math.sqrt(ex * ex + ey * ey);
        float interior = Math.min(Math.max(qx, qy), 0f);

        return exterior + interior - radio;
    }

    // =====================================================
    // AVATAR CIRCULAR (CON ANTIALIASING)
    // =====================================================

    private void agregarCirculo(String nombre, Color relleno, Color borde) {

        final int tam = 64;
        final float radio = 30f;
        final float grosor = 3f;

        Pixmap pixmap = new Pixmap(tam, tam, Pixmap.Format.RGBA8888);

        pixmap.setBlending(Pixmap.Blending.None);

        for (int y = 0; y < tam; y++) {
            for (int x = 0; x < tam; x++) {

                float dx = x + 0.5f - tam / 2f;
                float dy = y + 0.5f - tam / 2f;

                float d = (float) Math.sqrt(dx * dx + dy * dy) - radio;

                float cobertura = MathUtils.clamp(0.5f - d, 0f, 1f);
                float mezcla = MathUtils.clamp(-d - grosor + 0.5f, 0f, 1f);

                pixmap.setColor(
                    MathUtils.lerp(borde.r, relleno.r, mezcla),
                    MathUtils.lerp(borde.g, relleno.g, mezcla),
                    MathUtils.lerp(borde.b, relleno.b, mezcla),
                    cobertura
                );

                pixmap.drawPixel(x, y);
            }
        }

        Texture textura = new Texture(pixmap);

        textura.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        pixmap.dispose();

        skin.add(nombre + "_tex", textura);

        skin.add(
            nombre,
            new TextureRegionDrawable(new TextureRegion(textura)),
            Drawable.class
        );
    }

    // =====================================================
    // COMPONENTES REUTILIZABLES
    // =====================================================

    /**
     * Escala base de la fuente (ya ajustada a la pantalla y al tamaño de texto elegido).
     * Label.setFontScale REEMPLAZA la escala de la fuente, no la multiplica,
     * así que todo setFontScale debe multiplicarse por este valor.
     */
    private float escalaFuente() {
        return fuente.getData().scaleX;
    }

    /** Cambia el tamaño de todas las letras según la opción elegida (pequeño/mediano/grande). */
    private void aplicarTamanoTexto() {
        float escala = escalaBaseFuente * TAMANOS_TEXTO[tamanoTexto];
        fuente.getData().setScale(escala, escala);
    }

    private void centrarOrigen(Actor actor) {
        actor.setOrigin(actor.getWidth() / 2f, actor.getHeight() / 2f);
    }

    private TextButton crearBoton(String texto, String estilo) {

        final TextButton boton = new TextButton(texto, skin, estilo);

        boton.getLabel().setFontScale(1.08f * escalaFuente());

        boton.setTransform(true);

        boton.addListener(new InputListener() {

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {

                if (pointer == -1) {
                    centrarOrigen(boton);
                    boton.addAction(Actions.scaleTo(1.04f, 1.04f, 0.12f, Interpolation.smooth));
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {

                if (pointer == -1) {
                    centrarOrigen(boton);
                    boton.addAction(Actions.scaleTo(1f, 1f, 0.12f, Interpolation.smooth));
                }
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                reproducir(sndClic);

                centrarOrigen(boton);

                // Si el cursor sigue encima, vuelve al tamaño de hover y no a 1.
                float escalaFinal = boton.isOver() ? 1.04f : 1f;

                boton.clearActions();

                boton.addAction(Actions.sequence(
                    Actions.scaleTo(0.96f, 0.96f, 0.06f),
                    Actions.scaleTo(escalaFinal, escalaFinal, 0.10f)
                ));

                return false;
            }
        });

        return boton;
    }

    private Label crearLabel(String texto, String estilo, float escala) {

        Label label = new Label(texto, skin, estilo);

        label.setFontScale(escala * escalaFuente());

        return label;
    }

    private Label crearParrafo(String texto, String estilo) {

        Label label = new Label(texto, skin, estilo);

        label.setWrap(true);
        label.setAlignment(Align.center);

        return label;
    }

    private Table crearTarjeta() {

        Table tarjeta = new Table();

        tarjeta.setBackground(skin.getDrawable("tarjeta"));
        tarjeta.pad(22f);

        return tarjeta;
    }

    /** Lista con viñetas alineada a la izquierda. */
    private Table crearLista(String[] items, float ancho) {

        Table lista = new Table();

        for (String item : items) {

            lista.add(crearLabel("»", "titulo", 1.1f))
                .top()
                .padRight(10f);

            Label texto = new Label(item, skin, "texto");
            texto.setWrap(true);

            lista.add(texto)
                .width(ancho - 34f)
                .left()
                .padBottom(9f)
                .row();
        }

        return lista;
    }

    private void agregarVolver(Table tabla, float ancho, float alto) {

        TextButton volver = crearBoton("VOLVER AL MENÚ", "volver");

        tabla.add(volver)
            .width(ancho)
            .height(alto);

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.MENU);
            }
        });
    }

    // =====================================================
    // ANIMACIÓN DE ENTRADA
    // =====================================================

    /**
     * El actor ya debe tener su layout calculado (tamaño real),
     * si no el origen quedaría en la esquina.
     */
    private void animarEntrada(Group actor) {

        if (!animarTransiciones) {
            return;
        }

        actor.setTransform(true);

        centrarOrigen(actor);

        actor.getColor().a = 0f;
        actor.setScale(0.94f);

        actor.addAction(Actions.parallel(
            Actions.fadeIn(0.40f, Interpolation.fade),
            Actions.scaleTo(1f, 1f, 0.40f, Interpolation.pow3Out)
        ));
    }

    /**
     * Coloca un contenido centrado dentro de un ScrollPane,
     * para que nunca se corte en pantallas bajas.
     */
    private void colocarCentrado(Table contenido, float ancho) {

        ScrollPane scroll = new ScrollPane(contenido, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table pantalla = new Table();

        pantalla.setFillParent(true);
        pantalla.center();

        pantalla.add(scroll)
            .width(ancho)
            .maxHeight(stage.getViewport().getWorldHeight() - 24f);

        stage.addActor(pantalla);

        // stage.clear() quita el foco del scroll: sin esto la rueda del mouse no funciona.
        stage.setScrollFocus(scroll);

        // Calcula el layout para conocer los tamaños reales antes de animar.
        pantalla.validate();
        scroll.validate();
        contenido.validate();

        animarEntrada(contenido);
    }

    // =====================================================
    // BARRA DE EXPERIENCIA
    // =====================================================

    private ProgressBar crearBarraExperiencia() {

        ProgressBar.ProgressBarStyle estilo = new ProgressBar.ProgressBarStyle();

        estilo.background = skin.getDrawable("barraFondo");
        estilo.knobBefore = skin.getDrawable("barraProgreso");

        ProgressBar barra = new ProgressBar(0f, 100f, 1f, false, estilo);

        barra.setAnimateDuration(0.5f);
        barra.setValue(experiencia % 100);

        return barra;
    }

    // =====================================================
    // MENÚ PRINCIPAL
    // =====================================================

    private void construirMenu() {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        float anchoPanel = Math.min(570f, stage.getViewport().getWorldWidth() - 32f);
        float interior = anchoPanel - 48f;

        Table panel = new Table();

        panel.setBackground(skin.getDrawable("panel"));
        panel.pad(24f);

        // TÍTULO
        panel.add(crearLabel("CHEMLAB", "titulo", 2.8f))
            .padBottom(4f)
            .row();

        panel.add(crearLabel("EXPLORA · EXPERIMENTA · APRENDE", "detalle", 0.85f))
            .padBottom(15f)
            .row();

        // ESTADO DEL JUGADOR
        Table estado = new Table();

        estado.setBackground(skin.getDrawable("tarjeta"));
        estado.pad(12f);

        Table nivel = new Table();

        nivel.setBackground(skin.getDrawable("badge"));
        nivel.pad(10f);
        nivel.add(crearLabel("NIVEL " + nivelJugador(), "texto", 1f));

        Table barraInfo = new Table();

        barraInfo.add(crearLabel("EXPERIENCIA", "detalle", 0.8f))
            .left()
            .row();

        barraInfo.add(crearBarraExperiencia())
            .growX()
            .height(16f)
            .padTop(5f)
            .row();

        barraInfo.add(crearLabel(textoXp(), "detalle", 0.75f))
            .left()
            .padTop(3f);

        estado.add(nivel).padRight(15f).center();
        estado.add(barraInfo).growX();

        panel.add(estado)
            .width(interior)
            .padBottom(16f)
            .row();

        // BIENVENIDA
        Table bienvenida = crearTarjeta();

        bienvenida.add(crearLabel("¡BIENVENIDO, CIENTÍFICO!", "titulo", 1.15f))
            .row();

        bienvenida.add(crearParrafo(
                "Descubre la química creando tus propios experimentos.",
                "texto"))
            .width(interior - 44f)
            .padTop(10f)
            .row();

        panel.add(bienvenida)
            .width(interior)
            .padBottom(14f)
            .row();

        // DR. CHEM
        Table guia = crearTarjeta();

        Table avatar = new Table();

        avatar.setBackground(skin.getDrawable("avatar"));
        avatar.add(crearLabel("DC", "texto", 1.25f));

        Table mensajeGuia = new Table();

        mensajeGuia.add(crearLabel("DR. CHEM", "titulo", 1f))
            .left()
            .row();

        Label consejo = new Label(bonita(CONSEJOS[consejoActual]), skin, "texto");
        consejo.setWrap(true);

        mensajeGuia.add(consejo)
            .width(interior - 44f - 58f - 12f)
            .left()
            .padTop(5f)
            .row();

        guia.add(avatar).size(58f).padRight(12f);
        guia.add(mensajeGuia).growX();

        panel.add(guia)
            .width(interior)
            .padBottom(18f)
            .row();

        // BOTONES PRINCIPALES
        TextButton jugar = crearBoton("ENTRAR AL LABORATORIO", "jugar");
        TextButton aprender = crearBoton("APRENDER QUÍMICA", "aprender");
        TextButton retos = crearBoton("RETOS Y LOGROS", "retos");

        float anchoBoton = interior - 20f;

        panel.add(jugar).width(anchoBoton).height(58f).padBottom(11f).row();
        panel.add(aprender).width(anchoBoton).height(58f).padBottom(11f).row();
        panel.add(retos).width(anchoBoton).height(58f).row();

        TextButton ayuda = crearBoton("CÓMO SE JUEGA", "volver");
        final TextButton botonTexto = crearBoton("TEXTO: " + NOMBRES_TEXTO[tamanoTexto], "volver");

        botonTexto.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                tamanoTexto = (tamanoTexto + 1) % TAMANOS_TEXTO.length;
                aplicarTamanoTexto();
                guardarProgreso();
                // Se reconstruye para que todos los textos tomen el nuevo tamaño.
                reconstruirSinAnimar();
            }
        });

        Table filaAyuda = new Table();

        filaAyuda.add(ayuda).width(anchoBoton / 2f - 4f).height(44f).padRight(8f);
        filaAyuda.add(botonTexto).width(anchoBoton / 2f - 4f).height(44f);

        panel.add(filaAyuda).width(anchoBoton).padTop(11f).row();

        final TextButton sonido = crearBoton(sonidoActivo ? "SONIDO: SÍ" : "SONIDO: NO", "volver");

        sonido.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                sonidoActivo = !sonidoActivo;
                sonido.setText(sonidoActivo ? "SONIDO: SÍ" : "SONIDO: NO");
                guardarProgreso();
            }
        });

        panel.add(sonido).width(anchoBoton).height(44f).padTop(11f).row();

        // Reiniciar el progreso: hay que tocar dos veces para confirmar.
        final TextButton reiniciar = crearBoton("REINICIAR PROGRESO", "volver");

        reiniciar.addListener(new ChangeListener() {

            private boolean confirmar = false;

            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (!confirmar) {

                    confirmar = true;
                    reiniciar.setText("¿SEGURO? TOCA OTRA VEZ");

                    // Si no confirma en 3 segundos, vuelve a la normalidad.
                    reiniciar.addAction(Actions.sequence(
                        Actions.delay(3f),
                        Actions.run(new Runnable() {
                            @Override
                            public void run() {
                                confirmar = false;
                                reiniciar.setText("REINICIAR PROGRESO");
                            }
                        })
                    ));

                    return;
                }

                reiniciarProgreso();
            }
        });

        panel.add(reiniciar).width(anchoBoton).height(40f).padTop(8f).row();

        panel.add(crearLabel("LABORATORIO EDUCATIVO · CHEMLAB", "detalle", 0.75f))
            .padTop(17f)
            .row();

        colocarCentrado(panel, anchoPanel);

        // NAVEGACIÓN
        jugar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.LABORATORIO);
            }
        });

        aprender.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.APRENDER);
            }
        });

        retos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.RETOS);
            }
        });

        ayuda.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.AYUDA);
            }
        });
    }

    // =====================================================
    // LABORATORIO: LÓGICA DEL EXPERIMENTO
    // =====================================================

    private void cargarElementos() {

        TablaPeriodica tabla = new TablaPeriodica();

        for (Elemento e : tabla.getElementos()) {

            // Metales que pueden ceder electrones.
            if (e.esMetal() && e.getValenciasPositivas().length > 0) {
                listaMetales.add(e);
            }

            // Elementos que pueden captar electrones (valencia negativa).
            if (e.getValenciaNegativa() > 0) {
                listaNoMetales.add(e);
            }
        }

        indiceMetal = indiceDe(listaMetales, "Mg");
        indiceNoMetal = indiceDe(listaNoMetales, "Cl");
        indiceValencia = 0;
    }

    private int indiceDe(List<Elemento> lista, String simbolo) {

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getSimbolo().equals(simbolo)) {
                return i;
            }
        }

        return 0;
    }

    /** Color del reactivo: algunos conocidos y, si no, uno por categoría. */
    private Color colorElemento(Elemento e) {

        switch (e.getSimbolo()) {
            case "Cl": return new Color(0.65f, 0.90f, 0.25f, 1f);
            case "O":  return new Color(0.40f, 0.75f, 1.00f, 1f);
            case "S":  return new Color(0.95f, 0.88f, 0.20f, 1f);
            case "Na": return new Color(0.95f, 0.85f, 0.35f, 1f);
            case "Fe": return new Color(0.55f, 0.60f, 0.72f, 1f);
            case "Cu": return new Color(0.20f, 0.75f, 0.65f, 1f);
            case "Au": return new Color(1.00f, 0.84f, 0.20f, 1f);
            case "Br": return new Color(0.75f, 0.25f, 0.10f, 1f);
            case "I":  return new Color(0.55f, 0.20f, 0.75f, 1f);
            case "F":  return new Color(0.80f, 0.95f, 0.50f, 1f);
            case "H":  return new Color(0.90f, 0.90f, 1.00f, 1f);
            case "C":  return new Color(0.30f, 0.30f, 0.35f, 1f);
            case "N":  return new Color(0.60f, 0.70f, 1.00f, 1f);
            default:   break;
        }

        switch (e.getCategoria()) {
            case ALCALINO:       return new Color(0.95f, 0.80f, 0.40f, 1f);
            case ALCALINOTERREO: return new Color(0.90f, 0.85f, 0.70f, 1f);
            case TRANSICION:     return new Color(0.60f, 0.70f, 0.80f, 1f);
            case POSTRANSICION:  return new Color(0.75f, 0.80f, 0.70f, 1f);
            case LANTANIDO:      return new Color(0.70f, 0.90f, 0.80f, 1f);
            case ACTINIDO:       return new Color(0.80f, 0.90f, 0.50f, 1f);
            case METALOIDE:      return new Color(0.70f, 0.65f, 0.55f, 1f);
            case HALOGENO:       return new Color(0.70f, 0.90f, 0.40f, 1f);
            case GAS_NOBLE:      return new Color(0.80f, 0.60f, 0.95f, 1f);
            default:             return new Color(0.60f, 0.85f, 0.90f, 1f);
        }
    }

    private String textoMetal() {
        Elemento e = listaMetales.get(indiceMetal);
        return "METAL: " + e.getNombre() + " (" + e.getSimbolo() + ")";
    }

    private String textoNoMetal() {
        Elemento e = listaNoMetales.get(indiceNoMetal);
        return "NO METAL: " + e.getNombre() + " (" + e.getSimbolo() + ")";
    }

    private String textoValencia() {

        int[] v = listaMetales.get(indiceMetal).getValenciasPositivas();
        int actual = v[indiceValencia % v.length];

        return "CARGA DEL METAL: +" + actual
            + (v.length > 1 ? "  (toca para cambiar)" : "");
    }

    private void refrescarSelectores() {

        if (btnMetal != null) btnMetal.setText(textoMetal());
        if (btnNoMetal != null) btnNoMetal.setText(textoNoMetal());

        if (btnValencia != null) {
            btnValencia.setText(textoValencia());
        }
    }

    private void cambiarMetal(int paso) {

        if (mezclando) return;

        indiceMetal = Math.floorMod(indiceMetal + paso, listaMetales.size());
        indiceValencia = 0;

        refrescarSelectores();
        alCambiarReactivos();
    }

    private void cambiarNoMetal(int paso) {

        if (mezclando) return;

        indiceNoMetal = Math.floorMod(indiceNoMetal + paso, listaNoMetales.size());

        refrescarSelectores();
        alCambiarReactivos();
    }

    private void cambiarValencia() {

        if (mezclando) return;

        int n = listaMetales.get(indiceMetal).getValenciasPositivas().length;

        indiceValencia = (indiceValencia + 1) % n;

        refrescarSelectores();
        alCambiarReactivos();
    }

    /**
     * Consulta al motor químico con la selección actual.
     * Guarda el resultado en resultadoFinal / explicacionFinal.
     * @return true si el compuesto se puede formar.
     */
    private boolean calcularCompuesto() {

        String simbolo1 = listaMetales.get(indiceMetal).getSimbolo();
        String simbolo2 = listaNoMetales.get(indiceNoMetal).getSimbolo();

        String formula = motorQuimico.formarCompuesto(simbolo1, simbolo2, indiceValencia);

        boolean valido = formula != null && !formula.startsWith("ERROR");

        if (valido) {

            resultadoFinal = simbolo1 + " + " + simbolo2 + " = " + formula;

            explicacionFinal = "Dr. Chem: "
                + explicacionQuimica.explicar(simbolo1, simbolo2, indiceValencia);

        } else {

            resultadoFinal = simbolo1 + " + " + simbolo2 + " = ?";

            explicacionFinal = "Dr. Chem: No podemos formar este compuesto "
                + "con las valencias disponibles. Inténtalo nuevamente.";
        }

        return valido;
    }

    /** Suma experiencia solo la primera vez que se descubre cada combinación. */
    private void registrarDescubrimiento() {

        String clave = indiceMetal + "-" + indiceNoMetal + "-" + indiceValencia;

        if (combosDescubiertos.add(clave)) {
            ganarXp(5);
            revisarLogros();
        }
    }

    private void publicarResultado() {

        resultadoExperimento = resultadoFinal;
        explicacionExperimento = explicacionFinal;

        mostrarResultado();
    }

    private void mostrarResultado() {

        if (labResultado != null) {
            labResultado.setText(bonita(resultadoExperimento));
        }

        if (labExplicacion != null) {
            labExplicacion.setText(bonita(explicacionExperimento));
        }

        if (labXP != null) {
            labXP.setText("EXPERIENCIA: " + textoXp());
        }
    }

    private void verCompuesto() {

        if (mezclando) {
            return;
        }

        if (calcularCompuesto()) {
            registrarDescubrimiento();
        }

        publicarResultado();
    }

    private void iniciarMezcla() {

        if (mezclando) {
            return;
        }

        if (!calcularCompuesto()) {
            publicarResultado();
            setEstado("Esta combinación no forma un compuesto.");
            return;
        }

        reiniciarEscena();

        resultadoExperimento = "Mezclando...";
        explicacionExperimento = "Dr. Chem: Observa cómo reaccionan los reactivos.";
        mostrarResultado();

        mezclando = true;
        tiempoMezcla = 0f;

        decir("¡Observa cómo reaccionan los reactivos!");

        bloquearControles(true);
    }

    private void alCambiarReactivos() {

        reiniciarEscena();

        resultadoExperimento = TXT_RESULTADO_INICIAL;
        explicacionExperimento = TXT_EXPLICACION_INICIAL;

        decir("Elegiste " + listaMetales.get(indiceMetal).getNombre() + " y "
            + listaNoMetales.get(indiceNoMetal).getNombre()
            + ". ¿Qué compuesto crees que se formará?");

        mostrarResultado();
    }

    // =====================================================
    // LABORATORIO: PANTALLA
    // =====================================================

    private void construirLaboratorio() {

        stage.clear();

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        // Pantalla ancha: panel a la derecha. Pantalla alta: panel abajo.
        // El resto queda libre para ver la mezcla en 3D.
        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            reservaDerecha = panelAncho + 16f;
            reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.52f;
            reservaDerecha = 0f;
            reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        Table tarjeta = crearTarjeta();
        tarjeta.pad(16f);

        if (ultimaPantallaDr != Pantalla.LABORATORIO) {
            ultimaPantallaDr = Pantalla.LABORATORIO;
            decir("¡Bienvenido al laboratorio! Elige un metal y un no metal, y pulsa MEZCLAR EN 3D.");
        }

        tarjeta.add(crearLabel("LABORATORIO MOLECULAR", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(crearParrafo(
                "¿CÓMO SE JUEGA?\n1. Elige un metal y un no metal.\n2. Pulsa MEZCLAR EN 3D.\n3. Mira qué compuesto se forma.",
                "detalle"))
            .width(interior)
            .padBottom(12f).row();

        // Selectores: "<" retrocede y el botón central avanza al siguiente elemento.
        btnMetalPrev = crearBoton("<", "jugar");
        btnMetal = crearBoton(textoMetal(), "jugar");

        Table filaMetal = new Table();

        filaMetal.add(btnMetalPrev).width(46f).height(46f).padRight(6f);
        filaMetal.add(btnMetal).width(interior - 52f).height(46f);

        tarjeta.add(filaMetal).width(interior).padBottom(8f).row();

        btnNoMetalPrev = crearBoton("<", "aprender");
        btnNoMetal = crearBoton(textoNoMetal(), "aprender");

        Table filaNoMetal = new Table();

        filaNoMetal.add(btnNoMetalPrev).width(46f).height(46f).padRight(6f);
        filaNoMetal.add(btnNoMetal).width(interior - 52f).height(46f);

        tarjeta.add(filaNoMetal).width(interior).padBottom(8f).row();

        btnValencia = crearBoton(textoValencia(), "volver");

        tarjeta.add(btnValencia).width(interior).height(40f).padBottom(12f).row();

        btnMezclar = crearBoton("MEZCLAR EN 3D", "retos");
        tarjeta.add(btnMezclar).width(interior).height(54f).padBottom(8f).row();

        btnVer = crearBoton("VER COMPUESTO", "jugar");
        TextButton btnReiniciar = crearBoton("REINICIAR", "volver");

        Table fila = new Table();

        fila.add(btnVer).width(interior / 2f - 4f).height(44f).padRight(8f);
        fila.add(btnReiniciar).width(interior / 2f - 4f).height(44f);

        tarjeta.add(fila).width(interior).padBottom(12f).row();

        labEstado = crearParrafo(estadoMezcla, "detalle");

        tarjeta.add(labEstado).width(interior).padBottom(10f).row();

        tarjeta.add(crearLabel("RESULTADO", "titulo", 1f)).padBottom(4f).row();

        labResultado = crearParrafo(bonita(resultadoExperimento), "texto");
        labResultado.setFontScale(1.1f * escalaFuente());

        tarjeta.add(labResultado).width(interior).padBottom(8f).row();

        labExplicacion = crearParrafo(bonita(explicacionExperimento), "detalle");

        tarjeta.add(labExplicacion).width(interior).padBottom(10f).row();

        labXP = crearLabel("EXPERIENCIA: " + textoXp(), "titulo", 0.85f);

        tarjeta.add(labXP).padBottom(10f).row();

        TextButton btnIrReacciones = crearBoton("REACCIONES REALES", "retos");

        tarjeta.add(btnIrReacciones).width(interior).height(46f).padBottom(10f).row();

        btnIrReacciones.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                entrarReacciones();
            }
        });

        TextButton btnIrSoluciones = crearBoton("SOLUCIONES (MOLARIDAD)", "aprender");

        tarjeta.add(btnIrSoluciones).width(interior).height(46f).padBottom(10f).row();

        btnIrSoluciones.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                entrarSoluciones();
            }
        });

        agregarVolver(tarjeta, interior, 46f);

        // Panel con scroll (por si la pantalla es pequeña).
        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        stage.addActor(raiz);

        stage.setScrollFocus(scroll);

        // Eventos
        btnMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarMetal(-1);
            }
        });

        btnMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarMetal(1);
            }
        });

        btnNoMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarNoMetal(-1);
            }
        });

        btnNoMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarNoMetal(1);
            }
        });

        btnValencia.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarValencia();
            }
        });

        btnVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                verCompuesto();
            }
        });

        btnMezclar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                iniciarMezcla();
            }
        });

        btnReiniciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                alCambiarReactivos();
            }
        });

        bloquearControles(mezclando);
    }

    // =====================================================
    // REACCIONES REALES (laboratorio, segundo modo)
    // La química está en quimica/ReaccionesQuimicas.java
    // =====================================================

    private static final String TXT_REAC_INICIAL = "¡Elige dos sustancias!";
    private static final String TXT_REAC_EXPLICACION =
        "Dr. Chem: Paso 2: toca GAS, SÓLIDO o NADA. Paso 3: pulsa MEZCLAR EN 3D.";

    /** En el modo normal siempre hay burbujas; en reacciones solo si hay gas o sólido. */
    private boolean hayEfectoMatraz() {
        return !modoReacciones || reacGas || reacSolido;
    }

    private String textoSustancia(int i) {

        ReaccionesQuimicas.Sustancia s = ReaccionesQuimicas.get(i);

        return bonita(s.nombre + " (" + s.formula + ")");
    }

    private void refrescarSustancias() {

        if (btnMetal != null) {
            btnMetal.setText(textoSustancia(reacA));
        }

        if (btnNoMetal != null) {
            btnNoMetal.setText(textoSustancia(reacB));
        }
    }

    private void refrescarPredicciones() {

        if (btnPred1 != null) {
            btnPred1.setText(reacPrediccion == ReaccionesQuimicas.P_GAS ? "[ GAS ]" : "GAS");
        }

        if (btnPred2 != null) {
            btnPred2.setText(reacPrediccion == ReaccionesQuimicas.P_SOLIDO ? "[ SÓLIDO ]" : "SÓLIDO");
        }

        if (btnPred3 != null) {
            btnPred3.setText(reacPrediccion == ReaccionesQuimicas.P_NADA ? "[ NADA ]" : "NADA");
        }

        if (btnPista != null) {
            btnPista.setText(reacPista == 0 ? "PISTA" : "PISTA (" + reacPista + "/3)");
        }
    }

    /** Deja la escena 3D lista con las dos sustancias elegidas y el resultado ya calculado. */
    private void reiniciarEscenaReaccion() {

        reiniciarEscena();

        modoReacciones = true;

        ReaccionesQuimicas.Resultado r = ReaccionesQuimicas.resultado(reacA, reacB);

        Color.rgb888ToColor(colorA, ReaccionesQuimicas.get(reacA).color);
        Color.rgb888ToColor(colorB, ReaccionesQuimicas.get(reacB).color);
        Color.rgb888ToColor(colorP, r.colorLiquido);
        Color.rgb888ToColor(colorSolido, r.colorSolido);

        // Con un sólido el líquido se ve turbio: se mezcla un poco con el color del sólido.
        if (r.solido) {
            colorP.lerp(colorSolido, 0.45f);
        }

        colorMatraz.set(colorB);

        reacGas = r.gas;
        reacSolido = r.solido;
    }

    /** Se llama al tocar "REACCIONES REALES" en el laboratorio. */
    private void entrarReacciones() {

        if (mezclando) {
            return;
        }

        reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        reacPista = 0;

        reiniciarEscenaReaccion();

        resultadoExperimento = TXT_REAC_INICIAL;
        explicacionExperimento = TXT_REAC_EXPLICACION;

        irA(Pantalla.REACCIONES);
    }

    private void cambiarSustancia(boolean esA, int paso) {

        if (mezclando) {
            return;
        }

        int n = ReaccionesQuimicas.cantidad();

        int actual = esA ? reacA : reacB;
        int otra = esA ? reacB : reacA;

        int nuevo = Math.floorMod(actual + paso, n);

        // No se puede mezclar una sustancia consigo misma.
        if (nuevo == otra) {
            nuevo = Math.floorMod(nuevo + paso, n);
        }

        if (esA) {
            reacA = nuevo;
        } else {
            reacB = nuevo;
        }

        refrescarSustancias();
        alCambiarSustancias();
    }

    private void alCambiarSustancias() {

        reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        reacPista = 0;

        reiniciarEscenaReaccion();

        resultadoExperimento = TXT_REAC_INICIAL;
        explicacionExperimento = TXT_REAC_EXPLICACION;

        decir("Elegiste " + ReaccionesQuimicas.get(reacA).nombre.toLowerCase() + " y "
            + ReaccionesQuimicas.get(reacB).nombre.toLowerCase()
            + ". Paso 2: ¿qué crees que pasará? Toca GAS, SÓLIDO o NADA.");

        mostrarResultado();
        refrescarPredicciones();
    }

    private void elegirPrediccion(int prediccion) {

        if (mezclando) {
            return;
        }

        reacPrediccion = (reacPrediccion == prediccion) ? ReaccionesQuimicas.P_NINGUNA : prediccion;

        refrescarPredicciones();
    }

    private void darPista() {

        if (mezclando) {
            return;
        }

        reacPista = Math.min(reacPista + 1, 3);

        decir("Pista " + reacPista + ": " + ReaccionesQuimicas.pista(reacA, reacB, reacPista));

        refrescarPredicciones();
    }

    private void iniciarMezclaReaccion() {

        if (mezclando) {
            return;
        }

        reiniciarEscenaReaccion();

        resultadoExperimento = "Mezclando...";
        explicacionExperimento = "Dr. Chem: Observa con atención qué pasa.";
        mostrarResultado();

        mezclando = true;
        tiempoMezcla = 0f;

        decir("¡Observa con atención!");

        bloquearControles(true);
    }

    private String nombrePrediccion() {

        switch (reacPrediccion) {
            case ReaccionesQuimicas.P_GAS:
                return "gas";
            case ReaccionesQuimicas.P_SOLIDO:
                return "un sólido";
            default:
                return "ningún cambio visible";
        }
    }

    /** Se llama cuando termina la animación de una reacción real. */
    private void terminarReaccion() {

        ReaccionesQuimicas.Resultado r = ReaccionesQuimicas.resultado(reacA, reacB);

        String clave = ReaccionesQuimicas.clave(reacA, reacB);

        boolean nueva = r.hayReaccion && reaccionesDescubiertas.add(clave);

        StringBuilder texto = new StringBuilder("Dr. Chem: ");
        texto.append(r.explicacion);

        if (r.calor) {
            texto.append(" (Calor: el recipiente se sentiría tibio.)");
        }

        if (reacPrediccion != ReaccionesQuimicas.P_NINGUNA) {

            if (ReaccionesQuimicas.acierta(reacA, reacB, reacPrediccion)) {

                texto.append("\n¡Acertaste tu predicción!");

                if (reaccionesAcertadas.add(clave)) {
                    ganarXp(3);
                }

            } else {

                texto.append("\nTu predicción: ").append(nombrePrediccion())
                    .append(". Lo que se ve: ").append(ReaccionesQuimicas.queSeVe(reacA, reacB))
                    .append(". ¡Equivocarse también enseña!");
            }
        }

        if (reacPrediccion == ReaccionesQuimicas.P_NINGUNA) {
            texto.append("\nConsejo: la próxima vez adivina antes de mezclar y gana +3 XP.");
        }

        if (nueva) {
            ganarXp(5);
        }

        resultadoExperimento = r.hayReaccion ? r.ecuacion : "Sin cambio visible";
        explicacionExperimento = texto.toString();

        mostrarResultado();

        if (r.hayReaccion) {
            decir("¡Reacción real! Se ve: " + ReaccionesQuimicas.queSeVe(reacA, reacB) + ".");
        } else {
            decir("Aquí no pasa nada visible. ¡Saber qué NO reacciona también es ciencia!");
        }

        guardarProgreso();
        revisarLogros();
    }

    private void construirReacciones() {

        stage.clear();

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            reservaDerecha = panelAncho + 16f;
            reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.52f;
            reservaDerecha = 0f;
            reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        Table tarjeta = crearTarjeta();
        tarjeta.pad(16f);

        if (ultimaPantallaDr != Pantalla.REACCIONES) {
            ultimaPantallaDr = Pantalla.REACCIONES;
            decir("¡Hola! Aquí juntas dos líquidos y ves qué pasa de verdad. No necesitas saber química: ¡adivina! Toca EJEMPLO FÁCIL para empezar.");
        }

        tarjeta.add(crearLabel("REACCIONES REALES", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(crearParrafo(
                "¿CÓMO SE JUEGA?\nJuntas dos líquidos y ves qué pasa. Antes de mezclar, adivina:\n"
                    + "GAS = salen burbujas\nSÓLIDO = algo cae al fondo\nNADA = no se ve ningún cambio\n"
                    + "Si te equivocas no pasa nada: ¡así se aprende!",
                "detalle"))
            .width(interior)
            .padBottom(10f).row();

        TextButton btnEjemplo = crearBoton("EJEMPLO FÁCIL", "jugar");

        tarjeta.add(btnEjemplo).width(interior).height(44f).padBottom(12f).row();

        tarjeta.add(crearLabel("1. ELIGE DOS SUSTANCIAS", "titulo", 0.9f)).padBottom(6f).row();

        tarjeta.add(crearLabel("Va en el vaso:", "detalle", 0.9f)).padBottom(3f).row();

        // Sustancia del vaso
        btnMetalPrev = crearBoton("<", "jugar");
        btnMetal = crearBoton(textoSustancia(reacA), "jugar");

        Table filaA = new Table();

        filaA.add(btnMetalPrev).width(46f).height(46f).padRight(6f);
        filaA.add(btnMetal).width(interior - 52f).height(46f);

        tarjeta.add(filaA).width(interior).padBottom(8f).row();

        // Sustancia del matraz
        tarjeta.add(crearLabel("Va en el matraz:", "detalle", 0.9f)).padBottom(3f).row();

        btnNoMetalPrev = crearBoton("<", "aprender");
        btnNoMetal = crearBoton(textoSustancia(reacB), "aprender");

        Table filaB = new Table();

        filaB.add(btnNoMetalPrev).width(46f).height(46f).padRight(6f);
        filaB.add(btnNoMetal).width(interior - 52f).height(46f);

        tarjeta.add(filaB).width(interior).padBottom(12f).row();

        // Predicción
        tarjeta.add(crearLabel("2. ADIVINA QUÉ PASARÁ", "titulo", 0.9f)).padBottom(6f).row();

        btnPred1 = crearBoton("GAS", "volver");
        btnPred2 = crearBoton("SÓLIDO", "volver");
        btnPred3 = crearBoton("NADA", "volver");

        float anchoPred = (interior - 16f) / 3f;

        Table filaPred = new Table();

        filaPred.add(btnPred1).width(anchoPred).height(42f).padRight(8f);
        filaPred.add(btnPred2).width(anchoPred).height(42f).padRight(8f);
        filaPred.add(btnPred3).width(anchoPred).height(42f);

        tarjeta.add(filaPred).width(interior).padBottom(8f).row();

        btnPista = crearBoton("PISTA", "volver");

        tarjeta.add(btnPista).width(interior).height(40f).padBottom(12f).row();

        tarjeta.add(crearLabel("3. MEZCLA Y COMPARA", "titulo", 0.9f)).padBottom(6f).row();

        btnMezclar = crearBoton("MEZCLAR EN 3D", "retos");

        tarjeta.add(btnMezclar).width(interior).height(54f).padBottom(8f).row();

        TextButton btnReiniciar = crearBoton("REINICIAR", "volver");

        tarjeta.add(btnReiniciar).width(interior).height(40f).padBottom(12f).row();

        labEstado = crearParrafo(estadoMezcla, "detalle");

        tarjeta.add(labEstado).width(interior).padBottom(10f).row();

        tarjeta.add(crearLabel("RESULTADO", "titulo", 1f)).padBottom(4f).row();

        labResultado = crearParrafo(bonita(resultadoExperimento), "texto");
        labResultado.setFontScale(1.1f * escalaFuente());

        tarjeta.add(labResultado).width(interior).padBottom(8f).row();

        labExplicacion = crearParrafo(bonita(explicacionExperimento), "detalle");

        tarjeta.add(labExplicacion).width(interior).padBottom(10f).row();

        labXP = crearLabel("EXPERIENCIA: " + textoXp(), "titulo", 0.85f);

        tarjeta.add(labXP).padBottom(10f).row();

        TextButton btnCompuestos = crearBoton("LABORATORIO DE COMPUESTOS", "jugar");

        tarjeta.add(btnCompuestos).width(interior).height(46f).padBottom(10f).row();

        agregarVolver(tarjeta, interior, 46f);

        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        stage.addActor(raiz);

        stage.setScrollFocus(scroll);

        // Eventos
        btnMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(true, -1);
            }
        });

        btnMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(true, 1);
            }
        });

        btnNoMetalPrev.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(false, -1);
            }
        });

        btnNoMetal.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cambiarSustancia(false, 1);
            }
        });

        btnPred1.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_GAS);
            }
        });

        btnPred2.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_SOLIDO);
            }
        });

        btnPred3.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                elegirPrediccion(ReaccionesQuimicas.P_NADA);
            }
        });

        btnEjemplo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (mezclando) {
                    return;
                }

                reacA = 0;
                reacB = 2;

                refrescarSustancias();
                alCambiarSustancias();

                decir("Ejemplo: ácido con bicarbonato, como cuando algo hace espuma en la cocina. "
                    + "Paso 2: ¿qué crees que pasará? Toca GAS, SÓLIDO o NADA.");
            }
        });

        btnPista.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                darPista();
            }
        });

        btnMezclar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                iniciarMezclaReaccion();
            }
        });

        btnReiniciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!mezclando) {
                    alCambiarSustancias();
                }
            }
        });

        btnCompuestos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (!mezclando) {
                    alCambiarReactivos();
                    irA(Pantalla.LABORATORIO);
                }
            }
        });

        refrescarPredicciones();
        bloquearControles(mezclando);
    }

    // =====================================================
    // SOLUCIONES (molaridad y diluciones)
    // La química está en quimica/SolucionesQuimicas.java
    // Primero una LECCIÓN corta; después retos de 2 pasos con 3 opciones cada uno.
    // El vaso 3D muestra la concentración: más color = más concentrada.
    // =====================================================

    private static final String[][] SOL_LECCION = {
        {
            "1. ¿QUÉ ES UNA SOLUCIÓN?",
            "Una solución es una mezcla donde todo se ve igual en todas partes, como el agua con sal.\n\n"
                + "El SOLUTO es lo que se disuelve (la sal).\n"
                + "El DISOLVENTE es donde se disuelve (el agua).\n\n"
                + "Mira el vaso: cuanto más color, más soluto hay en el mismo volumen. "
                + "Eso es estar más CONCENTRADA."
        },
        {
            "2. ¿QUÉ ES UN MOL?",
            "Las partículas son tan pequeñas que se cuentan en paquetes gigantes. "
                + "Un MOL es un paquete de 6,02 x 10^23 partículas, igual que una docena es un paquete de 12.\n\n"
                + "Cada sustancia pesa distinto por mol. Ese peso se llama MASA MOLAR.\n"
                + "Ejemplo: 1 mol de NaCl pesa 58,5 g."
        },
        {
            "3. ¿QUÉ ES LA MOLARIDAD?",
            "La molaridad (M) dice cuántos moles hay en cada litro de solución:\n\n"
                + "M = moles ÷ litros\n\n"
                + "Si disuelves 1 mol de NaCl y completas 1 litro, tienes una solución 1 M.\n"
                + "Si completas solo medio litro, hay más soluto en menos agua: queda 2 M, más concentrada."
        },
        {
            "4. EJEMPLO PASO A PASO",
            "Reto: preparar 500 mL de NaOH 0,2 M.\n\n"
                + "Paso 1: moles = M × litros = 0,2 × 0,5 = 0,1 mol.\n"
                + "Paso 2: gramos = moles × masa molar = 0,1 × 40 = 4 g.\n\n"
                + "Pesas 4 g de NaOH, los disuelves en agua y completas hasta 500 mL. ¡Listo!\n\n"
                + "Ahora te voy a guiar con preguntas. Si te equivocas, te explico por qué."
        }
    };

    private int solModo = 0;               // 0 = lección, 1 = retos
    private int solPagina = 0;
    private boolean solVioLeccion = false;
    private int solNivel = 1;
    private int solNivelDes = 1;
    private int solAciertos = 0;
    private int solRacha = 0;
    private final int[] aciertosSol = new int[4];
    private static final int SOL_ACIERTOS_PARA_SUBIR = 3;

    private SolucionesQuimicas.Desafio solDesafio;
    private SolucionesQuimicas.Paso[] solPasos;
    private int solPaso = 0;
    private int solErrores = 0;
    private final boolean[] solMalas = new boolean[3];
    private boolean solResuelto = false;
    private String solMensaje = "";

    private final Color solTmp = new Color();
    private final Color solPalido = new Color(0.80f, 0.90f, 0.95f, 1f);
    private final Color solTmpA = new Color();
    private final Color solTmpB = new Color();

    private Label solLabNivel;
    private Label solLabEnunciado;
    private Label solLabPaso;
    private Label solLabPregunta;
    private Label solLabFormula;
    private Label solLabMensaje;
    private Label solLabEstad;
    private final TextButton[] solBtnNivel = new TextButton[4];
    private final TextButton[] solBtnOpcion = new TextButton[3];
    private TextButton solBtnSiguiente;

    private String consejoSol() {

        switch (solNivel) {
            case 1:
                return "Nivel 1: un litro de solución. Sigue los 2 pasos y usa la fórmula que te muestro.";
            case 2:
                return "Nivel 2: ahora el volumen no es un litro. ¡Pasa los mL a litros!";
            default:
                return "Nivel 3: diluciones. Al agregar agua, los moles de soluto no cambian.";
        }
    }

    private void nuevoDesafioSol() {

        java.util.Random azar = new java.util.Random();

        solDesafio = SolucionesQuimicas.aleatorio(solNivel, azar);
        solPasos = SolucionesQuimicas.pasos(solDesafio, azar);

        solPaso = 0;
        solErrores = 0;
        solResuelto = false;

        for (int i = 0; i < 3; i++) {
            solMalas[i] = false;
        }

        solMensaje = "Elige la respuesta que crees correcta.";

        decir(consejoSol());
    }

    /** Se llama al tocar "SOLUCIONES" en el laboratorio. */
    private void entrarSoluciones() {

        if (mezclando) {
            return;
        }

        reiniciarEscena();

        solModo = solVioLeccion ? 1 : 0;
        solPagina = 0;

        if (solDesafio == null) {
            nuevoDesafioSol();
        }

        irA(Pantalla.SOLUCIONES);
    }

    private void elegirOpcionSol(int indice) {

        if (solResuelto || solModo != 1 || solMalas[indice]) {
            return;
        }

        SolucionesQuimicas.Paso p = solPasos[solPaso];

        if (indice == p.correcta) {

            if (solPaso == 0) {

                reproducir(sndSoltar);

                solMensaje = p.explicacionCorrecta;
                solPaso = 1;

                for (int i = 0; i < 3; i++) {
                    solMalas[i] = false;
                }

                decir("¡Bien! Ahora el paso 2.");

            } else {

                int xp = solErrores == 0 ? 5 : (solErrores == 1 ? 3 : 1);

                solRacha = solErrores == 0 ? solRacha + 1 : 0;
                solAciertos++;
                aciertosSol[solNivel]++;
                solResuelto = true;

                boolean subioJugador = ganarXp(xp);

                solMensaje = p.explicacionCorrecta + "\n" + solDesafio.resumenFinal()
                    + "  (+" + xp + " XP)";

                if (solNivel == solNivelDes && solNivel < 3
                    && aciertosSol[solNivel] >= SOL_ACIERTOS_PARA_SUBIR) {

                    solNivelDes++;
                    solMensaje += "  ¡NIVEL " + solNivelDes + " DESBLOQUEADO!";
                    reproducir(sndNivel);

                } else if (subioJugador) {
                    solMensaje += "  ¡Subiste al nivel " + nivelJugador() + " de científico!";
                } else {
                    reproducir(sndOk);
                }

                guardarProgreso();

                decir(solErrores == 0
                    ? "¡Perfecto, sin errores! Mira cómo cambió el color del vaso."
                    : "¡Bien! La próxima vez intenta sin errores.");

                revisarLogros();
            }

        } else {

            solErrores++;
            solMalas[indice] = true;

            reproducir(sndError);

            solMensaje = p.porque[indice] + " ¡Prueba otra opción!";

            decir("No pasa nada, equivocarse enseña. Lee la fórmula y vuelve a intentar.");
        }

        actualizarSolucionUI();
    }

    private void actualizarSolucionUI() {

        if (solLabPregunta == null || solDesafio == null || solPasos == null) {
            return;
        }

        SolucionesQuimicas.Paso p = solPasos[solPaso];

        solLabEnunciado.setText(bonita(solDesafio.enunciado()));

        solLabPaso.setText("PASO " + (solPaso + 1) + " DE 2");
        solLabPregunta.setText(bonita(p.pregunta));
        solLabFormula.setText(bonita("Fórmula: " + p.formula));
        solLabMensaje.setText(bonita(solMensaje));

        solLabEstad.setText("Racha sin errores: " + solRacha + "   Resueltos: " + solAciertos);

        for (int i = 0; i < 3; i++) {

            solBtnOpcion[i].setText(bonita(p.opciones[i]));

            boolean bloqueada = solResuelto || solMalas[i];

            solBtnOpcion[i].setDisabled(bloqueada);
            solBtnOpcion[i].getColor().a = bloqueada ? 0.4f : 1f;
        }

        for (int i = 1; i <= 3; i++) {

            boolean abierto = i <= solNivelDes;

            solBtnNivel[i].setText(!abierto ? "?" : (i == solNivel ? "[" + i + "]" : String.valueOf(i)));
            solBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == solNivel ? 1f : 0.75f);
        }

        String progreso = solNivel < 3
            ? "Aciertos: " + Math.min(aciertosSol[solNivel], SOL_ACIERTOS_PARA_SUBIR)
            + " / " + SOL_ACIERTOS_PARA_SUBIR
            + (solNivel < solNivelDes ? "  (superado)" : "")
            : "Aciertos: " + aciertosSol[solNivel];

        solLabNivel.setText("NIVEL " + solNivel + ": "
            + (solNivel == 1 ? "Un litro" : solNivel == 2 ? "Otros volúmenes" : "Diluciones")
            + "\n" + progreso);

        solBtnSiguiente.setVisible(solResuelto);
    }

    /** Color del líquido: poco color = poco concentrada. */
    private void solColorMezcla(int soluto, float t, Color salida) {

        Color.rgb888ToColor(solTmp, SolucionesQuimicas.get(soluto).tinte);

        salida.set(solPalido).lerp(solTmp, 0.10f + 0.90f * Math.max(0f, Math.min(1f, t)));
    }

    /** Mueve el vaso y el matraz 3D (se llama cada cuadro en esta pantalla). */
    private void actualizarSolucion3D(float delta) {

        float k = Math.min(1f, delta * 5f);

        float nivelObjetivo;
        float concentracion;   // 0..1: qué tan coloreado se ve el vaso

        if (solModo == 0) {

            // Lección: la concentración sube y baja sola para que se vea la idea.
            nivelObjetivo = 0.50f;
            concentracion = 0.5f + 0.5f * MathUtils.sin(tiempo * 0.8f);

            solColorMezcla(0, concentracion, solTmpA);
            solTmpB.set(solPalido);

        } else if (solDesafio != null) {

            nivelObjetivo = 0.20f + 0.55f * (float) Math.min(1.0, solDesafio.volumenMl / 1000.0);

            double escala = solDesafio.tipo == SolucionesQuimicas.PREPARAR ? 1.0 : solDesafio.stockM;

            // El vaso está vacío de soluto hasta resolver el reto; entonces toma el color final.
            concentracion = solResuelto ? (float) (solDesafio.meta / escala) : 0f;

            solColorMezcla(solDesafio.soluto, concentracion, solTmpA);

            if (solDesafio.tipo == SolucionesQuimicas.DILUIR) {
                // El matraz es la solución concentrada.
                solColorMezcla(solDesafio.soluto, 1f, solTmpB);
            } else {
                solTmpB.set(solPalido);
            }

            if (!solResuelto) {
                solTmpA.set(solPalido);
            }

        } else {
            return;
        }

        nivelVaso += (nivelObjetivo - nivelVaso) * k;
        colorA.lerp(solTmpA, k);

        nivelMatraz += (0.55f - nivelMatraz) * k;
        colorMatraz.lerp(solTmpB, k);
    }

    private void solIrALeccion() {

        solModo = 0;
        solPagina = 0;

        reconstruirSinAnimar();
    }

    private void solTerminarLeccion() {

        solVioLeccion = true;
        solModo = 1;

        guardarProgreso();

        if (solDesafio == null) {
            nuevoDesafioSol();
        } else {
            decir(consejoSol());
        }

        reconstruirSinAnimar();
    }

    private void solCambiarPagina(int paso) {

        solPagina = MathUtils.clamp(solPagina + paso, 0, SOL_LECCION.length - 1);

        decir("Lección " + (solPagina + 1) + " de " + SOL_LECCION.length + ". ¡Lee con calma!");

        reconstruirSinAnimar();
    }

    private void construirSoluciones() {

        stage.clear();

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            reservaDerecha = panelAncho + 16f;
            reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.52f;
            reservaDerecha = 0f;
            reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        if (solDesafio == null) {
            nuevoDesafioSol();
        }

        if (ultimaPantallaDr != Pantalla.SOLUCIONES) {
            ultimaPantallaDr = Pantalla.SOLUCIONES;
            decir(solModo == 0
                ? "¡Soluciones! Primero una lección cortita. ¡Te va a servir para los retos!"
                : "¡Soluciones! " + consejoSol());
        }

        Table tarjeta = crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(crearLabel("SOLUCIONES Y MOLARIDAD", "titulo", 1.4f))
            .padBottom(6f).row();

        tarjeta.add(crearBurbujaDrChem(interior)).width(interior).padBottom(10f).row();

        if (solModo == 0) {
            construirLeccionSol(tarjeta, interior);
        } else {
            construirRetosSol(tarjeta, interior);
        }

        TextButton btnCompuestos = crearBoton("LABORATORIO DE COMPUESTOS", "jugar");

        btnCompuestos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                alCambiarReactivos();
                irA(Pantalla.LABORATORIO);
            }
        });

        tarjeta.add(btnCompuestos).width(interior).height(46f).padBottom(10f).row();

        agregarVolver(tarjeta, interior, 46f);

        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        stage.addActor(raiz);

        stage.setScrollFocus(scroll);

        if (solModo == 1) {
            actualizarSolucionUI();
        }
    }

    private void construirLeccionSol(Table tarjeta, float interior) {

        tarjeta.add(crearLabel("LECCIÓN " + (solPagina + 1) + " DE " + SOL_LECCION.length, "detalle", 0.9f))
            .padBottom(4f).row();

        tarjeta.add(crearParrafo(bonita(SOL_LECCION[solPagina][0]), "titulo"))
            .width(interior).padBottom(8f).row();

        tarjeta.add(crearParrafo(bonita(SOL_LECCION[solPagina][1]), "texto"))
            .width(interior).padBottom(12f).row();

        Table filaBotones = new Table();

        TextButton anterior = crearBoton("ANTERIOR", "volver");

        boolean ultima = solPagina == SOL_LECCION.length - 1;

        TextButton siguiente = crearBoton(ultima ? "¡A PRACTICAR!" : "SIGUIENTE", ultima ? "retos" : "aprender");

        anterior.setDisabled(solPagina == 0);
        anterior.getColor().a = solPagina == 0 ? 0.4f : 1f;

        anterior.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                solCambiarPagina(-1);
            }
        });

        siguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {

                if (solPagina == SOL_LECCION.length - 1) {
                    solTerminarLeccion();
                } else {
                    solCambiarPagina(1);
                }
            }
        });

        filaBotones.add(anterior).width(interior / 2f - 4f).height(48f).padRight(8f);
        filaBotones.add(siguiente).width(interior / 2f - 4f).height(48f);

        tarjeta.add(filaBotones).width(interior).padBottom(12f).row();
    }

    private void construirRetosSol(Table tarjeta, float interior) {

        // Niveles
        solLabNivel = crearParrafo("", "titulo");

        tarjeta.add(solLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 12f) / 3f;

        for (int i = 1; i <= 3; i++) {

            final int nivel = i;

            solBtnNivel[i] = crearBoton(String.valueOf(i), "jugar");

            solBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > solNivelDes || nivel == solNivel) {
                        return;
                    }

                    solNivel = nivel;

                    guardarProgreso();
                    nuevoDesafioSol();
                    actualizarSolucionUI();
                }
            });

            filaNivel.add(solBtnNivel[i])
                .width(anchoNivel)
                .height(40f)
                .padRight(i < 3 ? 6f : 0f);
        }

        tarjeta.add(filaNivel).width(interior).padBottom(10f).row();

        // Reto
        solLabEnunciado = crearParrafo("", "texto");

        tarjeta.add(solLabEnunciado).width(interior).padBottom(10f).row();

        solLabPaso = crearLabel("", "titulo", 1.1f);

        tarjeta.add(solLabPaso).padBottom(4f).row();

        solLabPregunta = crearParrafo("", "texto");

        tarjeta.add(solLabPregunta).width(interior).padBottom(6f).row();

        solLabFormula = crearParrafo("", "ok");

        tarjeta.add(solLabFormula).width(interior).padBottom(10f).row();

        // Opciones
        for (int i = 0; i < 3; i++) {

            final int indice = i;

            solBtnOpcion[i] = crearBoton("", "jugar");

            solBtnOpcion[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    elegirOpcionSol(indice);
                }
            });

            tarjeta.add(solBtnOpcion[i]).width(interior).height(48f).padBottom(8f).row();
        }

        solLabMensaje = crearParrafo("", "detalle");

        tarjeta.add(solLabMensaje).width(interior).padTop(4f).padBottom(10f).row();

        solBtnSiguiente = crearBoton("SIGUIENTE RETO", "aprender");

        solBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevoDesafioSol();
                actualizarSolucionUI();
            }
        });

        tarjeta.add(solBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        solLabEstad = crearLabel("", "detalle", 0.9f);

        tarjeta.add(solLabEstad).padBottom(10f).row();

        TextButton verLeccion = crearBoton("VER LA LECCIÓN OTRA VEZ", "volver");

        verLeccion.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                solIrALeccion();
            }
        });

        tarjeta.add(verLeccion).width(interior).height(42f).padBottom(10f).row();
    }

    // =====================================================
    // CAPITULO 1: EXPLORADOR DE ELEMENTOS
    // TABLA PERIODICA INTERACTIVA
    // =====================================================

    private void construirAprendizaje() {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        TablaPeriodica tablaPeriodica = new TablaPeriodica();

        float ancho = Math.min(
            650f,
            stage.getViewport().getWorldWidth() - 32f
        );

        float interior = ancho - 44f;

        Table tarjeta = crearTarjeta();

        tarjeta.add(
            crearLabel("EL GRAN LABORATORIO", "titulo", 1.8f)
        ).padBottom(8f).row();

        tarjeta.add(
            crearParrafo(
                "CAPITULO 1: EXPLORADOR DE ELEMENTOS\n\n"
                    + "Dr. Chem: ¡Aprendiz! Un accidente ha dispersado "
                    + "los conocimientos del Gran Laboratorio. "
                    + "Debemos recuperar los secretos de los elementos.",
                "texto"
            )
        ).width(interior).padBottom(15f).row();

        tarjeta.add(
            crearLabel("TABLA PERIODICA", "titulo", 1.4f)
        ).padBottom(10f).row();

        tarjeta.add(
            crearParrafo(
                "Toca un elemento para ver su ficha.",
                "detalle"
            )
        ).width(interior).padBottom(10f).row();

        // MOSTRAR LOS 118 ELEMENTOS (el color indica la categoría)
        tarjeta.add(
            crearParrafo(
                "Azul: metales · Verde: no metales y halógenos · "
                    + "Naranja: metaloides · Morado: gases nobles",
                "detalle"
            )
        ).width(interior).padBottom(10f).row();

        Table tabla = new Table();
        tabla.top();

        int columnas = Math.max(3, (int) (interior / 92f));
        int columna = 0;

        for (final Elemento elemento : tablaPeriodica.getElementos()) {

            String estilo;

            switch (elemento.getCategoria()) {
                case NO_METAL:
                case HALOGENO:
                    estilo = "aprender";
                    break;
                case METALOIDE:
                    estilo = "retos";
                    break;
                case GAS_NOBLE:
                    estilo = "volver";
                    break;
                default:
                    estilo = "jugar";
                    break;
            }

            TextButton boton = crearBoton(
                elemento.getSimbolo() + "\n" + elemento.getNumeroAtomico(),
                estilo
            );

            boton.getLabel().setFontScale(1.0f * escalaFuente());

            boton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    mostrarFichaElemento(elemento);
                }
            });

            tabla.add(boton)
                .width(84f)
                .height(58f)
                .pad(4f);

            columna++;

            if (columna == columnas) {
                tabla.row();
                columna = 0;
            }
        }

        tarjeta.add(tabla)
            .padBottom(15f)
            .row();

        tarjeta.add(
            crearParrafo(
                "OBJETIVO: Aprende los símbolos, números atómicos "
                    + "y valencias para construir compuestos químicos.",
                "texto"
            )
        ).width(interior).padBottom(15f).row();

        TextButton botonPrueba = crearBoton(
            "COMENZAR PRUEBA DE ELEMENTOS",
            "jugar"
        );

        botonPrueba.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                iniciarPrueba();
            }
        });

        tarjeta.add(botonPrueba)
            .width(interior)
            .height(55f)
            .padBottom(12f)
            .row();

        TextButton botonCapitulo2 = crearBoton(
            "CAPÍTULO 2: CONSTRUCTOR MOLECULAR",
            "aprender"
        );

        botonCapitulo2.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.CONSTRUCTOR);
            }
        });

        tarjeta.add(botonCapitulo2)
            .width(interior)
            .height(55f)
            .padBottom(12f)
            .row();

        TextButton botonCapitulo3 = crearBoton(
            "CAPÍTULO 3: BALANCEO DE ECUACIONES",
            "retos"
        );

        botonCapitulo3.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.BALANCEO);
            }
        });

        tarjeta.add(botonCapitulo3)
            .width(interior)
            .height(55f)
            .padBottom(12f)
            .row();

        agregarVolver(tarjeta, interior, 55f);

        colocarCentrado(tarjeta, ancho);
    }

    // =====================================================
    // FICHA DEL ELEMENTO (VENTANA AL TOCAR UN ELEMENTO)
    // =====================================================

    private Table fichaActual;
    private final HashSet<String> elementosVistos = new HashSet<>();

    private boolean fichaAbierta() {
        return fichaActual != null && fichaActual.getStage() != null;
    }

    private void cerrarFicha() {

        if (fichaActual != null) {
            fichaActual.remove();
            fichaActual = null;
        }
    }

    private String descripcionCategoria(Elemento e) {

        switch (e.getCategoria()) {

            case GAS_NOBLE:
                return "Los gases nobles casi no reaccionan: su capa de electrones está completa.";

            case METALOIDE:
                return "Los metaloides tienen propiedades intermedias entre metales y no metales.";

            case NO_METAL:
            case HALOGENO:
                return "Los no metales captan electrones y forman iones negativos.";

            default:
                return "Los metales ceden electrones y forman iones positivos.";
        }
    }

    private void mostrarFichaElemento(Elemento e) {

        cerrarFicha();

        boolean nuevo = elementosVistos.add(e.getSimbolo());

        if (nuevo) {
            ganarXp(1);
        }

        float ancho = Math.min(420f, stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        // Fondo oscuro que cubre la pantalla; al tocarlo se cierra la ventana.
        final Table fondo = new Table();

        fondo.setFillParent(true);
        fondo.setTouchable(Touchable.enabled);
        fondo.setBackground(skin.newDrawable("pixel", new Color(0f, 0.02f, 0.06f, 0.72f)));

        fondo.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {

                if (event.getTarget() == fondo) {
                    cerrarFicha();
                    return true;
                }

                return false;
            }
        });

        Table tarjeta = crearTarjeta();

        // Casilla del elemento, como en la tabla periódica real.
        Table casilla = new Table();

        casilla.setBackground(skin.getDrawable("badge"));
        casilla.pad(10f);

        casilla.add(crearLabel(String.valueOf(e.getNumeroAtomico()), "detalle", 0.9f))
            .left().row();
        casilla.add(crearLabel(e.getSimbolo(), "titulo", 3f)).row();
        casilla.add(crearLabel(e.getNombre(), "texto", 1.1f));

        tarjeta.add(casilla).width(150f).padBottom(14f).row();

        tarjeta.add(crearParrafo("TIPO: " + e.getCategoria().getNombre(), "texto"))
            .width(interior).padBottom(6f).row();

        tarjeta.add(crearParrafo("VALENCIA: " + e.getValencia(), "texto"))
            .width(interior).padBottom(10f).row();

        tarjeta.add(crearParrafo(descripcionCategoria(e), "detalle"))
            .width(interior).padBottom(10f).row();

        if (nuevo) {
            tarjeta.add(crearLabel("¡Nuevo elemento descubierto! +1 XP", "titulo", 0.95f))
                .padBottom(10f).row();
        }

        TextButton cerrar = crearBoton("CERRAR", "volver");

        cerrar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                cerrarFicha();
            }
        });

        tarjeta.add(cerrar).width(interior).height(48f);

        fondo.add(tarjeta).width(ancho);

        fondo.getColor().a = 0f;
        fondo.addAction(Actions.fadeIn(0.15f));

        stage.addActor(fondo);

        fichaActual = fondo;

        if (nuevo) {
            revisarLogros();
        }
    }

    // =====================================================
    // PRUEBA DEL CAPITULO 1
    // (el estado vive en campos, así sobrevive a un resize)
    // =====================================================

    private void iniciarPrueba() {

        quizIndice = 0;
        quizPuntos = 0;
        quizSeleccion = -1;
        quizRespondida = false;
        quizXpGanado = 0;

        generarPrueba();

        irA(Pantalla.PRUEBA);
    }

    private String nombreElementoPrueba(String simbolo) {

        Elemento e = TablaPeriodica.buscar(simbolo);

        return e != null ? e.getNombre() : simbolo;
    }

    /** Dato curioso para los símbolos que vienen del latín o del griego. */
    private String curiosidadSimbolo(String simbolo) {

        switch (simbolo) {
            case "Au": return "Dato: Au viene del latín aurum, que significa oro.";
            case "Ag": return "Dato: Ag viene del latín argentum, que significa plata.";
            case "Fe": return "Dato: Fe viene del latín ferrum, que significa hierro.";
            case "Cu": return "Dato: Cu viene del latín cuprum, que significa cobre.";
            case "Na": return "Dato: Na viene del latín natrium, que significa sodio.";
            case "K": return "Dato: K viene del latín kalium, que significa potasio.";
            case "Pb": return "Dato: Pb viene del latín plumbum, que significa plomo.";
            case "Sn": return "Dato: Sn viene del latín stannum, que significa estaño.";
            case "Hg": return "Dato: Hg viene del griego hydrargyrum, que significa plata líquida.";
            default: return null;
        }
    }

    /** Arma 10 preguntas nuevas: elementos distintos, tipo y posición de la respuesta al azar. */
    private void generarPrueba() {

        int n = ELEMENTOS_PRUEBA.length;

        int[] orden = new int[n];

        for (int i = 0; i < n; i++) {
            orden[i] = i;
        }

        for (int i = n - 1; i > 0; i--) {
            int j = MathUtils.random(i);
            int t = orden[i];
            orden[i] = orden[j];
            orden[j] = t;
        }

        for (int q = 0; q < NUM_PREGUNTAS_PRUEBA; q++) {

            String simbolo = ELEMENTOS_PRUEBA[orden[q]];
            String nombre = nombreElementoPrueba(simbolo);

            boolean pideSimbolo = MathUtils.randomBoolean();

            quizPregunta[q] = pideSimbolo
                ? "¿Cuál es el símbolo de " + nombre + "?"
                : "¿Qué elemento tiene el símbolo " + simbolo + "?";

            quizCorrecta[q] = pideSimbolo ? simbolo : nombre;
            quizCuriosidad[q] = curiosidadSimbolo(simbolo);

            // Respuestas falsas: hasta 2 parecidas (misma letra inicial) y el resto al azar.
            ArrayList<String> parecidos = new ArrayList<>();
            ArrayList<String> resto = new ArrayList<>();

            for (int i = 0; i < n; i++) {

                String otro = ELEMENTOS_PRUEBA[i];

                if (otro.equals(simbolo)) {
                    continue;
                }

                if (otro.charAt(0) == simbolo.charAt(0)) {
                    parecidos.add(otro);
                } else {
                    resto.add(otro);
                }
            }

            java.util.Collections.shuffle(parecidos);

            ArrayList<String> falsos = new ArrayList<>();

            for (int i = 0; i < parecidos.size() && falsos.size() < 2; i++) {
                falsos.add(parecidos.get(i));
            }

            ArrayList<String> sobran = new ArrayList<>();

            for (int i = 2; i < parecidos.size(); i++) {
                sobran.add(parecidos.get(i));
            }

            sobran.addAll(resto);
            java.util.Collections.shuffle(sobran);

            for (int i = 0; i < sobran.size() && falsos.size() < 3; i++) {
                falsos.add(sobran.get(i));
            }

            int posCorrecta = MathUtils.random(3);
            int k = 0;

            for (int slot = 0; slot < 4; slot++) {

                if (slot == posCorrecta) {
                    quizOpciones[q][slot] = quizCorrecta[q];
                } else {
                    String f = falsos.get(k++);
                    quizOpciones[q][slot] = pideSimbolo ? f : nombreElementoPrueba(f);
                }
            }
        }
    }

    private void construirPrueba() {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        float ancho = Math.min(
            650f,
            stage.getViewport().getWorldWidth() - 32f
        );

        float interior = ancho - 44f;

        Table tarjeta = crearTarjeta();

        // ---------- PANTALLA FINAL ----------
        if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {

            tarjeta.add(
                crearLabel("¡PRUEBA TERMINADA!", "titulo", 1.8f)
            ).padBottom(20f).row();

            tarjeta.add(
                crearLabel(
                    "PUNTUACION: " + quizPuntos + " / " + NUM_PREGUNTAS_PRUEBA,
                    "titulo",
                    1.5f
                )
            ).padBottom(15f).row();

            tarjeta.add(
                crearParrafo(
                    quizPuntos == NUM_PREGUNTAS_PRUEBA
                        ? "¡Excelente! Dominas los símbolos químicos."
                        : "¡Buen trabajo, aprendiz! Sigue practicando.",
                    "texto"
                )
            ).width(interior).padBottom(12f).row();

            if (quizXpGanado > 0) {
                tarjeta.add(
                    crearLabel("+" + quizXpGanado + " XP", "titulo", 1.2f)
                ).padBottom(12f).row();
            }

            TextButton repetir = crearBoton("REPETIR PRUEBA", "jugar");

            repetir.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    iniciarPrueba();
                }
            });

            tarjeta.add(repetir)
                .width(interior)
                .height(55f)
                .padBottom(10f)
                .row();

            TextButton volver = crearBoton("VOLVER A APRENDER", "volver");

            volver.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    irA(Pantalla.APRENDER);
                }
            });

            tarjeta.add(volver)
                .width(interior)
                .height(50f)
                .row();

            colocarCentrado(tarjeta, ancho);
            return;
        }

        // ---------- PREGUNTA ----------
        final String correcta = quizCorrecta[quizIndice];

        tarjeta.add(
            crearLabel("PRUEBA DE ELEMENTOS", "titulo", 1.7f)
        ).padBottom(15f).row();

        tarjeta.add(
            crearLabel(
                "Pregunta " + (quizIndice + 1) + " de " + NUM_PREGUNTAS_PRUEBA,
                "titulo",
                1.1f
            )
        ).padBottom(15f).row();

        tarjeta.add(
            crearParrafo(quizPregunta[quizIndice], "texto")
        ).width(interior).padBottom(20f).row();

        tarjeta.add(
            crearLabel("Puntos: " + quizPuntos, "titulo", 1.1f)
        ).padBottom(15f).row();

        for (int i = 0; i < 4; i++) {

            final int indice = i;
            final String opcion = quizOpciones[quizIndice][i];

            // Tras responder: la correcta en verde y la elegida mal en naranja.
            String estilo = "jugar";

            if (quizRespondida) {
                if (opcion.equals(correcta)) {
                    estilo = "aprender";
                } else if (i == quizSeleccion) {
                    estilo = "retos";
                }
            }

            TextButton boton = crearBoton(opcion, estilo);

            boton.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (quizRespondida) {
                        return;
                    }

                    quizRespondida = true;
                    quizSeleccion = indice;

                    if (quizOpciones[quizIndice][indice].equals(correcta)) {
                        quizPuntos++;
                    }

                    reconstruirSinAnimar();
                }
            });

            tarjeta.add(boton)
                .width(interior)
                .height(48f)
                .padBottom(8f)
                .row();
        }

        if (quizRespondida) {

            boolean acierto = quizOpciones[quizIndice][quizSeleccion].equals(correcta);

            tarjeta.add(
                crearParrafo(
                    (acierto
                        ? "¡CORRECTO! Ganaste un punto."
                        : "Incorrecto. La respuesta correcta es: " + correcta)
                        + (quizCuriosidad[quizIndice] != null ? "\n" + quizCuriosidad[quizIndice] : ""),
                    "texto"
                )
            ).width(interior).padTop(10f).row();

            TextButton siguiente = crearBoton(
                quizIndice == NUM_PREGUNTAS_PRUEBA - 1
                    ? "VER RESULTADO"
                    : "SIGUIENTE PREGUNTA",
                "jugar"
            );

            siguiente.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    quizIndice++;
                    quizRespondida = false;
                    quizSeleccion = -1;

                    if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {
                        // Solo se gana XP si se mejora el mejor puntaje.
                        quizXpGanado = Math.max(0, quizPuntos - quizMejor) * 3;
                        quizMejor = Math.max(quizMejor, quizPuntos);
                        ganarXp(quizXpGanado);
                    }

                    reconstruir();

                    if (quizIndice >= NUM_PREGUNTAS_PRUEBA) {
                        revisarLogros();
                    }
                }
            });

            tarjeta.add(siguiente)
                .width(interior)
                .height(50f)
                .padTop(12f)
                .row();
        }

        colocarCentrado(tarjeta, ancho);
    }

    // =====================================================
    // CAPITULO 3: BALANCEO DE ECUACIONES EN 3D
    // El estudiante cambia cuántas moléculas hay de cada sustancia y ve los átomos
    // en 3D: los de cada elemento deben ser iguales a los dos lados de la flecha.
    // =====================================================

    private static LinkedHashMap<String, Integer> analizarFormula(String f) {

        LinkedHashMap<String, Integer> resultado = new LinkedHashMap<>();

        int i = 0;

        while (i < f.length()) {

            char c = f.charAt(i);

            if (!Character.isUpperCase(c)) {
                i++;
                continue;
            }

            int j = i + 1;

            while (j < f.length() && Character.isLowerCase(f.charAt(j))) j++;

            String simbolo = f.substring(i, j);

            int k = j;

            while (k < f.length() && Character.isDigit(f.charAt(k))) k++;

            int cuenta = k > j ? Integer.parseInt(f.substring(j, k)) : 1;

            Integer previo = resultado.get(simbolo);

            resultado.put(simbolo, (previo == null ? 0 : previo) + cuenta);

            i = k;
        }

        return resultado;
    }

    private Color colorAtomoSim(String simbolo) {

        Color c = cacheColorAtomo.get(simbolo);

        if (c == null) {
            Elemento e = TablaPeriodica.buscar(simbolo);
            c = e != null ? colorElemento(e) : new Color(Color.WHITE);
            cacheColorAtomo.put(simbolo, c);
        }

        return c;
    }

    private float radioAtomoBal(String simbolo) {

        switch (simbolo) {
            case "H": return 0.20f;
            case "C":
            case "N":
            case "O": return 0.30f;
            default:  return 0.38f;
        }
    }

    private Molecula molecula(String formula) {

        Molecula m = cacheMoleculas.get(formula);

        if (m == null) {
            m = crearMolecula(formula);
            cacheMoleculas.put(formula, m);
        }

        return m;
    }

    private Molecula crearMolecula(String formula) {

        LinkedHashMap<String, Integer> cuentas = analizarFormula(formula);

        List<String> sim = new ArrayList<>();

        for (Map.Entry<String, Integer> e : cuentas.entrySet()) {
            for (int k = 0; k < e.getValue(); k++) {
                sim.add(e.getKey());
            }
        }

        int n = sim.size();

        Molecula m = new Molecula();

        m.simbolos = sim.toArray(new String[0]);
        m.ox = new float[n];
        m.oy = new float[n];
        m.oz = new float[n];
        m.radio = new float[n];

        for (int i = 0; i < n; i++) {
            m.radio[i] = radioAtomoBal(sim.get(i));
        }

        if (n == 2) {

            float d = (m.radio[0] + m.radio[1]) * 0.9f;

            m.ox[0] = -d / 2f;
            m.ox[1] = d / 2f;

        } else if (n > 2) {

            // El átomo central: el que aparece una sola vez (C, N y O primero).
            int central = -1;

            String[] prioridad = {"C", "N", "O", "P", "S"};

            for (String p : prioridad) {
                if (cuentas.containsKey(p) && cuentas.get(p) == 1) {
                    central = sim.indexOf(p);
                    break;
                }
            }

            if (central < 0) {
                for (int i = 0; i < n; i++) {
                    if (cuentas.get(sim.get(i)) == 1) {
                        central = i;
                        break;
                    }
                }
            }

            if (central >= 0) {

                int otros = n - 1;
                int k = 0;

                for (int i = 0; i < n; i++) {

                    if (i == central) continue;

                    float angulo;

                    if (otros == 2) {
                        // CO2 es lineal; H2O y parecidos son angulares.
                        if (sim.get(central).equals("C")) {
                            angulo = k == 0 ? 0f : 180f;
                        } else {
                            angulo = k == 0 ? 90f - 52f : 90f + 52f;
                        }
                    } else {
                        angulo = 90f + k * 360f / otros;
                    }

                    float d = (m.radio[central] + m.radio[i]) * 0.9f;

                    m.ox[i] = MathUtils.cosDeg(angulo) * d;
                    m.oz[i] = MathUtils.sinDeg(angulo) * d;
                    m.oy[i] = (otros >= 3 && k % 2 == 1) ? 0.3f : 0f;

                    k++;
                }

            } else {

                // Sin átomo central: se ponen en anillo.
                float radioAnillo = Math.max(0.45f, 0.28f * n);

                for (int i = 0; i < n; i++) {
                    float angulo = i * 360f / n;

                    m.ox[i] = MathUtils.cosDeg(angulo) * radioAnillo;
                    m.oz[i] = MathUtils.sinDeg(angulo) * radioAnillo;
                }
            }
        }

        float maximo = 0.2f;

        for (int i = 0; i < n; i++) {
            float distancia = (float) Math.sqrt(m.ox[i] * m.ox[i] + m.oz[i] * m.oz[i]) + m.radio[i];
            maximo = Math.max(maximo, distancia);
        }

        m.ancho = 2f * maximo;

        return m;
    }

    // ---------- desafío ----------

    private String consejoBalanceo() {

        switch (balNivel) {
            case 1:
                return "Nivel 1: ecuaciones cortas. Los átomos que hay a la izquierda deben aparecer a la derecha.";
            case 2:
                return "Nivel 2: hay más sustancias. Empieza por un elemento que aparezca en pocas sustancias.";
            default:
                return "Nivel 3: ecuaciones largas. Deja el oxígeno y el hidrógeno para el final.";
        }
    }

    private void elegirEcuacion() {

        Ecuacion[] lista = ECUACIONES[balNivel];

        Ecuacion anterior = balEc;

        balEc = lista[MathUtils.random(lista.length - 1)];

        for (int i = 0; i < 6 && balEc == anterior; i++) {
            balEc = lista[MathUtils.random(lista.length - 1)];
        }

        int n = balEc.formulas.length;

        balCoef = new int[n];

        for (int i = 0; i < n; i++) {
            balCoef[i] = 1;
        }

        balIntentos = 0;
        balResuelto = false;
        balEqPrevio = false;
        balMensaje = "Cambia los números con - y + hasta que los átomos sean iguales.";

        // Elementos que aparecen en la ecuación.
        List<String> elementos = new ArrayList<>();

        List<LinkedHashMap<String, Integer>> analisis = new ArrayList<>();

        for (int i = 0; i < n; i++) {

            LinkedHashMap<String, Integer> a = analizarFormula(balEc.formulas[i]);

            analisis.add(a);

            for (String sim : a.keySet()) {
                if (!elementos.contains(sim)) {
                    elementos.add(sim);
                }
            }
        }

        balElementos = elementos.toArray(new String[0]);
        balCuenta = new int[n][balElementos.length];

        for (int i = 0; i < n; i++) {
            for (int e = 0; e < balElementos.length; e++) {
                Integer c = analisis.get(i).get(balElementos[e]);
                balCuenta[i][e] = c == null ? 0 : c;
            }
        }

        decir(consejoBalanceo());

        recalcularBalanceo();
    }

    private int totalAtomos(int elemento, boolean izquierda) {

        int total = 0;

        int desde = izquierda ? 0 : balEc.reactivos;
        int hasta = izquierda ? balEc.reactivos : balEc.formulas.length;

        for (int i = desde; i < hasta; i++) {
            total += balCoef[i] * balCuenta[i][elemento];
        }

        return total;
    }

    private boolean balEquilibrada() {

        for (int e = 0; e < balElementos.length; e++) {
            if (totalAtomos(e, true) != totalAtomos(e, false)) {
                return false;
            }
        }

        return true;
    }

    private String ecuacionTexto(int[] coef) {

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < balEc.formulas.length; i++) {

            if (i > 0) {
                sb.append(i == balEc.reactivos ? "  ->  " : " + ");
            }

            if (coef[i] > 1) {
                sb.append(coef[i]).append(' ');
            }

            sb.append(balEc.formulas[i]);
        }

        return sb.toString();
    }

    // ---------- distribución de las moléculas en la mesa ----------

    private void recalcularBalanceo() {

        int usados = 0;

        for (int lado = 0; lado < 2; lado++) {

            int desde = lado == 0 ? 0 : balEc.reactivos;
            int hasta = lado == 0 ? balEc.reactivos : balEc.formulas.length;

            int total = 0;
            float ancho = 0f;

            for (int i = desde; i < hasta; i++) {
                total += balCoef[i];
                ancho = Math.max(ancho, molecula(balEc.formulas[i]).ancho);
            }

            if (total == 0) continue;

            float zonaX0 = lado == 0 ? -3.9f : 1.0f;
            float zonaW = 2.9f;
            float zonaZ0 = -1.5f;
            float zonaD = 3.4f;

            // Se reduce el tamaño hasta que quepan todas las moléculas.
            float esc = 1f;
            float celda = 1f;
            int cols = 1;
            int filas = 1;

            for (esc = 1f; esc >= 0.35f; esc -= 0.05f) {

                celda = (ancho + 0.2f) * esc;
                cols = Math.max(1, (int) (zonaW / celda));
                filas = (total + cols - 1) / cols;

                if (filas * celda <= zonaD) break;
            }

            int columnasUsadas = Math.min(cols, total);

            float margenX = (zonaW - columnasUsadas * celda) / 2f;
            float margenZ = (zonaD - filas * celda) / 2f;

            int k = 0;

            for (int i = desde; i < hasta; i++) {

                Molecula m = molecula(balEc.formulas[i]);

                for (int c = 0; c < balCoef[i]; c++) {

                    int col = k % cols;
                    int fila = k / cols;

                    float cx = zonaX0 + margenX + (col + 0.5f) * celda;
                    float cz = zonaZ0 + margenZ + (fila + 0.5f) * celda;

                    for (int a = 0; a < m.simbolos.length && usados < BAL_MAX_ATOMOS; a++, usados++) {

                        balTX[usados] = cx + m.ox[a] * esc;
                        balTZ[usados] = cz + m.oz[a] * esc;
                        balTY[usados] = MESA_ARRIBA + (m.radio[a] + m.oy[a]) * esc;
                        balTEsc[usados] = 2f * m.radio[a] * esc;

                        if (!m.simbolos[a].equals(balSim[usados])) {
                            balSim[usados] = m.simbolos[a];
                            colorear(balAtomos[usados], colorAtomoSim(m.simbolos[a]));
                        }
                    }

                    k++;
                }
            }
        }

        // Los átomos que ya no se usan se encogen hasta desaparecer.
        for (int i = usados; i < BAL_MAX_ATOMOS; i++) {
            balTEsc[i] = 0f;
        }
    }

    private void actualizarConfeti(float delta) {

        for (int i = 0; i < MAX_CONFETI; i++) {

            if (confVida[i] <= 0f) continue;

            confVida[i] -= delta;
            confVY[i] -= 9f * delta;

            confX[i] += confVX[i] * delta;
            confY[i] += confVY[i] * delta;
            confZ[i] += confVZ[i] * delta;

            if (confY[i] < MESA_ARRIBA + 0.07f) {
                confY[i] = MESA_ARRIBA + 0.07f;
                confVY[i] *= -0.35f;
                confVX[i] *= 0.8f;
                confVZ[i] *= 0.8f;
            }

            float esc = Math.max(0.001f, Math.min(1f, confVida[i]));

            confeti[i].transform.setToTranslation(confX[i], confY[i], confZ[i]).scale(esc, esc, esc);
        }
    }

    private void actualizarBalanceo3D(float delta) {

        if (balEc == null) {
            return;
        }

        brilloBal += ((balEquilibrada() ? 1f : 0f) - brilloBal) * Math.min(1f, delta * 4f);

        float pulso = 1f + 0.05f * brilloBal * MathUtils.sin(tiempo * 6f);

        listaBalanceo.clear();

        listaBalanceo.add(mesaInstancia);
        listaBalanceo.add(balFlecha1);
        listaBalanceo.add(balFlecha2);

        float k = Math.min(1f, delta * 8f);

        for (int i = 0; i < BAL_MAX_ATOMOS; i++) {

            if (balTEsc[i] <= 0.001f && balEsc[i] <= 0.01f) {
                balEsc[i] = 0f;
                continue;
            }

            // Un átomo nuevo aparece directamente en su sitio y va creciendo.
            if (balEsc[i] <= 0.01f) {
                balX[i] = balTX[i];
                balY[i] = balTY[i];
                balZ[i] = balTZ[i];
            }

            balX[i] += (balTX[i] - balX[i]) * k;
            balY[i] += (balTY[i] - balY[i]) * k;
            balZ[i] += (balTZ[i] - balZ[i]) * k;
            balEsc[i] += (balTEsc[i] - balEsc[i]) * k;

            float esc = Math.max(0.001f, balEsc[i] * pulso);

            balAtomos[i].transform.setToTranslation(balX[i], balY[i], balZ[i]).scale(esc, esc, esc);

            if (balEsc[i] > 0.02f) {
                listaBalanceo.add(balAtomos[i]);
            }
        }

        actualizarConfeti(delta);

        for (int i = 0; i < MAX_CONFETI; i++) {
            if (confVida[i] > 0f) listaBalanceo.add(confeti[i]);
        }
    }

    // ---------- acciones del jugador ----------

    private void cambiarCoef(int i, int paso) {

        if (balResuelto || balEc == null) {
            return;
        }

        balCoef[i] = MathUtils.clamp(balCoef[i] + paso, 1, BAL_MAX_COEF);

        reproducir(sndSoltar);

        recalcularBalanceo();

        boolean eq = balEquilibrada();

        if (eq && !balEqPrevio) {
            reproducir(sndEquilibrio);
            decir("¡Los átomos están iguales a los dos lados! ¿Ya puedes comprobar?");
        }

        balEqPrevio = eq;

        actualizarBalanceoUI();
    }

    private void comprobarBalanceo() {

        if (balResuelto) {
            return;
        }

        balIntentos++;

        int g = balCoef[0];

        for (int i = 1; i < balCoef.length; i++) {
            g = MotorQuimico.mcd(g, balCoef[i]);
        }

        boolean eq = balEquilibrada();

        if (eq && g == 1) {

            int xp = balIntentos == 1 ? 6 : (balIntentos == 2 ? 4 : 2);

            balRacha = balIntentos == 1 ? balRacha + 1 : 0;
            balMejorRacha = Math.max(balMejorRacha, balRacha);
            balAciertos++;
            aciertosBal[balNivel]++;
            balResuelto = true;

            boolean subioJugador = ganarXp(xp);

            balMensaje = "¡Muy bien! Los átomos de cada elemento son iguales a los dos lados: "
                + ecuacionTexto(balCoef) + ".  (+" + xp + " XP)";

            if (balNivel == balNivelDesbloqueado && balNivel < 3
                && aciertosBal[balNivel] >= ACIERTOS_PARA_SUBIR_BAL) {

                balNivelDesbloqueado++;
                balMensaje += "  ¡NIVEL " + balNivelDesbloqueado + " DESBLOQUEADO!";
                reproducir(sndNivel);

            } else if (subioJugador) {
                balMensaje += "  ¡Subiste al nivel " + nivelJugador() + " de científico!";
            } else {
                reproducir(sndOk);
            }

            lanzarConfeti();
            guardarProgreso();

            decir(balIntentos == 1
                ? "¡Perfecto, sin pistas! Los átomos no se crean ni se destruyen."
                : "¡Bien! La próxima intenta sin ayuda.");

            revisarLogros();

        } else {

            balRacha = 0;
            reproducir(sndError);

            if (balIntentos >= 3) {

                balMensaje = "Mira la solución: " + ecuacionTexto(balEc.solucion)
                    + ". Truco: empieza por el elemento que aparece en menos sustancias "
                    + "y deja el oxígeno y el hidrógeno para el final. ¡Ahora prueba con otra!";

                balCoef = balEc.solucion.clone();
                balResuelto = true;

                recalcularBalanceo();

                decir("No te preocupes, así se aprende. Mira la solución y prueba con otra.");

            } else if (eq) {

                balMensaje = "Los átomos están iguales, pero se puede simplificar. "
                    + "Divide todos los números entre " + g + ".";

                decir("¡Casi! Esa ecuación se puede escribir con números más pequeños.");

            } else {

                // Primer elemento que no coincide.
                int mal = 0;

                for (int e = 0; e < balElementos.length; e++) {
                    if (totalAtomos(e, true) != totalAtomos(e, false)) {
                        mal = e;
                        break;
                    }
                }

                int izq = totalAtomos(mal, true);
                int der = totalAtomos(mal, false);

                String simbolo = balElementos[mal];
                Elemento elemento = TablaPeriodica.buscar(simbolo);
                String nombre = elemento != null ? elemento.getNombre() : simbolo;

                if (balIntentos == 1) {

                    balMensaje = "Todavía no. Cuenta los átomos de " + nombre + " (" + simbolo
                        + "): hay " + izq + " a la izquierda y " + der + " a la derecha.";

                    decir("¡Casi! Mira la cuenta de átomos: los números rojos no son iguales.");

                } else {

                    balMensaje = "Pista: el número de cada sustancia multiplica todos sus átomos. "
                        + (izq < der
                        ? "A la izquierda faltan átomos de " + simbolo
                        + ". Sube el número de una sustancia de la izquierda que lo tenga."
                        : "A la derecha faltan átomos de " + simbolo
                        + ". Sube el número de una sustancia de la derecha que lo tenga.");

                    decir("Recuerda: los átomos que hay a un lado deben aparecer al otro lado.");
                }
            }
        }

        actualizarBalanceoUI();
    }

    private void nuevaEcuacion() {

        elegirEcuacion();
        reconstruirSinAnimar();
    }

    // ---------- pantalla ----------

    private void actualizarBalanceoUI() {

        if (balLabEcuacion == null || balEc == null) {
            return;
        }

        balLabEcuacion.setText(bonita(ecuacionTexto(balCoef)));

        for (int i = 0; i < balEc.formulas.length; i++) {
            balLabCoef[i].setText(String.valueOf(balCoef[i]));
        }

        for (int e = 0; e < balElementos.length; e++) {

            int izq = totalAtomos(e, true);
            int der = totalAtomos(e, false);

            balLabElem[e].setText(
                balElementos[e] + ":  izquierda " + izq + "   derecha " + der
                    + (izq == der ? "   (igual)" : "")
            );

            balLabElem[e].setStyle(
                skin.get(izq == der ? "ok" : "alerta", Label.LabelStyle.class));
        }

        balLabMensaje.setText(bonita(balMensaje));

        balLabEstad.setText(
            "Racha: " + balRacha + "   Mejor: " + balMejorRacha + "   Resueltas: " + balAciertos);

        for (int i = 1; i <= 3; i++) {

            boolean abierto = i <= balNivelDesbloqueado;

            balBtnNivel[i].setText(!abierto ? "?" : (i == balNivel ? "[" + i + "]" : String.valueOf(i)));
            balBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == balNivel ? 1f : 0.75f);
        }

        String progreso = balNivel < 3
            ? "Aciertos: " + Math.min(aciertosBal[balNivel], ACIERTOS_PARA_SUBIR_BAL)
            + " / " + ACIERTOS_PARA_SUBIR_BAL
            + (balNivel < balNivelDesbloqueado ? "  (superado)" : "")
            : "Aciertos: " + aciertosBal[balNivel];

        balLabNivel.setText(bonita("NIVEL " + balNivel + ": " + NOMBRES_NIVEL_BAL[balNivel] + "\n" + progreso));

        balBtnSiguiente.setVisible(balResuelto);

        balBtnComprobar.setDisabled(balResuelto);
        balBtnComprobar.getColor().a = balResuelto ? 0.5f : 1f;
    }

    private void construirBalanceo() {

        stage.clear();

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            reservaDerecha = panelAncho + 16f;
            reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.52f;
            reservaDerecha = 0f;
            reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        if (balEc == null) {
            elegirEcuacion();
        } else {
            recalcularBalanceo();
        }

        if (ultimaPantallaDr != Pantalla.BALANCEO) {
            ultimaPantallaDr = Pantalla.BALANCEO;
            decir(consejoBalanceo());
        }

        Table tarjeta = crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(crearLabel("BALANCEO DE ECUACIONES 3D", "titulo", 1.3f))
            .padBottom(8f).row();

        tarjeta.add(crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(crearParrafo(
                "¿CÓMO SE JUEGA?\n"
                    + "1. Cambia los números con - y +: son las moléculas de cada sustancia.\n"
                    + "2. Los átomos de cada elemento deben ser iguales a los dos lados de la flecha.\n"
                    + "3. Pulsa COMPROBAR.",
                "detalle"))
            .width(interior).padBottom(10f).row();

        // Niveles.
        balLabNivel = crearParrafo("", "titulo");

        tarjeta.add(balLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 12f) / 3f;

        for (int i = 1; i <= 3; i++) {

            final int nivel = i;

            balBtnNivel[i] = crearBoton(String.valueOf(i), "jugar");

            balBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > balNivelDesbloqueado || nivel == balNivel) {
                        return;
                    }

                    balNivel = nivel;
                    guardarProgreso();
                    nuevaEcuacion();
                }
            });

            filaNivel.add(balBtnNivel[i])
                .width(anchoNivel)
                .height(40f)
                .padRight(i < 3 ? 6f : 0f);
        }

        tarjeta.add(filaNivel).width(interior).padBottom(10f).row();

        // La ecuación con los números del jugador.
        balLabEcuacion = crearParrafo("", "titulo");
        balLabEcuacion.setFontScale(1.15f * escalaFuente());

        tarjeta.add(balLabEcuacion).width(interior).padBottom(10f).row();

        // Una fila por sustancia.
        balLabCoef = new Label[balEc.formulas.length];

        for (int i = 0; i < balEc.formulas.length; i++) {

            if (i == 0) {
                tarjeta.add(crearLabel("REACTIVOS (izquierda)", "detalle", 0.85f)).padBottom(4f).row();
            } else if (i == balEc.reactivos) {
                tarjeta.add(crearLabel("PRODUCTOS (derecha)", "detalle", 0.85f)).padTop(4f).padBottom(4f).row();
            }

            final int indice = i;

            Table fila = new Table();

            Label formula = crearLabel(bonita(balEc.formulas[i]), "titulo", 1.2f);
            Label coef = crearLabel("1", "texto", 1.3f);

            coef.setAlignment(Align.center);
            balLabCoef[i] = coef;

            TextButton menos = crearBoton("-", "retos");
            TextButton mas = crearBoton("+", "aprender");

            menos.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    cambiarCoef(indice, -1);
                }
            });

            mas.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    cambiarCoef(indice, 1);
                }
            });

            fila.add(formula).width(100f).left();
            fila.add(menos).size(54f, 44f).padRight(8f);
            fila.add(coef).width(40f);
            fila.add(mas).size(54f, 44f).padLeft(8f);

            tarjeta.add(fila).padBottom(6f).row();
        }

        // Cuenta de átomos por elemento.
        tarjeta.add(crearLabel("CUENTA DE ÁTOMOS", "titulo", 1f)).padTop(8f).padBottom(4f).row();

        balLabElem = new Label[balElementos.length];

        for (int e = 0; e < balElementos.length; e++) {

            Table fila = new Table();

            Table muestra = new Table();
            muestra.setBackground(skin.newDrawable("pixel", colorAtomoSim(balElementos[e])));

            Label l = crearLabel("", "texto", 1f);
            balLabElem[e] = l;

            fila.add(muestra).size(16f).padRight(8f);
            fila.add(l).left();

            tarjeta.add(fila).padBottom(3f).row();
        }

        balBtnComprobar = crearBoton("COMPROBAR", "jugar");

        balBtnComprobar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                comprobarBalanceo();
            }
        });

        tarjeta.add(balBtnComprobar).width(interior).height(52f).padTop(10f).padBottom(10f).row();

        balLabMensaje = crearParrafo("", "detalle");

        tarjeta.add(balLabMensaje).width(interior).padBottom(10f).row();

        balBtnSiguiente = crearBoton("SIGUIENTE ECUACIÓN", "aprender");

        balBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevaEcuacion();
            }
        });

        tarjeta.add(balBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        balLabEstad = crearLabel("", "detalle", 0.9f);

        tarjeta.add(balLabEstad).padBottom(10f).row();

        TextButton volver = crearBoton("VOLVER A APRENDER", "volver");

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.APRENDER);
            }
        });

        tarjeta.add(volver).width(interior).height(46f).row();

        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        stage.addActor(raiz);

        stage.setScrollFocus(scroll);

        actualizarBalanceoUI();
    }

    // =====================================================
    // DR. CHEM, LOGROS Y SALA DE RETOS
    // =====================================================

    private void decir(String texto) {

        drChemTexto = texto;

        if (labDrChem != null) {
            labDrChem.setText(bonita(texto));
        }
    }

    /** Burbuja con el avatar de Dr. Chem y su mensaje actual. */
    private Table crearBurbujaDrChem(float interior) {

        Table burbuja = crearTarjeta();
        burbuja.pad(10f);

        Table avatar = new Table();

        avatar.setBackground(skin.getDrawable("avatar"));
        avatar.add(crearLabel("DC", "texto", 0.9f));

        labDrChem = crearParrafo(bonita(drChemTexto), "texto");
        labDrChem.setAlignment(Align.left);

        burbuja.add(avatar).size(44f).padRight(10f);
        burbuja.add(labDrChem).width(interior - 74f);

        return burbuja;
    }

    private String consejoNivel() {

        switch (ctNivel) {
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

    private String nombreCompuestoActual() {

        Elemento m = listaMetales.get(indiceMetal);
        Elemento n = listaNoMetales.get(indiceNoMetal);

        int[] v = m.getValenciasPositivas();

        return explicacionQuimica.nombreCompuesto(
            m.getSimbolo(), n.getSimbolo(), v[indiceValencia % v.length]);
    }

    private int progresoLogro(String id) {

        switch (id) {
            case "primeros":
            case "experto":
                return ctAciertos;
            case "explorador":
                return elementosVistos.size();
            case "experimentador":
            case "quimico":
                return combosDescubiertos.size();
            case "memoria":
                return quizMejor;
            case "equilibrador":
                return ctMejorRacha;
            case "maestro":
                return nivelDesbloqueado;
            case "equilibrista":
            case "balanceador":
                return balAciertos;
            case "maestrobal":
                return balNivelDesbloqueado;
            case "reaccionista":
            case "investigador":
                return reaccionesDescubiertas.size();
            case "solucionista":
                return solAciertos;
            case "maestrosol":
                return solNivelDes;
            default:
                return 0;
        }
    }

    /** Entrega los logros que ya se cumplieron. Devuelve el aviso, o null si no hay nuevos. */
    private String comprobarLogros() {

        StringBuilder aviso = new StringBuilder();

        for (Logro l : LOGROS) {

            if (logrosGanados.contains(l.id) || progresoLogro(l.id) < l.meta) {
                continue;
            }

            logrosGanados.add(l.id);
            ganarXp(l.premio);

            if (aviso.length() > 0) aviso.append('\n');

            aviso.append("¡LOGRO: ").append(l.nombre).append("! +").append(l.premio).append(" XP");
        }

        if (aviso.length() == 0) {
            return null;
        }

        guardarProgreso();

        return aviso.toString();
    }

    private void revisarLogros() {

        String aviso = comprobarLogros();

        if (aviso != null) {
            reproducir(sndNivel);
            mostrarAviso(aviso);
        }
    }

    /** Cartel que aparece arriba unos segundos. */
    private void mostrarAviso(String texto) {

        Table aviso = new Table();

        aviso.setBackground(skin.getDrawable("badge"));
        aviso.pad(12f);
        aviso.setTouchable(Touchable.disabled);

        for (String linea : texto.split("\n")) {
            aviso.add(crearLabel(linea, "texto", 1f)).padBottom(2f).row();
        }

        aviso.pack();

        aviso.setPosition(
            (stage.getViewport().getWorldWidth() - aviso.getWidth()) / 2f,
            stage.getViewport().getWorldHeight() - aviso.getHeight() - 20f
        );

        aviso.getColor().a = 0f;

        aviso.addAction(Actions.sequence(
            Actions.fadeIn(0.25f),
            Actions.delay(3.2f),
            Actions.fadeOut(0.4f),
            Actions.removeActor()
        ));

        stage.addActor(aviso);
    }

    private void construirRetos() {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        // Si ya cumplió algún logro antes de esta pantalla, se entrega ahora.
        String avisoNuevo = comprobarLogros();

        float ancho = Math.min(600f, stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = crearTarjeta();

        tarjeta.add(crearLabel("SALA DE RETOS", "titulo", 1.8f)).padBottom(6f).row();

        tarjeta.add(crearParrafo(
                "Logros: " + logrosGanados.size() + " / " + LOGROS.length
                    + "   ·   Nivel de científico: " + nivelJugador(),
                "detalle"))
            .width(interior).padBottom(12f).row();

        // Datos del jugador.
        Table datos = crearTarjeta();
        datos.pad(14f);

        datos.add(crearLabel("TUS DATOS", "titulo", 1f)).padBottom(6f).row();

        datos.add(crearParrafo(
                "Elementos descubiertos: " + elementosVistos.size() + " / 118\n"
                    + "Compuestos formados: " + combosDescubiertos.size() + "\n"
                    + "Desafíos acertados: " + ctAciertos + "\n"
                    + "Mejor racha sin pistas: " + ctMejorRacha + "\n"
                    + "Nivel del Constructor: " + nivelDesbloqueado + " / " + DesafioFormula.NIVELES,
                "texto"))
            .width(interior - 28f);

        tarjeta.add(datos).width(interior).padBottom(14f).row();

        // Una fila por logro.
        for (Logro l : LOGROS) {

            boolean ganado = logrosGanados.contains(l.id);
            int progreso = Math.min(progresoLogro(l.id), l.meta);

            Table fila = crearTarjeta();
            fila.pad(12f);

            Table medalla = new Table();

            medalla.setBackground(skin.getDrawable(ganado ? "badge" : "tarjeta"));
            medalla.add(crearLabel(
                ganado ? "LISTO" : progreso + " / " + l.meta,
                ganado ? "titulo" : "detalle",
                0.9f)).pad(6f);

            Table textos = new Table();

            textos.add(crearLabel(l.nombre, ganado ? "titulo" : "texto", 1.05f)).left().row();

            Label descripcion = crearParrafo(l.desc, "detalle");
            descripcion.setAlignment(Align.left);

            textos.add(descripcion).width(interior - 114f).left().padTop(2f).row();

            textos.add(crearLabel(
                ganado ? "COMPLETADO  (+" + l.premio + " XP)" : "Premio: +" + l.premio + " XP",
                ganado ? "titulo" : "detalle",
                0.8f)).left().padTop(3f);

            fila.add(medalla).width(74f).height(46f).padRight(12f).top();
            fila.add(textos).growX().left();

            tarjeta.add(fila).width(interior).padBottom(8f).row();
        }

        agregarVolver(tarjeta, interior, 52f);

        colocarCentrado(tarjeta, ancho);

        if (avisoNuevo != null) {
            reproducir(sndNivel);
            mostrarAviso(avisoNuevo);
        }
    }

    // =====================================================
    // PROGRESO GUARDADO, EXPERIENCIA, SONIDOS Y CONFETI
    // =====================================================

    /** Borra todo el progreso guardado y vuelve al menú. */
    private void reiniciarProgreso() {

        experiencia = 0;
        quizMejor = 0;
        ctAciertos = 0;
        ctMejorRacha = 0;
        ctRacha = 0;
        nivelDesbloqueado = 1;
        ctNivel = 1;

        balAciertos = 0;
        balMejorRacha = 0;
        balRacha = 0;
        balNivelDesbloqueado = 1;
        balNivel = 1;

        for (int i = 0; i < aciertosNivel.length; i++) aciertosNivel[i] = 0;
        for (int i = 0; i < aciertosBal.length; i++) aciertosBal[i] = 0;

        combosDescubiertos.clear();
        elementosVistos.clear();
        logrosGanados.clear();
        reaccionesDescubiertas.clear();
        reaccionesAcertadas.clear();

        solNivel = 1;
        solNivelDes = 1;
        solAciertos = 0;
        solRacha = 0;

        for (int i = 0; i < aciertosSol.length; i++) aciertosSol[i] = 0;

        solVioLeccion = false;
        solModo = 0;
        solPagina = 0;

        solDesafio = null;
        solResuelto = false;

        reacA = 0;
        reacB = 2;
        reacPrediccion = ReaccionesQuimicas.P_NINGUNA;
        reacPista = 0;

        // Los desafíos se vuelven a generar desde el nivel 1.
        ctDesafio = null;
        ctResuelto = false;
        balEc = null;
        balResuelto = false;

        if (prefs != null) {
            prefs.clear();
        }

        guardarProgreso();

        irA(Pantalla.MENU);

        mostrarAviso("Progreso reiniciado");
    }

    private int nivelJugador() {
        return 1 + experiencia / 100;
    }

    private String textoXp() {
        return (experiencia % 100) + " / 100 XP";
    }

    /** Suma experiencia y guarda. Devuelve true si el jugador subió de nivel. */
    private boolean ganarXp(int cantidad) {

        int antes = nivelJugador();

        experiencia += cantidad;

        guardarProgreso();

        if (nivelJugador() > antes) {
            reproducir(sndNivel);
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

    private void cargarProgreso() {

        experiencia = prefs.getInteger("xp", experiencia);
        quizMejor = prefs.getInteger("quizMejor", 0);
        ctAciertos = prefs.getInteger("ctAciertos", 0);
        ctMejorRacha = prefs.getInteger("ctMejorRacha", 0);
        sonidoActivo = prefs.getBoolean("sonido", true);
        tamanoTexto = MathUtils.clamp(prefs.getInteger("tamanoTexto", 1), 0, TAMANOS_TEXTO.length - 1);
        ayudaVista = prefs.getBoolean("ayudaVista", false);

        nivelDesbloqueado = MathUtils.clamp(
            prefs.getInteger("nivelDesbloqueado", 1), 1, DesafioFormula.NIVELES);

        ctNivel = MathUtils.clamp(prefs.getInteger("ctNivel", 1), 1, nivelDesbloqueado);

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
        solNivel = MathUtils.clamp(prefs.getInteger("solNivel", 1), 1, solNivelDes);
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
        balNivel = MathUtils.clamp(prefs.getInteger("balNivel", 1), 1, balNivelDesbloqueado);

        String[] aciertosB = prefs.getString("aciertosBal", "").split(",");

        for (int i = 0; i < aciertosB.length && i + 1 < aciertosBal.length; i++) {
            try {
                aciertosBal[i + 1] = Integer.parseInt(aciertosB[i].trim());
            } catch (NumberFormatException e) {
                aciertosBal[i + 1] = 0;
            }
        }
    }

    private void guardarProgreso() {

        if (prefs == null) {
            return;
        }

        prefs.putInteger("xp", experiencia);
        prefs.putInteger("quizMejor", quizMejor);
        prefs.putInteger("ctAciertos", ctAciertos);
        prefs.putInteger("ctMejorRacha", ctMejorRacha);
        prefs.putInteger("nivelDesbloqueado", nivelDesbloqueado);
        prefs.putInteger("ctNivel", ctNivel);
        prefs.putBoolean("sonido", sonidoActivo);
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
        prefs.putInteger("solNivel", solNivel);
        prefs.putInteger("solAciertos", solAciertos);
        prefs.putBoolean("solLeccion", solVioLeccion);
        prefs.putString("aciertosSol", aciertosSol[1] + "," + aciertosSol[2] + "," + aciertosSol[3]);

        prefs.putInteger("balAciertos", balAciertos);
        prefs.putInteger("balMejorRacha", balMejorRacha);
        prefs.putInteger("balNivelDes", balNivelDesbloqueado);
        prefs.putInteger("balNivel", balNivel);
        prefs.putString("aciertosBal", aciertosBal[1] + "," + aciertosBal[2] + "," + aciertosBal[3]);

        prefs.flush();
    }

    private void reproducir(Sound sonido) {

        if (sonidoActivo && sonido != null) {
            sonido.play(0.8f);
        }
    }

    private void crearSonidos() {

        sndClic = crearSonido("clic.wav", new float[]{900f}, 0.04f, 0.25f, false);
        sndSoltar = crearSonido("soltar.wav", new float[]{520f}, 0.09f, 0.40f, false);
        sndOk = crearSonido("ok.wav", new float[]{523f, 659f, 784f, 1047f}, 0.11f, 0.50f, false);
        sndError = crearSonido("error.wav", new float[]{200f, 150f}, 0.16f, 0.45f, true);
        sndEquilibrio = crearSonido("equilibrio.wav", new float[]{880f, 1175f}, 0.14f, 0.40f, false);
        sndNivel = crearSonido("nivel.wav",
            new float[]{523f, 659f, 784f, 1047f, 1319f}, 0.12f, 0.50f, false);
    }

    /** Genera un sonido sencillo (notas con caída suave) y lo carga. */
    private Sound crearSonido(String archivo, float[] notas, float duracionNota,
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

    /** Explosión de confeti sobre la zona de unión. */
    private void lanzarConfeti() {

        for (int i = 0; i < MAX_CONFETI; i++) {

            confX[i] = ZONA_CX + MathUtils.random(-1.5f, 1.5f);
            confY[i] = 0.9f;
            confZ[i] = ZONA_CZ + MathUtils.random(-0.6f, 0.6f);

            confVX[i] = MathUtils.random(-2.2f, 2.2f);
            confVY[i] = MathUtils.random(3.5f, 6.5f);
            confVZ[i] = MathUtils.random(-1.5f, 1.5f);

            confVida[i] = MathUtils.random(1.0f, 1.8f);

            colorear(confeti[i], COLORES_CONFETI[i % COLORES_CONFETI.length]);
        }
    }

    // =====================================================
    // CAPITULO 2: CONSTRUCTOR MOLECULAR EN 3D
    // El estudiante arrastra átomos a la zona verde. Los electrones del metal
    // buscan un hueco en los no metales: cuando todos tienen lugar, las cargas
    // están equilibradas y los átomos se enlazan.
    // =====================================================

    private void crearModelosConstructor(ModelBuilder builder, long attr) {

        modeloAtomo = registrar(
            builder.createSphere(1f, 1f, 1f, 28, 28,
                crearMaterial(Color.WHITE, 1f, 50f), attr));

        Model modeloElectron = registrar(
            builder.createSphere(0.18f, 0.18f, 0.18f, 10, 10,
                crearMaterial(Color.WHITE, 1f, 90f), attr));

        Model modeloHueco = registrar(
            builder.createSphere(0.24f, 0.24f, 0.24f, 10, 10,
                crearMaterial(new Color(1f, 0.30f, 0.30f, 1f), 0.45f, 40f), attr));

        Model modeloZona = registrar(
            builder.createBox(2f * ZONA_MEDIO_X, 0.02f, 2f * ZONA_MEDIO_Z,
                crearMaterial(new Color(0.2f, 0.8f, 0.5f, 1f), 0.30f, 10f), attr));

        Model modeloPedestal = registrar(
            builder.createCylinder(1.2f, PEDESTAL_ALTO, 1.2f, 24,
                crearMaterial(new Color(0.12f, 0.28f, 0.45f, 1f), 1f, 40f), attr));

        Model modeloEnlace = registrar(
            builder.createCylinder(1f, 1f, 1f, 12,
                crearMaterial(new Color(0.4f, 1f, 0.6f, 1f), 1f, 60f), attr));

        zonaInstancia = new ModelInstance(modeloZona);
        zonaInstancia.transform.setToTranslation(ZONA_CX, MESA_ARRIBA + 0.012f, ZONA_CZ);

        pedestalM = new ModelInstance(modeloPedestal);
        pedestalM.transform.setToTranslation(ESTACION_M_X, MESA_ARRIBA + PEDESTAL_ALTO / 2f, ZONA_CZ);

        pedestalN = new ModelInstance(modeloPedestal);
        pedestalN.transform.setToTranslation(ESTACION_N_X, MESA_ARRIBA + PEDESTAL_ALTO / 2f, ZONA_CZ);

        estacionMetal = new AtomoVis();
        estacionMetal.inst = new ModelInstance(modeloAtomo);
        estacionMetal.metal = true;
        estacionMetal.radio = RADIO_METAL;
        estacionMetal.x = ESTACION_M_X;
        estacionMetal.z = ZONA_CZ;
        estacionMetal.y = MESA_ARRIBA + PEDESTAL_ALTO + RADIO_METAL;

        estacionNoMetal = new AtomoVis();
        estacionNoMetal.inst = new ModelInstance(modeloAtomo);
        estacionNoMetal.metal = false;
        estacionNoMetal.radio = RADIO_NOMETAL;
        estacionNoMetal.x = ESTACION_N_X;
        estacionNoMetal.z = ZONA_CZ;
        estacionNoMetal.y = MESA_ARRIBA + PEDESTAL_ALTO + RADIO_NOMETAL;

        for (int i = 0; i < MAX_ELECTRONES; i++) {
            electrones[i] = new ModelInstance(modeloElectron);
        }

        for (int i = 0; i < MAX_HUECOS; i++) {
            huecos[i] = new ModelInstance(modeloHueco);
        }

        for (int i = 0; i < enlaces.length; i++) {
            enlaces[i] = new ModelInstance(modeloEnlace);
        }

        Model modeloConfeti = registrar(
            builder.createSphere(0.14f, 0.14f, 0.14f, 8, 8,
                crearMaterial(Color.WHITE, 1f, 60f), attr));

        for (int i = 0; i < MAX_CONFETI; i++) {
            confeti[i] = new ModelInstance(modeloConfeti);
        }

        // Balanceo: átomos de baja resolución (hay muchos) y la flecha central.
        Model modeloAtomoBajo = registrar(
            builder.createSphere(1f, 1f, 1f, 12, 12,
                crearMaterial(Color.WHITE, 1f, 50f), attr));

        for (int i = 0; i < BAL_MAX_ATOMOS; i++) {
            balAtomos[i] = new ModelInstance(modeloAtomoBajo);
        }

        Model flechaCuerpo = registrar(
            builder.createBox(1.0f, 0.12f, 0.28f,
                crearMaterial(new Color(0.10f, 0.85f, 1f, 1f), 1f, 60f), attr));

        Model flechaPunta = registrar(
            builder.createCone(0.55f, 0.6f, 0.55f, 16,
                crearMaterial(new Color(0.10f, 0.85f, 1f, 1f), 1f, 60f), attr));

        balFlecha1 = new ModelInstance(flechaCuerpo);
        balFlecha1.transform.setToTranslation(-0.1f, MESA_ARRIBA + 0.08f, ZONA_CZ);

        balFlecha2 = new ModelInstance(flechaPunta);
        balFlecha2.transform
            .setToTranslation(0.65f, MESA_ARRIBA + 0.08f, ZONA_CZ)
            .rotate(Vector3.Z, -90f);
    }

    // ---------- desafío ----------

    private void nuevoDesafio() {

        // Un desafío del nivel elegido, distinto al anterior.
        String anterior = ctDesafio == null ? "" : ctDesafio.getFormula() + ctDesafio.getNombre();

        ctDesafio = DesafioFormula.aleatorio(ctNivel);

        for (int intento = 0;
             intento < 6 && (ctDesafio.getFormula() + ctDesafio.getNombre()).equals(anterior);
             intento++) {
            ctDesafio = DesafioFormula.aleatorio(ctNivel);
        }

        ctSubMetal = 0;
        ctSubNoMetal = 0;
        ctIntentos = 0;
        ctResuelto = false;

        ctMensaje = "Arrastra átomos a la zona verde y pulsa COMPROBAR.";

        for (int i = 0; i < atomos.size; i++) {
            if (atomos.get(i).etiqueta != null) {
                atomos.get(i).etiqueta.remove();
            }
        }

        atomos.clear();
        zonaM.clear();
        zonaN.clear();
        ordenZona.clear();

        atomoArrastrado = null;
        punteroArrastre = -1;

        electronesActivos = 0;
        brilloEquilibrio = 0f;
        sacudida = 0f;

        colorM.set(colorElemento(ctDesafio.getMetal()));
        colorN.set(colorElemento(ctDesafio.getNoMetal()));

        decir(consejoNivel());
    }

    private boolean mostrarElectrones() {
        return ctDesafio != null && (!ctModoNombre || ctIntentos > 0 || ctResuelto);
    }

    private int contar(boolean metal) {

        int c = 0;

        for (int i = 0; i < atomos.size; i++) {
            AtomoVis a = atomos.get(i);
            if (a.enZona && a.metal == metal) c++;
        }

        return c;
    }

    private boolean puedeAgregar(boolean metal) {
        return contar(metal) < MAX_POR_TIPO && contar(true) + contar(false) < MAX_TOTAL;
    }

    private Label nuevaEtiqueta() {

        Label l = crearLabel("", "texto", 0.95f);

        l.setAlignment(Align.center);
        l.setTouchable(Touchable.disabled);

        return l;
    }

    private void ponerTexto(Label l, String texto) {

        if (l == null) return;

        l.setText(texto);
        l.setSize(l.getPrefWidth(), l.getPrefHeight());
    }

    private AtomoVis crearAtomo(boolean metal) {

        AtomoVis a = new AtomoVis();

        a.metal = metal;
        a.radio = metal ? RADIO_METAL : RADIO_NOMETAL;
        a.inst = new ModelInstance(modeloAtomo);

        colorear(a.inst, metal ? colorM : colorN);

        a.etiqueta = nuevaEtiqueta();
        ponerTexto(a.etiqueta, metal
            ? ctDesafio.getMetal().getSimbolo()
            : ctDesafio.getNoMetal().getSimbolo());

        if (capaEtiquetas != null) {
            capaEtiquetas.addActor(a.etiqueta);
        }

        AtomoVis origen = metal ? estacionMetal : estacionNoMetal;

        a.x = origen.x;
        a.y = origen.y;
        a.z = origen.z;

        atomos.add(a);

        return a;
    }

    private void eliminarAtomo(AtomoVis a) {

        atomos.removeValue(a, true);

        if (a.etiqueta != null) {
            a.etiqueta.remove();
        }
    }

    // ---------- distribución de los átomos dentro de la zona ----------

    private void recalcularLayout() {

        zonaM.clear();
        zonaN.clear();
        ordenZona.clear();

        for (int i = 0; i < atomos.size; i++) {
            AtomoVis a = atomos.get(i);

            if (a.enZona) {
                if (a.metal) zonaM.add(a); else zonaN.add(a);
            }
        }

        int m = zonaM.size;
        int n = zonaN.size;
        int total = m + n;

        if (total == 0) {
            return;
        }

        // Se intercalan: el tipo menos numeroso queda entre los más numerosos
        // (por ejemplo Cl Mg Cl).
        boolean noMetalesSonMas = n >= m;
        int cantB = Math.min(m, n);
        boolean[] esB = new boolean[total];

        for (int j = 0; j < cantB; j++) {
            int pos = (int) ((j + 0.5f) * total / cantB);
            esB[Math.min(pos, total - 1)] = true;
        }

        int im = 0;
        int ino = 0;

        for (int i = 0; i < total; i++) {

            boolean esMetal = noMetalesSonMas ? esB[i] : !esB[i];

            ordenZona.add(esMetal ? zonaM.get(im++) : zonaN.get(ino++));
        }

        perFila = total <= 5 ? total : (total + 1) / 2;
        int filas = total <= 5 ? 1 : 2;

        for (int i = 0; i < total; i++) {

            int fila = i / perFila;
            int col = i % perFila;
            int cuenta = (fila == 0) ? perFila : total - perFila;

            AtomoVis a = ordenZona.get(i);

            a.tx = ZONA_CX + (col - (cuenta - 1) / 2f) * 0.95f;
            a.tz = ZONA_CZ + (filas == 1 ? 0f : (fila == 0 ? -0.55f : 0.55f));
        }
    }

    // ---------- toques sobre la escena 3D ----------

    private boolean calcularRayo(int sx, int sy) {

        float px = sx * (float) backW / Gdx.graphics.getWidth();
        float py = sy * (float) backH / Gdx.graphics.getHeight();

        float nx = ((px - vistaX) / vistaW) * 2f - 1f;
        float ny = (((backH - py) - vistaY) / vistaH) * 2f - 1f;

        if (nx < -1f || nx > 1f || ny < -1f || ny > 1f) {
            return false;
        }

        tmpA.set(nx, ny, -1f).prj(camera3D.invProjectionView);
        tmpB.set(nx, ny, 1f).prj(camera3D.invProjectionView);

        rayo.set(tmpA, tmpB.sub(tmpA).nor());

        return true;
    }

    /** Distancia al cuadrado si el rayo toca el átomo, o -1 si no lo toca. */
    private float golpe(AtomoVis a) {

        if (a == null) return -1f;

        tmpA.set(a.x, a.y, a.z);

        // Un poco más grande que el átomo para que sea fácil tocarlo con el dedo.
        if (Intersector.intersectRaySphere(rayo, tmpA, a.radio * 1.35f, tmpB)) {
            return rayo.origin.dst2(tmpA);
        }

        return -1f;
    }

    private boolean constructorToque(int sx, int sy, int pointer) {

        if (pantallaActual != Pantalla.CONSTRUCTOR || ctResuelto || ctDesafio == null
            || fichaAbierta() || atomoArrastrado != null) {
            return false;
        }

        if (!calcularRayo(sx, sy)) {
            return false;
        }

        float mejor = Float.MAX_VALUE;
        AtomoVis elegido = null;
        boolean desdePedestal = false;

        float d = golpe(estacionMetal);
        if (d >= 0f && d < mejor) { mejor = d; elegido = estacionMetal; desdePedestal = true; }

        d = golpe(estacionNoMetal);
        if (d >= 0f && d < mejor) { mejor = d; elegido = estacionNoMetal; desdePedestal = true; }

        for (int i = 0; i < atomos.size; i++) {
            AtomoVis a = atomos.get(i);

            if (!a.enZona) continue;

            d = golpe(a);
            if (d >= 0f && d < mejor) { mejor = d; elegido = a; desdePedestal = false; }
        }

        if (elegido == null) {
            return false;
        }

        if (desdePedestal) {

            if (!puedeAgregar(elegido.metal)) {
                ctMensaje = "La zona está llena. Saca algún átomo para poner otro.";
                actualizarConstructor();
                return true;
            }

            AtomoVis nuevo = crearAtomo(elegido.metal);
            nuevo.aparicion = 1f;
            elegido = nuevo;

        } else {
            elegido.enZona = false;
            recalcularLayout();
        }

        elegido.arrastrando = true;
        atomoArrastrado = elegido;
        punteroArrastre = pointer;

        actualizarConstructor();

        return true;
    }

    private boolean constructorArrastre(int sx, int sy, int pointer) {

        if (atomoArrastrado == null || pointer != punteroArrastre) {
            return false;
        }

        // El átomo sigue al dedo sobre un plano horizontal por encima de la mesa.
        float planoY = MESA_ARRIBA + atomoArrastrado.radio + 0.45f;

        // calcularRayo falla si el dedo sale de la zona 3D: en ese caso no se mueve.
        float px = sx * (float) backW / Gdx.graphics.getWidth();
        float py = sy * (float) backH / Gdx.graphics.getHeight();

        float nx = ((px - vistaX) / vistaW) * 2f - 1f;
        float ny = (((backH - py) - vistaY) / vistaH) * 2f - 1f;

        tmpA.set(nx, ny, -1f).prj(camera3D.invProjectionView);
        tmpB.set(nx, ny, 1f).prj(camera3D.invProjectionView);

        rayo.set(tmpA, tmpB.sub(tmpA).nor());

        float dy = rayo.direction.y;

        if (Math.abs(dy) < 0.0001f) {
            return true;
        }

        float t = (planoY - rayo.origin.y) / dy;

        if (t < 0f) {
            return true;
        }

        atomoArrastrado.x = MathUtils.clamp(rayo.origin.x + rayo.direction.x * t, -3.7f, 3.7f);
        atomoArrastrado.z = MathUtils.clamp(rayo.origin.z + rayo.direction.z * t, -1.7f, 1.7f);

        return true;
    }

    private boolean constructorSoltar(int pointer) {

        if (atomoArrastrado == null || pointer != punteroArrastre) {
            return false;
        }

        AtomoVis a = atomoArrastrado;

        atomoArrastrado = null;
        punteroArrastre = -1;

        a.arrastrando = false;

        boolean dentro = Math.abs(a.x - ZONA_CX) < ZONA_MEDIO_X
            && Math.abs(a.z - ZONA_CZ) < ZONA_MEDIO_Z;

        if (dentro && puedeAgregar(a.metal)) {
            a.enZona = true;
            reproducir(sndSoltar);
        } else {
            eliminarAtomo(a);

            if (dentro) {
                ctMensaje = "La zona está llena. Saca algún átomo para poner otro.";
            }
        }

        recalcularLayout();
        actualizarConstructor();

        return true;
    }

    // ---------- botones (+ y -) ----------

    private void agregarAtomoBoton(boolean metal) {

        if (ctResuelto || ctDesafio == null) {
            return;
        }

        if (!puedeAgregar(metal)) {
            ctMensaje = "La zona está llena. Quita algún átomo para poner otro.";
            actualizarConstructor();
            return;
        }

        AtomoVis a = crearAtomo(metal);

        a.enZona = true;
        a.tx = a.x;
        a.tz = a.z;

        reproducir(sndSoltar);

        recalcularLayout();
        actualizarConstructor();
    }

    private void quitarAtomoBoton(boolean metal) {

        if (ctResuelto || ctDesafio == null) {
            return;
        }

        for (int i = atomos.size - 1; i >= 0; i--) {
            AtomoVis a = atomos.get(i);

            if (a.enZona && a.metal == metal) {
                eliminarAtomo(a);
                break;
            }
        }

        recalcularLayout();
        actualizarConstructor();
    }

    private void vaciarZona() {

        if (ctResuelto) {
            return;
        }

        for (int i = atomos.size - 1; i >= 0; i--) {
            if (atomos.get(i).enZona) {
                eliminarAtomo(atomos.get(i));
            }
        }

        recalcularLayout();
        actualizarConstructor();
    }

    /** Coloca la respuesta correcta en la zona (después del tercer error). */
    private void colocarSolucion() {

        for (int i = atomos.size - 1; i >= 0; i--) {
            if (atomos.get(i).enZona) {
                eliminarAtomo(atomos.get(i));
            }
        }

        for (int i = 0; i < ctDesafio.getSubMetal(); i++) {
            AtomoVis a = crearAtomo(true);
            a.enZona = true;
            a.tx = a.x;
            a.tz = a.z;
        }

        for (int i = 0; i < ctDesafio.getSubNoMetal(); i++) {
            AtomoVis a = crearAtomo(false);
            a.enZona = true;
            a.tx = a.x;
            a.tz = a.z;
        }

        recalcularLayout();
    }

    // ---------- animación de átomos, electrones y enlaces ----------

    private void posicionSlot(int s, int b, Vector3 salida) {

        AtomoVis at = zonaN.get(s / b);

        float angulo = tiempo * 1.5f + (s % b) * MathUtils.PI2 / b + (s / b);
        float r = at.radio + 0.10f;

        salida.set(at.x + MathUtils.cos(angulo) * r, at.y, at.z + MathUtils.sin(angulo) * r);
    }

    private void actualizarConstructor3D(float delta) {

        if (estacionMetal == null || ctDesafio == null) {
            return;
        }

        sacudida = Math.max(0f, sacudida - delta * 1.5f);

        float temblor = MathUtils.sin(tiempo * 45f) * 0.05f * sacudida;

        // Pedestales: los átomos "flotan" un poco.
        AtomoVis[] estaciones = {estacionMetal, estacionNoMetal};

        for (AtomoVis e : estaciones) {

            e.y = MESA_ARRIBA + PEDESTAL_ALTO + e.radio + MathUtils.sin(tiempo * 2f) * 0.03f;

            float d = e.radio * 2f;

            e.inst.transform.setToTranslation(e.x, e.y, e.z).scale(d, d, d);

            colorear(e.inst, e.metal ? colorM : colorN);
        }

        // Átomos.
        for (int i = 0; i < atomos.size; i++) {

            AtomoVis a = atomos.get(i);

            a.aparicion = Math.min(1f, a.aparicion + delta * 4f);

            float yBase = MESA_ARRIBA + a.radio;

            if (a.arrastrando) {
                a.y += (yBase + 0.45f - a.y) * Math.min(1f, delta * 12f);
            } else if (a.enZona) {
                float k = Math.min(1f, delta * 8f);

                a.x += (a.tx - a.x) * k;
                a.z += (a.tz - a.z) * k;
                a.y += (yBase - a.y) * k;
            }

            float esc = a.radio * 2f
                * Interpolation.pow2Out.apply(a.aparicion)
                * (1f + 0.04f * brilloEquilibrio * MathUtils.sin(tiempo * 6f));

            a.inst.transform
                .setToTranslation(a.x + (a.enZona ? temblor : 0f), a.y, a.z)
                .scale(esc, esc, esc);
        }

        // Electrones y huecos.
        boolean ver = mostrarElectrones();

        int m = zonaM.size;
        int n = zonaN.size;

        int a = ctDesafio.getValenciaMetal();
        int b = ctDesafio.getValenciaNoMetal();

        int cantE = (ver && m > 0) ? Math.min(MAX_ELECTRONES, m * a) : 0;
        int cantS = (ver && m > 0 && n > 0) ? Math.min(MAX_HUECOS, n * b) : 0;

        for (int k = 0; k < cantE; k++) {

            AtomoVis dueno = zonaM.get(k / a);

            boolean lleno = k < cantS;

            if (lleno) {
                posicionSlot(k, b, tmpA);
            } else {
                float ang = tiempo * 2f + (k % a) * MathUtils.PI2 / a;
                float r = dueno.radio + 0.12f;

                tmpA.set(dueno.x + MathUtils.cos(ang) * r, dueno.y, dueno.z + MathUtils.sin(ang) * r);
            }

            // Un electrón nuevo sale del átomo dueño.
            if (k >= electronesActivos) {
                elecX[k] = dueno.x;
                elecY[k] = dueno.y;
                elecZ[k] = dueno.z;
            }

            float s = Math.min(1f, delta * 6f);

            elecX[k] += (tmpA.x - elecX[k]) * s;
            elecY[k] += (tmpA.y - elecY[k]) * s;
            elecZ[k] += (tmpA.z - elecZ[k]) * s;

            float esc = lleno ? 1f : 1.1f + 0.3f * MathUtils.sin(tiempo * 8f);

            electrones[k].transform
                .setToTranslation(elecX[k], elecY[k], elecZ[k])
                .scale(esc, esc, esc);

            colorear(electrones[k], lleno ? COLOR_ELEC_OK : COLOR_ELEC_SOBRA);
        }

        electronesActivos = cantE;

        huecosActivos = Math.max(0, cantS - cantE);

        for (int g = 0; g < huecosActivos; g++) {

            posicionSlot(cantE + g, b, tmpA);

            float esc = 1f + 0.2f * MathUtils.sin(tiempo * 5f + g);

            huecos[g].transform.setToTranslation(tmpA.x, tmpA.y, tmpA.z).scale(esc, esc, esc);
        }

        // Equilibrio: todos los electrones tienen lugar y no quedan huecos.
        boolean equilibrado = ver && m > 0 && n > 0 && m * a == n * b;

        // Un "ding" la primera vez que se equilibra.
        if (equilibrado && !eqPrevio && !ctResuelto) {
            reproducir(sndEquilibrio);
            decir("¡Mira cómo se enlazan! ¿Ya puedes comprobar?");
        }

        eqPrevio = equilibrado;

        brilloEquilibrio += ((equilibrado ? 1f : 0f) - brilloEquilibrio) * Math.min(1f, delta * 4f);

        // Enlaces entre átomos vecinos de la misma fila.
        int nb = 0;

        if (brilloEquilibrio > 0.02f) {

            for (int i = 0; i + 1 < ordenZona.size && nb < enlaces.length; i++) {

                if (i / perFila != (i + 1) / perFila) continue;

                AtomoVis p = ordenZona.get(i);
                AtomoVis q = ordenZona.get(i + 1);

                float largo = Math.max(0.05f, Math.abs(q.x - p.x));
                float grosor = 0.14f * brilloEquilibrio;

                enlaces[nb].transform
                    .setToTranslation((p.x + q.x) / 2f, (p.y + q.y) / 2f, (p.z + q.z) / 2f)
                    .rotate(Vector3.Z, 90f)
                    .scale(grosor, largo, grosor);

                nb++;
            }
        }

        enlacesActivos = nb;

        colorZona.set(0.2f, 0.8f, 0.5f, 1f).lerp(0.5f, 1f, 0.6f, 1f, brilloEquilibrio);
        colorear(zonaInstancia, colorZona);

        // Confeti de celebración.
        for (int i = 0; i < MAX_CONFETI; i++) {

            if (confVida[i] <= 0f) continue;

            confVida[i] -= delta;
            confVY[i] -= 9f * delta;

            confX[i] += confVX[i] * delta;
            confY[i] += confVY[i] * delta;
            confZ[i] += confVZ[i] * delta;

            if (confY[i] < MESA_ARRIBA + 0.07f) {
                confY[i] = MESA_ARRIBA + 0.07f;
                confVY[i] *= -0.35f;
                confVX[i] *= 0.8f;
                confVZ[i] *= 0.8f;
            }

            float esc = Math.max(0.001f, Math.min(1f, confVida[i]));

            confeti[i].transform.setToTranslation(confX[i], confY[i], confZ[i]).scale(esc, esc, esc);
        }

        // Lista de lo que se dibuja.
        listaConstructor.clear();

        listaConstructor.add(mesaInstancia);
        listaConstructor.add(zonaInstancia);
        listaConstructor.add(pedestalM);
        listaConstructor.add(pedestalN);
        listaConstructor.add(estacionMetal.inst);
        listaConstructor.add(estacionNoMetal.inst);

        for (int i = 0; i < atomos.size; i++) listaConstructor.add(atomos.get(i).inst);
        for (int i = 0; i < electronesActivos; i++) listaConstructor.add(electrones[i]);
        for (int i = 0; i < huecosActivos; i++) listaConstructor.add(huecos[i]);
        for (int i = 0; i < enlacesActivos; i++) listaConstructor.add(enlaces[i]);
        for (int i = 0; i < MAX_CONFETI; i++) if (confVida[i] > 0f) listaConstructor.add(confeti[i]);
    }

    /** Pone las etiquetas (símbolos) encima de cada átomo 3D. */
    private void posicionarEtiquetas3D() {

        if (pantallaActual != Pantalla.CONSTRUCTOR || capaEtiquetas == null) {
            return;
        }

        float mundoAncho = stage.getViewport().getWorldWidth();
        float mundoAlto = stage.getViewport().getWorldHeight();

        etiquetar(estacionMetal, mundoAncho, mundoAlto);
        etiquetar(estacionNoMetal, mundoAncho, mundoAlto);

        for (int i = 0; i < atomos.size; i++) {
            etiquetar(atomos.get(i), mundoAncho, mundoAlto);
        }
    }

    private void etiquetar(AtomoVis a, float mundoAncho, float mundoAlto) {

        if (a == null || a.etiqueta == null) return;

        tmpA.set(a.x, a.y, a.z);

        camera3D.project(tmpA, vistaX, vistaY, vistaW, vistaH);

        a.etiqueta.setPosition(
            tmpA.x * mundoAncho / backW - a.etiqueta.getWidth() / 2f,
            tmpA.y * mundoAlto / backH - a.etiqueta.getHeight() / 2f
        );
    }

    // ---------- textos y comprobación ----------

    private String formulaConstructor() {

        if (ctSubMetal == 0 || ctSubNoMetal == 0) {
            return "?";
        }

        return ctDesafio.getMetal().getSimbolo()
            + (ctSubMetal > 1 ? String.valueOf(ctSubMetal) : "")
            + ctDesafio.getNoMetal().getSimbolo()
            + (ctSubNoMetal > 1 ? String.valueOf(ctSubNoMetal) : "");
    }

    private String textoElectrones() {

        if (!mostrarElectrones()) {
            return "Construye el compuesto con los átomos que creas necesarios.";
        }

        if (ctSubMetal == 0 || ctSubNoMetal == 0) {
            return "Arrastra átomos de los dos elementos a la zona verde.";
        }

        int e = ctSubMetal * ctDesafio.getValenciaMetal();
        int h = ctSubNoMetal * ctDesafio.getValenciaNoMetal();

        if (e > h) {
            return "Sobran " + (e - h) + " electrones (rojos). ¡Necesitan un hueco!";
        }

        if (e < h) {
            return "Faltan " + (h - e) + " electrones: hay huecos rojos vacíos.";
        }

        return "¡Todos los electrones tienen lugar! Las cargas están iguales.";
    }

    /** Actualiza los textos sin reconstruir la pantalla (así no se pierde el scroll). */
    private void actualizarConstructor() {

        if (ctDesafio == null || ctLabFormula == null) {
            return;
        }

        ctSubMetal = contar(true);
        ctSubNoMetal = contar(false);

        Elemento m = ctDesafio.getMetal();
        Elemento n = ctDesafio.getNoMetal();

        if (ctModoNombre) {

            ctLabEnunciado.setText(
                "Construye: " + ctDesafio.getNombre()
                    + "\nUsa " + m.getSimbolo() + " (" + m.getNombre() + ") y "
                    + n.getSimbolo() + " (" + n.getNombre() + ")."
            );

            ponerTexto(estacionMetal.etiqueta, m.getSimbolo());
            ponerTexto(estacionNoMetal.etiqueta, n.getSimbolo());

        } else {

            ctLabEnunciado.setText(
                "Une " + m.getNombre() + " con " + n.getNombre() + ". "
                    + m.getSimbolo() + " da " + ctDesafio.getValenciaMetal()
                    + " electrones y cada " + n.getSimbolo() + " recibe "
                    + ctDesafio.getValenciaNoMetal() + ". ¡Que no sobre ni falte ninguno!"
            );

            ponerTexto(estacionMetal.etiqueta,
                m.getSimbolo() + " +" + ctDesafio.getValenciaMetal());
            ponerTexto(estacionNoMetal.etiqueta,
                n.getSimbolo() + " -" + ctDesafio.getValenciaNoMetal());
        }

        ctLabCargas.setText(textoElectrones());

        ctLabFormula.setText(bonita("Tu fórmula: " + formulaConstructor()));
        ctLabMensaje.setText(bonita(ctMensaje));

        ctLabEstadisticas.setText(
            "Racha: " + ctRacha + "   Mejor: " + ctMejorRacha + "   Aciertos: " + ctAciertos
        );

        for (int i = 1; i <= DesafioFormula.NIVELES; i++) {

            boolean abierto = i <= nivelDesbloqueado;

            ctBtnNivel[i].setText(!abierto ? "?" : (i == ctNivel ? "[" + i + "]" : String.valueOf(i)));
            ctBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == ctNivel ? 1f : 0.75f);
        }

        String progreso;

        if (ctNivel < DesafioFormula.NIVELES) {
            progreso = "Aciertos: " + Math.min(aciertosNivel[ctNivel], ACIERTOS_PARA_SUBIR)
                + " / " + ACIERTOS_PARA_SUBIR
                + (ctNivel < nivelDesbloqueado ? "  (superado)" : "");
        } else {
            progreso = "Aciertos: " + aciertosNivel[ctNivel];
        }

        ctLabNivel.setText(bonita("NIVEL " + ctNivel + ": " + NOMBRES_NIVEL[ctNivel] + "\n" + progreso));

        ctBtnModo.setText(ctModoNombre
            ? "MODO: NOMBRES (toca para cambiar)"
            : "MODO: CARGAS (toca para cambiar)");

        ctBtnMasM.setText("+ " + m.getSimbolo());
        ctBtnMenosM.setText("- " + m.getSimbolo());
        ctBtnMasN.setText("+ " + n.getSimbolo());
        ctBtnMenosN.setText("- " + n.getSimbolo());

        ctBtnSiguiente.setVisible(ctResuelto);

        ctBtnComprobar.setDisabled(ctResuelto);
        ctBtnComprobar.getColor().a = ctResuelto ? 0.5f : 1f;
    }

    private void comprobarConstructor() {

        if (ctResuelto) {
            return;
        }

        ctSubMetal = contar(true);
        ctSubNoMetal = contar(false);

        if (ctSubMetal == 0 || ctSubNoMetal == 0) {
            ctMensaje = "Arrastra átomos de los dos elementos a la zona verde.";
            actualizarConstructor();
            return;
        }

        ctIntentos++;

        DesafioFormula.Resultado r =
            ctDesafio.evaluar(ctSubMetal, ctSubNoMetal, ctIntentos);

        if (r.correcto) {

            // Más XP si se acierta sin ayuda.
            int xp = ctIntentos == 1 ? 5 : (ctIntentos == 2 ? 3 : 1);

            ctRacha = ctIntentos == 1 ? ctRacha + 1 : 0;
            ctMejorRacha = Math.max(ctMejorRacha, ctRacha);
            ctAciertos++;
            aciertosNivel[ctNivel]++;
            ctResuelto = true;

            boolean subioJugador = ganarXp(xp);

            ctMensaje = r.mensaje + "  (+" + xp + " XP)";

            if (ctNivel == nivelDesbloqueado && ctNivel < DesafioFormula.NIVELES
                && aciertosNivel[ctNivel] >= ACIERTOS_PARA_SUBIR) {

                nivelDesbloqueado++;
                ctMensaje += "  ¡NIVEL " + nivelDesbloqueado + " DESBLOQUEADO!";
                reproducir(sndNivel);

            } else if (subioJugador) {
                ctMensaje += "  ¡Subiste al nivel " + nivelJugador() + " de científico!";
            } else {
                reproducir(sndOk);
            }

            lanzarConfeti();
            guardarProgreso();

            if (ctIntentos == 1) {
                decir(ctRacha >= 3
                    ? "¡Racha de " + ctRacha + "! Eres un gran científico."
                    : "¡Perfecto, sin pistas! Así se hace.");
            } else {
                decir("¡Bien! La próxima intenta sin ayuda.");
            }

            revisarLogros();

        } else {

            ctRacha = 0;
            ctMensaje = r.mensaje;
            sacudida = 1f;
            reproducir(sndError);

            if (ctIntentos == 1) {
                decir("¡Casi! Mira los electrones rojos y los huecos vacíos.");
            } else if (ctIntentos == 2) {
                decir("Recuerda: los electrones del metal deben tener un hueco en los no metales.");
            } else {
                decir("No te preocupes, así se aprende. Mira la solución y prueba con otro.");
            }

            if (r.solucionMostrada) {
                // Se colocan en la zona los átomos de la respuesta correcta.
                colocarSolucion();
                ctResuelto = true;
            }
        }

        actualizarConstructor();
    }

    // ---------- pantalla ----------

    private void construirConstructor() {

        stage.clear();

        float anchoMundo = stage.getViewport().getWorldWidth();
        float altoMundo = stage.getViewport().getWorldHeight();

        // Pantalla ancha: panel a la derecha. Pantalla alta: panel abajo.
        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            reservaDerecha = panelAncho + 16f;
            reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.52f;
            reservaDerecha = 0f;
            reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        // Capa de etiquetas (símbolos sobre los átomos). No recibe toques.
        capaEtiquetas = new Group();
        capaEtiquetas.setTouchable(Touchable.disabled);

        stage.addActor(capaEtiquetas);

        if (estacionMetal.etiqueta == null) {
            estacionMetal.etiqueta = nuevaEtiqueta();
            estacionNoMetal.etiqueta = nuevaEtiqueta();
        }

        capaEtiquetas.addActor(estacionMetal.etiqueta);
        capaEtiquetas.addActor(estacionNoMetal.etiqueta);

        if (ctDesafio == null) {
            nuevoDesafio();
        }

        if (ultimaPantallaDr != Pantalla.CONSTRUCTOR) {
            ultimaPantallaDr = Pantalla.CONSTRUCTOR;
            decir(consejoNivel());
        }

        for (int i = 0; i < atomos.size; i++) {
            capaEtiquetas.addActor(atomos.get(i).etiqueta);
        }

        Table tarjeta = crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(crearLabel("CONSTRUCTOR MOLECULAR 3D", "titulo", 1.4f))
            .padBottom(8f).row();

        tarjeta.add(crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(crearParrafo(
                "¿CÓMO SE JUEGA?\n"
                    + "1. Arrastra átomos de los pedestales a la zona verde (o usa los botones + y -).\n"
                    + "2. Los electrones del metal buscan un hueco en los no metales. ¡Todos deben tener lugar!\n"
                    + "3. Pulsa COMPROBAR.",
                "detalle"))
            .width(interior).padBottom(10f).row();

        ctLabNivel = crearParrafo("", "titulo");

        tarjeta.add(ctLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 18f) / 4f;

        for (int i = 1; i <= DesafioFormula.NIVELES; i++) {

            final int nivel = i;

            ctBtnNivel[i] = crearBoton(String.valueOf(i), "jugar");

            ctBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > nivelDesbloqueado || nivel == ctNivel) {
                        return;
                    }

                    ctNivel = nivel;

                    nuevoDesafio();
                    guardarProgreso();
                    actualizarConstructor();
                }
            });

            filaNivel.add(ctBtnNivel[i])
                .width(anchoNivel)
                .height(40f)
                .padRight(i < DesafioFormula.NIVELES ? 6f : 0f);
        }

        tarjeta.add(filaNivel).width(interior).padBottom(10f).row();

        ctBtnModo = crearBoton("", "volver");

        ctBtnModo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ctModoNombre = !ctModoNombre;
                nuevoDesafio();
                actualizarConstructor();
            }
        });

        tarjeta.add(ctBtnModo).width(interior).height(40f).padBottom(10f).row();

        ctLabEnunciado = crearParrafo("", "texto");

        tarjeta.add(ctLabEnunciado).width(interior).padBottom(8f).row();

        ctLabCargas = crearParrafo("", "titulo");

        tarjeta.add(ctLabCargas).width(interior).padBottom(10f).row();

        // Botones + y - de cada elemento.
        ctBtnMasM = crearBoton("", "aprender");
        ctBtnMenosM = crearBoton("", "retos");
        ctBtnMasN = crearBoton("", "aprender");
        ctBtnMenosN = crearBoton("", "retos");

        ctBtnMasM.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { agregarAtomoBoton(true); }
        });

        ctBtnMenosM.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { quitarAtomoBoton(true); }
        });

        ctBtnMasN.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { agregarAtomoBoton(false); }
        });

        ctBtnMenosN.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { quitarAtomoBoton(false); }
        });

        float mitad = interior / 2f - 4f;

        Table botones = new Table();

        botones.add(ctBtnMasM).width(mitad).height(42f).padRight(8f).padBottom(6f);
        botones.add(ctBtnMenosM).width(mitad).height(42f).padBottom(6f).row();
        botones.add(ctBtnMasN).width(mitad).height(42f).padRight(8f);
        botones.add(ctBtnMenosN).width(mitad).height(42f);

        tarjeta.add(botones).width(interior).padBottom(10f).row();

        ctLabFormula = crearLabel("", "titulo", 1.3f);

        tarjeta.add(ctLabFormula).padBottom(10f).row();

        ctBtnComprobar = crearBoton("COMPROBAR", "jugar");

        ctBtnComprobar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                comprobarConstructor();
            }
        });

        tarjeta.add(ctBtnComprobar).width(interior).height(52f).padBottom(8f).row();

        TextButton vaciar = crearBoton("VACIAR LA ZONA", "volver");

        vaciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                vaciarZona();
            }
        });

        tarjeta.add(vaciar).width(interior).height(40f).padBottom(10f).row();

        ctLabMensaje = crearParrafo("", "detalle");

        tarjeta.add(ctLabMensaje).width(interior).padBottom(10f).row();

        ctBtnSiguiente = crearBoton("SIGUIENTE DESAFÍO", "aprender");

        ctBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevoDesafio();
                actualizarConstructor();
            }
        });

        tarjeta.add(ctBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        ctLabEstadisticas = crearLabel("", "detalle", 0.9f);

        tarjeta.add(ctLabEstadisticas).padBottom(10f).row();

        TextButton volver = crearBoton("VOLVER A APRENDER", "volver");

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                irA(Pantalla.APRENDER);
            }
        });

        tarjeta.add(volver).width(interior).height(46f).row();

        // Panel con scroll (por si la pantalla es pequeña).
        ScrollPane scroll = new ScrollPane(tarjeta, new ScrollPane.ScrollPaneStyle());

        scroll.setScrollingDisabled(true, false);
        scroll.setOverscroll(false, false);
        scroll.setFadeScrollBars(true);

        Table raiz = new Table();

        raiz.setFillParent(true);

        if (horizontal) {
            raiz.right();
        } else {
            raiz.bottom();
        }

        raiz.add(scroll).width(panelAncho).height(panelAlto).pad(8f);

        stage.addActor(raiz);

        stage.setScrollFocus(scroll);

        recalcularLayout();
        actualizarConstructor();
    }

    // =====================================================
    // CÓMO SE JUEGA (AYUDA)
    // =====================================================

    private void construirAyuda() {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        float ancho = Math.min(540f, stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = crearTarjeta();

        tarjeta.add(crearLabel("CÓMO SE JUEGA", "titulo", 1.8f))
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
            "1. Elige un metal con el botón central (la flecha < retrocede).",
            "2. Elige un no metal de la misma forma.",
            "3. Toca CARGA DEL METAL para cambiar la carga.",
            "4. Pulsa MEZCLAR EN 3D y mira la reacción.",
            "5. Lee el resultado y la explicación. Usa VER COMPUESTO o REINICIAR.",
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

        agregarVolver(tarjeta, interior, 58f);

        colocarCentrado(tarjeta, ancho);
    }

    /** Un bloque de la ayuda: título cian y varias líneas de texto alineadas a la izquierda. */
    private void agregarSeccionAyuda(Table tarjeta, float interior, String titulo, String... lineas) {

        tarjeta.add(crearLabel(titulo, "titulo", 1.1f))
            .left()
            .padTop(6f)
            .padBottom(6f)
            .row();

        for (String linea : lineas) {

            Label texto = new Label(linea, skin, "texto");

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

    // =====================================================
    // PANTALLAS SECUNDARIAS (RETOS)
    // =====================================================

    private void construirSecundaria(String titulo, String intro, String[] items) {

        stage.clear();

        reservaDerecha = 0f;
        reservaAbajo = 0f;

        float ancho = Math.min(540f, stage.getViewport().getWorldWidth() - 32f);
        float interior = ancho - 44f;

        Table tarjeta = crearTarjeta();

        tarjeta.add(crearLabel(titulo, "titulo", 1.8f))
            .padBottom(14f)
            .row();

        tarjeta.add(crearParrafo(intro, "detalle"))
            .width(interior)
            .padBottom(18f)
            .row();

        tarjeta.add(crearLista(items, interior))
            .width(interior)
            .padBottom(14f)
            .row();

        agregarVolver(tarjeta, interior, 58f);

        colocarCentrado(tarjeta, ancho);
    }

    // =====================================================
    // DIBUJAR
    // =====================================================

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

        vistaX = vx;
        vistaY = vy;
        vistaW = vw;
        vistaH = vh;
        backW = anchoPx;
        backH = altoPx;

        animarEscenario3D(delta);

        Gdx.gl.glClearColor(AZUL_FONDO.r, AZUL_FONDO.g, AZUL_FONDO.b, 1f);

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        Gdx.gl.glViewport(vx, vy, vw, vh);

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

        modelBatch.begin(camera3D);

        if (pantallaActual == Pantalla.CONSTRUCTOR) {
            modelBatch.render(listaConstructor, environment);
        } else if (pantallaActual == Pantalla.BALANCEO) {
            modelBatch.render(listaBalanceo, environment);
        } else {
            modelBatch.render(instances, environment);

            // Efectos de la reacción (solo mientras están activos).
            if (envFlujo > 0.03f) {
                modelBatch.render(corriente, environment);

                for (ModelInstance gota : gotas) {
                    modelBatch.render(gota, environment);
                }
            }

            if (efervescencia > 0.03f) {
                modelBatch.render(burbujasMatraz, environment);
            }

        }

        modelBatch.end();

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);

        // Restaura el viewport completo para la interfaz.
        stage.getViewport().apply();

        posicionarEtiquetas3D();

        stage.act(delta);
        stage.draw();
    }

    // =====================================================
    // REDIMENSIONAR
    // =====================================================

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

    // =====================================================
    // LIBERAR RECURSOS
    // =====================================================

    @Override
    public void pause() {
        guardarProgreso();
    }

    @Override
    public void dispose() {

        guardarProgreso();

        Sound[] sonidos = {sndClic, sndSoltar, sndOk, sndError, sndEquilibrio, sndNivel};

        for (Sound sonido : sonidos) {
            if (sonido != null) {
                sonido.dispose();
            }
        }

        if (modelBatch != null) {
            modelBatch.dispose();
        }

        for (Model modelo : modelos) {
            modelo.dispose();
        }

        modelos.clear();

        if (stage != null) {
            stage.dispose();
        }

        // Libera también las texturas y la fuente añadidas al skin.
        if (skin != null) {
            skin.dispose();
        }
    }
}
