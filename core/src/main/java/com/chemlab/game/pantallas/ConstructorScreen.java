package com.chemlab.game.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.modelo.AtomoVis;
import com.chemlab.game.pantallas.BalanceoScreen;
import com.chemlab.game.quimica.DesafioFormula;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.ui.Confeti;

import static com.chemlab.game.ChemLabGame.*;

/** Capítulo 2: constructor molecular en 3D. */
public class ConstructorScreen {

    private final ChemLabGame juego;

    public ConstructorScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    private static final int ACIERTOS_PARA_SUBIR = 4;

    private static final String[] NOMBRES_NIVEL = {
        "",
        "Cargas 1 y 1 (ej. NaCl)",
        "Cargas de 1 y 2 (ej. MgCl2)",
        "Con una carga de 3 (ej. Al2O3)",
        "Simplificar y hierro (ej. MgO, Fe2O3)"
    };

    private static final int MAX_POR_TIPO = 6;

    private static final int MAX_TOTAL = 9;

    private static final int MAX_ELECTRONES = 24;

    private static final int MAX_HUECOS = 18;

    public static final float MESA_ARRIBA = 0.2f;

    public static final float ZONA_CX = 0f;

    public static final float ZONA_CZ = 0.3f;

    private static final float ZONA_MEDIO_X = 2.5f;

    private static final float ZONA_MEDIO_Z = 1.1f;

    private static final float ESTACION_M_X = -3.3f;

    private static final float ESTACION_N_X = 3.3f;

    private static final float PEDESTAL_ALTO = 0.3f;

    private static final float RADIO_METAL = 0.40f;

    private static final float RADIO_NOMETAL = 0.50f;

    private static final Color COLOR_ELEC_OK = new Color(1f, 0.85f, 0.20f, 1f);

    private static final Color COLOR_ELEC_SOBRA = new Color(1f, 0.30f, 0.12f, 1f);

    public int ctNivel = 1;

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

    public final Array<ModelInstance> listaConstructor = new Array<>();

    private float brilloEquilibrio = 0f;

    private float sacudida = 0f;

    private boolean eqPrevio = false;

    private final Color colorM = new Color(Color.WHITE);

    private final Color colorN = new Color(Color.WHITE);

    private final Color colorZona = new Color(0.2f, 0.8f, 0.5f, 1f);

    private Group capaEtiquetas;

    // Zona de la pantalla donde se dibuja el 3D (para convertir toques en rayos)
    public int vistaX, vistaY, vistaW, vistaH, backW = 1, backH = 1;

    private final Ray rayo = new Ray();

    private final Vector3 tmpA = new Vector3();

    private final Vector3 tmpB = new Vector3();

    // Estado del desafío
    public DesafioFormula ctDesafio;

    private int ctSubMetal = 0;

    private int ctSubNoMetal = 0;

    private int ctIntentos = 0;

    public int ctRacha = 0;

    public boolean ctResuelto = false;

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

