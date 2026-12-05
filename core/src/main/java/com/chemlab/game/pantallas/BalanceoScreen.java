package com.chemlab.game.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;
import com.chemlab.game.modelo.Ecuacion;
import com.chemlab.game.modelo.Molecula;
import com.chemlab.game.pantallas.ConstructorScreen;
import com.chemlab.game.quimica.Elemento;
import com.chemlab.game.quimica.MotorQuimico;
import com.chemlab.game.quimica.TablaPeriodica;
import com.chemlab.game.ui.Confeti;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.chemlab.game.ChemLabGame.*;
import static com.chemlab.game.datos.Ecuaciones.ECUACIONES;
import static com.chemlab.game.datos.Ecuaciones.NOMBRES_NIVEL_BAL;

/** Capítulo 3: balanceo de ecuaciones en 3D. */
public class BalanceoScreen {

    private final ChemLabGame juego;

    public BalanceoScreen(ChemLabGame juego) {
        this.juego = juego;
    }

    public static final int BAL_MAX_ATOMOS = 320;

    private static final int BAL_MAX_COEF = 9;

    private static final int ACIERTOS_PARA_SUBIR_BAL = 3;

    // Estado del desafío
    public Ecuacion balEc;

    private int[] balCoef;

    private String[] balElementos;

    private int[][] balCuenta;

    public int balNivel = 1;

    private int balIntentos = 0;

    public int balRacha = 0;

    public boolean balResuelto = false;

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
    public final ModelInstance[] balAtomos = new ModelInstance[BAL_MAX_ATOMOS];

    private final String[] balSim = new String[BAL_MAX_ATOMOS];

    private final float[] balX = new float[BAL_MAX_ATOMOS];

    private final float[] balY = new float[BAL_MAX_ATOMOS];

    private final float[] balZ = new float[BAL_MAX_ATOMOS];

    private final float[] balEsc = new float[BAL_MAX_ATOMOS];

    private final float[] balTX = new float[BAL_MAX_ATOMOS];

    private final float[] balTY = new float[BAL_MAX_ATOMOS];

    private final float[] balTZ = new float[BAL_MAX_ATOMOS];

    private final float[] balTEsc = new float[BAL_MAX_ATOMOS];

    public final Array<ModelInstance> listaBalanceo = new Array<>();

    private final HashMap<String, Molecula> cacheMoleculas = new HashMap<>();

    private final HashMap<String, Color> cacheColorAtomo = new HashMap<>();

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
            c = e != null ? juego.laboratorioScreen.colorElemento(e) : new Color(Color.WHITE);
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

        juego.drChem.decir(consejoBalanceo());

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
                        balTY[usados] = ConstructorScreen.MESA_ARRIBA + (m.radio[a] + m.oy[a]) * esc;
                        balTEsc[usados] = 2f * m.radio[a] * esc;