    public void crearModelosConstructor(ModelBuilder builder, long attr) {

        modeloAtomo = juego.escenario3D.registrar(
            builder.createSphere(1f, 1f, 1f, 28, 28,
                juego.escenario3D.crearMaterial(Color.WHITE, 1f, 50f), attr));

        Model modeloElectron = juego.escenario3D.registrar(
            builder.createSphere(0.18f, 0.18f, 0.18f, 10, 10,
                juego.escenario3D.crearMaterial(Color.WHITE, 1f, 90f), attr));

        Model modeloHueco = juego.escenario3D.registrar(
            builder.createSphere(0.24f, 0.24f, 0.24f, 10, 10,
                juego.escenario3D.crearMaterial(new Color(1f, 0.30f, 0.30f, 1f), 0.45f, 40f), attr));

        Model modeloZona = juego.escenario3D.registrar(
            builder.createBox(2f * ZONA_MEDIO_X, 0.02f, 2f * ZONA_MEDIO_Z,
                juego.escenario3D.crearMaterial(new Color(0.2f, 0.8f, 0.5f, 1f), 0.30f, 10f), attr));

        Model modeloPedestal = juego.escenario3D.registrar(
            builder.createCylinder(1.2f, PEDESTAL_ALTO, 1.2f, 24,
                juego.escenario3D.crearMaterial(new Color(0.12f, 0.28f, 0.45f, 1f), 1f, 40f), attr));

        Model modeloEnlace = juego.escenario3D.registrar(
            builder.createCylinder(1f, 1f, 1f, 12,
                juego.escenario3D.crearMaterial(new Color(0.4f, 1f, 0.6f, 1f), 1f, 60f), attr));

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

        Model modeloConfeti = juego.escenario3D.registrar(
            builder.createSphere(0.14f, 0.14f, 0.14f, 8, 8,
                juego.escenario3D.crearMaterial(Color.WHITE, 1f, 60f), attr));

        for (int i = 0; i < Confeti.MAX_CONFETI; i++) {
            juego.efectoConfeti.confeti[i] = new ModelInstance(modeloConfeti);
        }

        // Balanceo: átomos de baja resolución (hay muchos) y la flecha central.
        Model modeloAtomoBajo = juego.escenario3D.registrar(
            builder.createSphere(1f, 1f, 1f, 12, 12,
                juego.escenario3D.crearMaterial(Color.WHITE, 1f, 50f), attr));

        for (int i = 0; i < BalanceoScreen.BAL_MAX_ATOMOS; i++) {
            juego.balanceoScreen.balAtomos[i] = new ModelInstance(modeloAtomoBajo);
        }

        Model flechaCuerpo = juego.escenario3D.registrar(
            builder.createBox(1.0f, 0.12f, 0.28f,
                juego.escenario3D.crearMaterial(new Color(0.10f, 0.85f, 1f, 1f), 1f, 60f), attr));

        Model flechaPunta = juego.escenario3D.registrar(
            builder.createCone(0.55f, 0.6f, 0.55f, 16,
                juego.escenario3D.crearMaterial(new Color(0.10f, 0.85f, 1f, 1f), 1f, 60f), attr));

        juego.balFlecha1 = new ModelInstance(flechaCuerpo);
        juego.balFlecha1.transform.setToTranslation(-0.1f, MESA_ARRIBA + 0.08f, ZONA_CZ);

        juego.balFlecha2 = new ModelInstance(flechaPunta);
        juego.balFlecha2.transform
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

        colorM.set(juego.laboratorioScreen.colorElemento(ctDesafio.getMetal()));
        colorN.set(juego.laboratorioScreen.colorElemento(ctDesafio.getNoMetal()));

        juego.drChem.decir(juego.drChem.consejoNivel());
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

        Label l = juego.componentesUI.crearLabel("", "texto", 1.6f);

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

        juego.escenario3D.colorear(a.inst, metal ? colorM : colorN);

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

        tmpA.set(nx, ny, -1f).prj(juego.camera3D.invProjectionView);
        tmpB.set(nx, ny, 1f).prj(juego.camera3D.invProjectionView);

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

    public boolean constructorToque(int sx, int sy, int pointer) {

        if (juego.pantallaActual != Pantalla.CONSTRUCTOR || ctResuelto || ctDesafio == null
            || juego.exploradorScreen.fichaAbierta() || atomoArrastrado != null) {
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

    public boolean constructorArrastre(int sx, int sy, int pointer) {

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

        tmpA.set(nx, ny, -1f).prj(juego.camera3D.invProjectionView);
        tmpB.set(nx, ny, 1f).prj(juego.camera3D.invProjectionView);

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

    public boolean constructorSoltar(int pointer) {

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
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndSoltar);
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

        juego.sonidosJuego.reproducir(juego.sonidosJuego.sndSoltar);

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

        float angulo = juego.tiempo * 1.5f + (s % b) * MathUtils.PI2 / b + (s / b);
        float r = at.radio + 0.10f;

        salida.set(at.x + MathUtils.cos(angulo) * r, at.y, at.z + MathUtils.sin(angulo) * r);
    }

    public void actualizarConstructor3D(float delta) {

        if (estacionMetal == null || ctDesafio == null) {
            return;
        }

        sacudida = Math.max(0f, sacudida - delta * 1.5f);

        float temblor = MathUtils.sin(juego.tiempo * 45f) * 0.05f * sacudida;

        // Pedestales: los átomos "flotan" un poco.
        AtomoVis[] estaciones = {estacionMetal, estacionNoMetal};

        for (AtomoVis e : estaciones) {

            e.y = MESA_ARRIBA + PEDESTAL_ALTO + e.radio + MathUtils.sin(juego.tiempo * 2f) * 0.03f;

            float d = e.radio * 2f;

            e.inst.transform.setToTranslation(e.x, e.y, e.z).scale(d, d, d);

            juego.escenario3D.colorear(e.inst, e.metal ? colorM : colorN);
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
                * (1f + 0.04f * brilloEquilibrio * MathUtils.sin(juego.tiempo * 6f));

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
                float ang = juego.tiempo * 2f + (k % a) * MathUtils.PI2 / a;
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

            float esc = lleno ? 1f : 1.1f + 0.3f * MathUtils.sin(juego.tiempo * 8f);

            electrones[k].transform
                .setToTranslation(elecX[k], elecY[k], elecZ[k])
                .scale(esc, esc, esc);

            juego.escenario3D.colorear(electrones[k], lleno ? COLOR_ELEC_OK : COLOR_ELEC_SOBRA);
        }

        electronesActivos = cantE;

        huecosActivos = Math.max(0, cantS - cantE);

        for (int g = 0; g < huecosActivos; g++) {

            posicionSlot(cantE + g, b, tmpA);

            float esc = 1f + 0.2f * MathUtils.sin(juego.tiempo * 5f + g);

            huecos[g].transform.setToTranslation(tmpA.x, tmpA.y, tmpA.z).scale(esc, esc, esc);
        }

        // Equilibrio: todos los electrones tienen lugar y no quedan huecos.
        boolean equilibrado = ver && m > 0 && n > 0 && m * a == n * b;

        // Un "ding" la primera vez que se equilibra.
        if (equilibrado && !eqPrevio && !ctResuelto) {
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndEquilibrio);
            juego.drChem.decir("¡Mira cómo se enlazan! ¿Ya puedes comprobar?");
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
        juego.escenario3D.colorear(zonaInstancia, colorZona);

        // Confeti de celebración.
        for (int i = 0; i < Confeti.MAX_CONFETI; i++) {

            if (juego.efectoConfeti.confVida[i] <= 0f) continue;

            juego.efectoConfeti.confVida[i] -= delta;
            juego.efectoConfeti.confVY[i] -= 9f * delta;

            juego.efectoConfeti.confX[i] += juego.efectoConfeti.confVX[i] * delta;
            juego.efectoConfeti.confY[i] += juego.efectoConfeti.confVY[i] * delta;
            juego.efectoConfeti.confZ[i] += juego.efectoConfeti.confVZ[i] * delta;

            if (juego.efectoConfeti.confY[i] < MESA_ARRIBA + 0.07f) {
                juego.efectoConfeti.confY[i] = MESA_ARRIBA + 0.07f;
                juego.efectoConfeti.confVY[i] *= -0.35f;
                juego.efectoConfeti.confVX[i] *= 0.8f;
                juego.efectoConfeti.confVZ[i] *= 0.8f;
            }

            float esc = Math.max(0.001f, Math.min(1f, juego.efectoConfeti.confVida[i]));

            juego.efectoConfeti.confeti[i].transform.setToTranslation(juego.efectoConfeti.confX[i], juego.efectoConfeti.confY[i], juego.efectoConfeti.confZ[i]).scale(esc, esc, esc);
        }

        // Lista de lo que se dibuja.
        listaConstructor.clear();

        listaConstructor.add(juego.mesaInstancia);
        listaConstructor.add(zonaInstancia);
        listaConstructor.add(pedestalM);
        listaConstructor.add(pedestalN);
        listaConstructor.add(estacionMetal.inst);
        listaConstructor.add(estacionNoMetal.inst);

        for (int i = 0; i < atomos.size; i++) listaConstructor.add(atomos.get(i).inst);
        for (int i = 0; i < electronesActivos; i++) listaConstructor.add(electrones[i]);
        for (int i = 0; i < huecosActivos; i++) listaConstructor.add(huecos[i]);
        for (int i = 0; i < enlacesActivos; i++) listaConstructor.add(enlaces[i]);
        for (int i = 0; i < Confeti.MAX_CONFETI; i++) if (juego.efectoConfeti.confVida[i] > 0f) listaConstructor.add(juego.efectoConfeti.confeti[i]);
    }

    /** Pone las etiquetas (símbolos) encima de cada átomo 3D. */
    public void posicionarEtiquetas3D() {

        if (juego.pantallaActual != Pantalla.CONSTRUCTOR || capaEtiquetas == null) {
            return;
        }

        float mundoAncho = juego.stage.getViewport().getWorldWidth();
        float mundoAlto = juego.stage.getViewport().getWorldHeight();

        etiquetar(estacionMetal, mundoAncho, mundoAlto);
        etiquetar(estacionNoMetal, mundoAncho, mundoAlto);

        for (int i = 0; i < atomos.size; i++) {
            etiquetar(atomos.get(i), mundoAncho, mundoAlto);
        }
    }

    private void etiquetar(AtomoVis a, float mundoAncho, float mundoAlto) {

        if (a == null || a.etiqueta == null) return;

        tmpA.set(a.x, a.y, a.z);

        juego.camera3D.project(tmpA, vistaX, vistaY, vistaW, vistaH);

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

        ctLabFormula.setText(juego.bonita("Tu fórmula: " + formulaConstructor()));
        ctLabMensaje.setText(juego.bonita(ctMensaje));

        ctLabEstadisticas.setText(
            "Racha: " + ctRacha + "   Mejor: " + juego.estadoProgreso.ctMejorRacha + "   Aciertos: " + juego.estadoProgreso.ctAciertos
        );

        for (int i = 1; i <= DesafioFormula.NIVELES; i++) {

            boolean abierto = i <= juego.estadoProgreso.nivelDesbloqueado;

            ctBtnNivel[i].setText(!abierto ? "?" : (i == ctNivel ? "[" + i + "]" : String.valueOf(i)));
            ctBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == ctNivel ? 1f : 0.75f);
        }

        String progreso;

        if (ctNivel < DesafioFormula.NIVELES) {
            progreso = "Aciertos: " + Math.min(juego.estadoProgreso.aciertosNivel[ctNivel], ACIERTOS_PARA_SUBIR)
                + " / " + ACIERTOS_PARA_SUBIR
                + (ctNivel < juego.estadoProgreso.nivelDesbloqueado ? "  (superado)" : "");
        } else {
            progreso = "Aciertos: " + juego.estadoProgreso.aciertosNivel[ctNivel];
        }

        ctLabNivel.setText(juego.bonita("NIVEL " + ctNivel + ": " + NOMBRES_NIVEL[ctNivel] + "\n" + progreso));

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
            juego.estadoProgreso.ctMejorRacha = Math.max(juego.estadoProgreso.ctMejorRacha, ctRacha);
            juego.estadoProgreso.ctAciertos++;
            juego.estadoProgreso.aciertosNivel[ctNivel]++;
            ctResuelto = true;

            boolean subioJugador = juego.estadoProgreso.ganarXp(xp);

            ctMensaje = r.mensaje + "  (+" + xp + " XP)";

            if (ctNivel == juego.estadoProgreso.nivelDesbloqueado && ctNivel < DesafioFormula.NIVELES
                && juego.estadoProgreso.aciertosNivel[ctNivel] >= ACIERTOS_PARA_SUBIR) {

                juego.estadoProgreso.nivelDesbloqueado++;
                ctMensaje += "  ¡NIVEL " + juego.estadoProgreso.nivelDesbloqueado + " DESBLOQUEADO!";
                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);

            } else if (subioJugador) {
                ctMensaje += "  ¡Subiste al nivel " + juego.estadoProgreso.nivelJugador() + " de científico!";
            } else {
                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndOk);
            }

            juego.efectoConfeti.lanzarConfeti();
            juego.estadoProgreso.guardarProgreso();

            if (ctIntentos == 1) {
                juego.drChem.decir(ctRacha >= 3
                    ? "¡Racha de " + ctRacha + "! Eres un gran científico."
                    : "¡Perfecto, sin pistas! Así se hace.");
            } else {
                juego.drChem.decir("¡Bien! La próxima intenta sin ayuda.");
            }

            juego.gestorLogros.revisarLogros();

        } else {

            ctRacha = 0;
            ctMensaje = r.mensaje;
            sacudida = 1f;
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndError);