                        if (!m.simbolos[a].equals(balSim[usados])) {
                            balSim[usados] = m.simbolos[a];
                            juego.escenario3D.colorear(balAtomos[usados], colorAtomoSim(m.simbolos[a]));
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

    public void actualizarBalanceo3D(float delta) {

        if (balEc == null) {
            return;
        }

        brilloBal += ((balEquilibrada() ? 1f : 0f) - brilloBal) * Math.min(1f, delta * 4f);

        float pulso = 1f + 0.05f * brilloBal * MathUtils.sin(juego.tiempo * 6f);

        listaBalanceo.clear();

        listaBalanceo.add(juego.mesaInstancia);
        listaBalanceo.add(juego.balFlecha1);
        listaBalanceo.add(juego.balFlecha2);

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

        juego.efectoConfeti.actualizarConfeti(delta);

        for (int i = 0; i < Confeti.MAX_CONFETI; i++) {
            if (juego.efectoConfeti.confVida[i] > 0f) listaBalanceo.add(juego.efectoConfeti.confeti[i]);
        }
    }

    // ---------- acciones del jugador ----------
    private void cambiarCoef(int i, int paso) {

        if (balResuelto || balEc == null) {
            return;
        }

        balCoef[i] = MathUtils.clamp(balCoef[i] + paso, 1, BAL_MAX_COEF);

        juego.sonidosJuego.reproducir(juego.sonidosJuego.sndSoltar);

        recalcularBalanceo();

        boolean eq = balEquilibrada();

        if (eq && !balEqPrevio) {
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndEquilibrio);
            juego.drChem.decir("¡Los átomos están iguales a los dos lados! ¿Ya puedes comprobar?");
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
            juego.estadoProgreso.balMejorRacha = Math.max(juego.estadoProgreso.balMejorRacha, balRacha);
            juego.estadoProgreso.balAciertos++;
            juego.estadoProgreso.aciertosBal[balNivel]++;
            balResuelto = true;

            boolean subioJugador = juego.estadoProgreso.ganarXp(xp);

            balMensaje = "¡Muy bien! Los átomos de cada elemento son iguales a los dos lados: "
                + ecuacionTexto(balCoef) + ".  (+" + xp + " XP)";

            if (balNivel == juego.estadoProgreso.balNivelDesbloqueado && balNivel < 3
                && juego.estadoProgreso.aciertosBal[balNivel] >= ACIERTOS_PARA_SUBIR_BAL) {

                juego.estadoProgreso.balNivelDesbloqueado++;
                balMensaje += "  ¡NIVEL " + juego.estadoProgreso.balNivelDesbloqueado + " DESBLOQUEADO!";
                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndNivel);

            } else if (subioJugador) {
                balMensaje += "  ¡Subiste al nivel " + juego.estadoProgreso.nivelJugador() + " de científico!";
            } else {
                juego.sonidosJuego.reproducir(juego.sonidosJuego.sndOk);
            }

            juego.efectoConfeti.lanzarConfeti();
            juego.estadoProgreso.guardarProgreso();

            juego.drChem.decir(balIntentos == 1
                ? "¡Perfecto, sin pistas! Los átomos no se crean ni se destruyen."
                : "¡Bien! La próxima intenta sin ayuda.");

            juego.gestorLogros.revisarLogros();

        } else {

            balRacha = 0;
            juego.sonidosJuego.reproducir(juego.sonidosJuego.sndError);

            if (balIntentos >= 3) {

                balMensaje = "Mira la solución: " + ecuacionTexto(balEc.solucion)
                    + ". Truco: empieza por el elemento que aparece en menos sustancias "
                    + "y deja el oxígeno y el hidrógeno para el final. ¡Ahora prueba con otra!";

                balCoef = balEc.solucion.clone();
                balResuelto = true;

                recalcularBalanceo();

                juego.drChem.decir("No te preocupes, así se aprende. Mira la solución y prueba con otra.");

            } else if (eq) {

                balMensaje = "Los átomos están iguales, pero se puede simplificar. "
                    + "Divide todos los números entre " + g + ".";

                juego.drChem.decir("¡Casi! Esa ecuación se puede escribir con números más pequeños.");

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

                    juego.drChem.decir("¡Casi! Mira la cuenta de átomos: los números rojos no son iguales.");

                } else {

                    balMensaje = "Pista: el número de cada sustancia multiplica todos sus átomos. "
                        + (izq < der
                        ? "A la izquierda faltan átomos de " + simbolo
                        + ". Sube el número de una sustancia de la izquierda que lo tenga."
                        : "A la derecha faltan átomos de " + simbolo
                        + ". Sube el número de una sustancia de la derecha que lo tenga.");

                    juego.drChem.decir("Recuerda: los átomos que hay a un lado deben aparecer al otro lado.");
                }
            }
        }

        actualizarBalanceoUI();
    }

    private void nuevaEcuacion() {

        elegirEcuacion();
        juego.reconstruirSinAnimar();
    }

    // ---------- pantalla ----------
    private void actualizarBalanceoUI() {

        if (balLabEcuacion == null || balEc == null) {
            return;
        }

        balLabEcuacion.setText(juego.bonita(ecuacionTexto(balCoef)));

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
                juego.skin.get(izq == der ? "ok" : "alerta", Label.LabelStyle.class));
        }

        balLabMensaje.setText(juego.bonita(balMensaje));

        balLabEstad.setText(
            "Racha: " + balRacha + "   Mejor: " + juego.estadoProgreso.balMejorRacha + "   Resueltas: " + juego.estadoProgreso.balAciertos);

        for (int i = 1; i <= 3; i++) {

            boolean abierto = i <= juego.estadoProgreso.balNivelDesbloqueado;

            balBtnNivel[i].setText(!abierto ? "?" : (i == balNivel ? "[" + i + "]" : String.valueOf(i)));
            balBtnNivel[i].getColor().a = !abierto ? 0.35f : (i == balNivel ? 1f : 0.75f);
        }

        String progreso = balNivel < 3
            ? "Aciertos: " + Math.min(juego.estadoProgreso.aciertosBal[balNivel], ACIERTOS_PARA_SUBIR_BAL)
            + " / " + ACIERTOS_PARA_SUBIR_BAL
            + (balNivel < juego.estadoProgreso.balNivelDesbloqueado ? "  (superado)" : "")
            : "Aciertos: " + juego.estadoProgreso.aciertosBal[balNivel];

        balLabNivel.setText(juego.bonita("NIVEL " + balNivel + ": " + NOMBRES_NIVEL_BAL[balNivel] + "\n" + progreso));

        balBtnSiguiente.setVisible(balResuelto);

        balBtnComprobar.setDisabled(balResuelto);
        balBtnComprobar.getColor().a = balResuelto ? 0.5f : 1f;
    }

    public void construirBalanceo() {

        juego.stage.clear();

        float anchoMundo = juego.stage.getViewport().getWorldWidth();
        float altoMundo = juego.stage.getViewport().getWorldHeight();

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

        if (balEc == null) {
            elegirEcuacion();
        } else {
            recalcularBalanceo();
        }

        if (juego.ultimaPantallaDr != Pantalla.BALANCEO) {
            juego.ultimaPantallaDr = Pantalla.BALANCEO;
            juego.drChem.decir(consejoBalanceo());
        }

        Table tarjeta = juego.componentesUI.crearTarjeta();
        tarjeta.pad(16f);

        tarjeta.add(juego.componentesUI.crearLabel("BALANCEO DE ECUACIONES 3D", "titulo", 1.3f))
            .padBottom(8f).row();

        tarjeta.add(juego.drChem.crearBurbujaDrChem(interior)).width(interior).padBottom(8f).row();

        tarjeta.add(juego.componentesUI.crearParrafo(
                "¿CÓMO SE JUEGA?\n"
                    + "1. Cambia los números con - y +: son las moléculas de cada sustancia.\n"
                    + "2. Los átomos de cada elemento deben ser iguales a los dos lados de la flecha.\n"
                    + "3. Pulsa COMPROBAR.\n"
                    + "Arrastra sobre las moléculas para girar la escena; toca dos veces para volver.",
                "detalle"))
            .width(interior).padBottom(10f).row();

        // Niveles.
        balLabNivel = juego.componentesUI.crearParrafo("", "titulo");

        tarjeta.add(balLabNivel).width(interior).padBottom(6f).row();

        Table filaNivel = new Table();

        float anchoNivel = (interior - 12f) / 3f;

        for (int i = 1; i <= 3; i++) {

            final int nivel = i;

            balBtnNivel[i] = juego.componentesUI.crearBoton(String.valueOf(i), "jugar");

            balBtnNivel[i].addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {

                    if (nivel > juego.estadoProgreso.balNivelDesbloqueado || nivel == balNivel) {
                        return;
                    }

                    balNivel = nivel;
                    juego.estadoProgreso.guardarProgreso();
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
        balLabEcuacion = juego.componentesUI.crearParrafo("", "titulo");
        balLabEcuacion.setFontScale(1.3f * juego.componentesUI.escalaFuente());

        // Una fila por sustancia.
        balLabCoef = new Label[balEc.formulas.length];

        for (int i = 0; i < balEc.formulas.length; i++) {

            if (i == 0) {
                tarjeta.add(juego.componentesUI.crearLabel("REACTIVOS (izquierda)", "detalle", 0.85f)).padBottom(4f).row();
            } else if (i == balEc.reactivos) {
                tarjeta.add(juego.componentesUI.crearLabel("PRODUCTOS (derecha)", "detalle", 0.85f)).padTop(4f).padBottom(4f).row();
            }

            final int indice = i;

            Table fila = new Table();

            Label formula = juego.componentesUI.crearLabel(juego.bonita(balEc.formulas[i]), "titulo", 1.35f);
            Label coef = juego.componentesUI.crearLabel("1", "texto", 1.6f);

            coef.setAlignment(Align.center);
            balLabCoef[i] = coef;

            TextButton menos = juego.componentesUI.crearBoton("-", "retos");
            TextButton mas = juego.componentesUI.crearBoton("+", "aprender");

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

            fila.add(formula).width(110f).left();
            fila.add(menos).size(54f, 44f).padRight(8f);
            fila.add(coef).width(44f);
            fila.add(mas).size(54f, 44f).padLeft(8f);

            tarjeta.add(fila).padBottom(6f).row();
        }

        // Cuenta de átomos por elemento (se muestra en la franja debajo de la escena 3D).
        balLabElem = new Label[balElementos.length];

        for (int e = 0; e < balElementos.length; e++) {

            Label l = juego.componentesUI.crearLabel("", "texto", 1.0f);
            l.setWrap(true);
            balLabElem[e] = l;
        }

        balBtnComprobar = juego.componentesUI.crearBoton("COMPROBAR", "jugar");

        balBtnComprobar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                comprobarBalanceo();
            }
        });

        tarjeta.add(balBtnComprobar).width(interior).height(52f).padTop(10f).padBottom(10f).row();

        balLabMensaje = juego.componentesUI.crearParrafo("", "texto", 1.05f);

        balBtnSiguiente = juego.componentesUI.crearBoton("SIGUIENTE ECUACIÓN", "aprender");

        balBtnSiguiente.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                nuevaEcuacion();
            }
        });

        tarjeta.add(balBtnSiguiente).width(interior).height(48f).padBottom(10f).row();

        balLabEstad = juego.componentesUI.crearLabel("", "detalle", 0.9f);

        tarjeta.add(balLabEstad).padBottom(10f).row();

        TextButton volver = juego.componentesUI.crearBoton("VOLVER A APRENDER", "volver");

        volver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                juego.irA(Pantalla.APRENDER);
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

        juego.stage.addActor(raiz);

        // La ecuación, la cuenta de átomos y los avisos van debajo de la escena 3D.
        Label[] guia = new Label[balElementos.length + 2];

        guia[0] = balLabEcuacion;

        for (int e = 0; e < balElementos.length; e++) {
            guia[e + 1] = balLabElem[e];
        }

        guia[guia.length - 1] = balLabMensaje;

        juego.componentesUI.agregarFranjaInferior("GUÍA DEL BALANCEO", guia,
            horizontal, panelAncho, panelAlto, 0.32f, 0.26f);

        juego.stage.setScrollFocus(scroll);

        actualizarBalanceoUI();
    }
}