            if (ctIntentos == 1) {
                juego.drChem.decir("¡Casi! Mira los electrones rojos y los huecos vacíos.");
            } else if (ctIntentos == 2) {
                juego.drChem.decir("Recuerda: los electrones del metal deben tener un hueco en los no metales.");
            } else {
                juego.drChem.decir("No te preocupes, así se aprende. Mira la solución y prueba con otro.");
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
    public void construirConstructor() {

        juego.stage.clear();

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

        // Pantalla ancha: panel a la derecha. Pantalla alta: panel abajo.
        boolean horizontal = anchoMundo > altoMundo * 1.15f;

        float panelAncho;
        float panelAlto;

        if (horizontal) {
            panelAncho = Math.min(400f, anchoMundo * 0.42f);
            panelAlto = altoMundo - 16f;
            juego.reservaDerecha = panelAncho + 16f;
            juego.reservaAbajo = 0f;
        } else {
            panelAncho = anchoMundo - 16f;
            panelAlto = altoMundo * 0.40f;
            juego.reservaDerecha = 0f;
            juego.reservaAbajo = panelAlto + 16f;
        }

        float interior = panelAncho - 32f;

        // Capa de etiquetas (símbolos sobre los átomos). No recibe toques.
        capaEtiquetas = new Group();
        capaEtiquetas.setTouchable(Touchable.disabled);

        juego.stage.addActor(capaEtiquetas);

        if (estacionMetal.etiqueta == null) {
            estacionMetal.etiqueta = nuevaEtiqueta();
            estacionNoMetal.etiqueta = nuevaEtiqueta();
        }

        capaEtiquetas.addActor(estacionMetal.etiqueta);
        capaEtiquetas.addActor(estacionNoMetal.etiqueta);

        if (ctDesafio == null) {
            nuevoDesafio();
        }

        if (juego.ultimaPantallaDr != Pantalla.CONSTRUCTOR) {
            juego.ultimaPantallaDr = Pantalla.CONSTRUCTOR;
            juego.drChem.decir(juego.drChem.consejoNivel());
        }

        for (int i = 0; i < atomos.size; i++) {
            capaEtiquetas.addActor(atomos.get(i).etiqueta);
        }

        Table tarjeta = juego.componentesUI.crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(juego.componentesUI.crearLabel("CONSTRUCTOR MOLECULAR 3D", "titulo", 1.4f))
            .padBottom(8f).row();

        tarjeta.add(juego.drChem.crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(
                "¿CÓMO SE JUEGA?\n"
                    + "1. Arrastra átomos de los pedestales a la zona verde (o usa los botones + y -).\n"
                    + "2. Los electrones del metal buscan un hueco en los no metales. ¡Todos deben tener lugar!\n"
                    + "3. Pulsa COMPROBAR.",
                "detalle"))
            .width(interior).padBottom(10f).row();

        ctLabNivel = juego.componentesUI.crearParrafo("", "titulo");

        tarjeta.add(ctLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 18f) / 4f;

        for (int i = 1; i <= DesafioFormula.NIVELES; i++) {

            final int nivel = i;

            ctBtnNivel[i] = juego.componentesUI.crearBoton(String.valueOf(i), "jugar");

            ctBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > juego.estadoProgreso.nivelDesbloqueado || nivel == ctNivel) {
                        return;
                    }

                    ctNivel = nivel;

                    nuevoDesafio();
                    juego.estadoProgreso.guardarProgreso();
                    actualizarConstructor();
                }
            });

            filaNivel.add(ctBtnNivel[i])
                .width(anchoNivel)
                .height(40f)
                .padRight(i < DesafioFormula.NIVELES ? 6f : 0f);
        }

        tarjeta.add(filaNivel).width(interior).padBottom(10f).row();

        ctBtnModo = juego.componentesUI.crearBoton("", "volver");

        ctBtnModo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                ctModoNombre = !ctModoNombre;
                nuevoDesafio();
                actualizarConstructor();
            }
        });

        tarjeta.add(ctBtnModo).width(interior).height(40f).padBottom(10f).row();

        ctLabEnunciado = juego.componentesUI.crearParrafo("", "texto", 1.05f);

        ctLabCargas = juego.componentesUI.crearParrafo("", "titulo", 1.05f);

        // Botones + y - de cada elemento.
        ctBtnMasM = juego.componentesUI.crearBoton("", "aprender");
        ctBtnMenosM = juego.componentesUI.crearBoton("", "retos");
        ctBtnMasN = juego.componentesUI.crearBoton("", "aprender");
        ctBtnMenosN = juego.componentesUI.crearBoton("", "retos");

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

        ctLabFormula = juego.componentesUI.crearLabel("", "ok", 1.3f);

        ctBtnComprobar = juego.componentesUI.crearBoton("COMPROBAR", "jugar");

        ctBtnComprobar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                comprobarConstructor();
            }
        });

        tarjeta.add(ctBtnComprobar).width(interior).height(52f).padBottom(8f).row();

        TextButton vaciar = juego.componentesUI.crearBoton("VACIAR LA ZONA", "volver");

        vaciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                vaciarZona();
            }
        });

        tarjeta.add(vaciar).width(interior).height(40f).padBottom(10f).row();

        ctLabMensaje = juego.componentesUI.crearParrafo("", "texto", 1.05f);

        ctBtnSiguiente = juego.componentesUI.crearBoton("SIGUIENTE DESAFÍO", "aprender");

        ctBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevoDesafio();
                actualizarConstructor();
            }
        });

        tarjeta.add(ctBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        ctLabEstadisticas = juego.componentesUI.crearLabel("", "detalle", 0.9f);

        tarjeta.add(ctLabEstadisticas).padBottom(10f).row();

        TextButton volver = juego.componentesUI.crearBoton("VOLVER A APRENDER", "volver");

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.APRENDER);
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

        juego.stage.addActor(raiz);

        // La guía del reto (qué formar, electrones, tu fórmula y avisos) va debajo de la escena 3D.
        juego.componentesUI.agregarFranjaInferior("GUÍA DEL RETO",
            new Label[] {ctLabEnunciado, ctLabCargas, ctLabFormula, ctLabMensaje},
            horizontal, panelAncho, panelAlto, 0.30f, 0.22f);

        juego.stage.setScrollFocus(scroll);

        recalcularLayout();
        actualizarConstructor();
    }
}
