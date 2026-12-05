package com.chemlab.game.escena3d;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes;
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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

import com.chemlab.game.ChemLabGame;
import com.chemlab.game.Pantalla;

import static com.chemlab.game.ChemLabGame.*;

/** Creación del escenario 3D (mesa, vaso, matraz, cámara y luces). */
public class Escenario3D {

    private final ChemLabGame juego;

    public Escenario3D(ChemLabGame juego) {
        this.juego = juego;
    }

    public static final float MATRAZ_X = 1.6f;

    public ModelBatch modelBatch;

    public Environment environment;

    public final Array<ModelInstance> instances = new Array<>();

    public final Array<Model> modelos = new Array<>();

    public float enfoqueLab = 0f;  // 0 = cámara de fondo, 1 = cámara de laboratorio

    private Model modeloBurbuja;

    public float enfoqueCons = 0f;

    public void crearEscenario3D() {

        modelBatch = new ModelBatch();

        environment = new Environment();

        environment.set(
            new ColorAttribute(ColorAttribute.AmbientLight, 0.75f, 0.78f, 0.90f, 1f)
        );

        environment.add(
            new DirectionalLight().set(0.9f, 0.9f, 1f, -1f, -0.8f, -0.2f)
        );

        juego.camera3D = new PerspectiveCamera(
            67,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        juego.camera3D.near = 0.1f;
        juego.camera3D.far = 100f;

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

        juego.mesaInstancia = agregarInstancia(mesa, 0f, 0f, 0f);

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

        juego.vasoLiquido3D = agregarInstancia(vasoLiquido, VASO_X, 0.71f, 0f);
        juego.vasoCristal3D = agregarInstancia(vasoCristal, VASO_X, 1.05f, 0f);

        // BURBUJAS
        modeloBurbuja = registrar(
            builder.createSphere(
                0.09f, 0.09f, 0.09f, 10, 10,
                crearMaterial(new Color(0.85f, 0.98f, 1f, 1f), 0.6f, 80f),
                attr
            )
        );

        for (int i = 0; i < NUM_BURBUJAS; i++) {

            juego.burbujas[i] = agregarInstancia(modeloBurbuja, VASO_X, 0.4f, 0f);

            juego.burbujaFase[i] = MathUtils.random();
            juego.burbujaVelocidad[i] = MathUtils.random(0.12f, 0.28f);
            juego.burbujaRadio[i] = MathUtils.random(0.08f, 0.32f);
            juego.burbujaEscala[i] = MathUtils.random(0.6f, 1.4f);
        }

        for (int i = 0; i < NUM_BURBUJAS_MATRAZ; i++) {

            juego.burbujasMatraz.add(new ModelInstance(modeloBurbuja));

            juego.burbMFase[i] = MathUtils.random();
            juego.burbMVel[i] = MathUtils.random(0.35f, 0.75f);
            juego.mezclaVisual.burbMRad[i] = MathUtils.random(0.2f, 0.95f);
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

        juego.matrazLiquido = agregarInstancia(matrazLiquidoModel, MATRAZ_X, MATRAZ_Y - 0.1f, 0f);
        juego.matrazCuerpo = agregarInstancia(cuerpoModel, MATRAZ_X, MATRAZ_Y, 0f);
        juego.matrazCuello = agregarInstancia(cuelloModel, MATRAZ_X, CUELLO_Y, 0f);

        // CHORRO DE LÍQUIDO (cilindro de 1.0 de alto que se estira) Y GOTAS
        Model chorroModel = registrar(
            builder.createCylinder(
                0.10f, 1f, 0.10f, 12,
                crearMaterial(Color.WHITE, 0.9f, 60f),
                attr
            )
        );

        juego.corriente = new ModelInstance(chorroModel);

        Model gotaModel = registrar(
            builder.createSphere(
                0.11f, 0.11f, 0.11f, 8, 8,
                crearMaterial(Color.WHITE, 0.9f, 60f),
                attr
            )
        );

        for (int i = 0; i < NUM_GOTAS; i++) {
            juego.gotas[i] = new ModelInstance(gotaModel);
        }

        juego.constructorScreen.crearModelosConstructor(builder, attr);

        juego.mezclaVisual.reiniciarEscena();
    }

    public Model registrar(Model modelo) {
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
    public Material crearMaterial(Color color, float alpha, float brillo) {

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
    public void colorear(ModelInstance instancia, Color color) {

        ColorAttribute atributo =
            (ColorAttribute) instancia.materials.get(0).get(ColorAttribute.Diffuse);

        if (atributo != null) {
            atributo.color.set(color);
        }
    }

    // GIRO DE LA CÁMARA CON EL DEDO (alrededor del centro de la escena)

    /** Giro actual (grados). Sigue suavemente a los valores objetivo. */
    public float orbitaYaw = 0f;
    public float orbitaPitch = 0f;

    /** Giro que pide el dedo (grados). */
    public float orbitaYawObj = 0f;
    public float orbitaPitchObj = 0f;

    /** El giro está disponible en las escenas donde solo se mira (no en el Constructor, donde se arrastran átomos). */
    public boolean orbitaPermitida() {

        Pantalla p = juego.pantallaActual;

        return p == Pantalla.LABORATORIO || p == Pantalla.REACCIONES
            || p == Pantalla.SOLUCIONES || p == Pantalla.BALANCEO;
    }

    public void girar(float grados, float gradosVertical) {

        float limite = juego.pantallaActual == Pantalla.BALANCEO ? 65f : 80f;

        orbitaYawObj = MathUtils.clamp(orbitaYawObj + grados, -limite, limite);
        orbitaPitchObj = MathUtils.clamp(orbitaPitchObj + gradosVertical, -12f, 55f);
    }

    /** Vuelve a la vista original (con animación suave). */
    public void reiniciarOrbita() {
        orbitaYawObj = 0f;
        orbitaPitchObj = 0f;
    }

    public boolean orbitaGirada() {
        return Math.abs(orbitaYawObj) > 0.5f || Math.abs(orbitaPitchObj) > 0.5f;
    }

    // INCLINACIÓN DEL DISPOSITIVO (sensor). Se suma al giro del dedo.

    /** Giro extra que pide el sensor (grados). */
    private float sensorYawObj = 0f;
    private float sensorPitchObj = 0f;

    /** Giro extra actual (grados). Sigue suavemente al objetivo. */
    private float sensorYaw = 0f;
    private float sensorPitch = 0f;

    /** Lo llama SensoresJuego cada cuadro. Con (0, 0) la vista vuelve a su sitio. */
    public void inclinar(float yawGrados, float pitchGrados) {
        sensorYawObj = yawGrados;
        sensorPitchObj = pitchGrados;
    }

    public void suavizarOrbita(float delta) {

        float k = Math.min(1f, delta * 10f);

        float ks = Math.min(1f, delta * 5f);
        sensorYaw += (sensorYawObj - sensorYaw) * ks;
        sensorPitch += (sensorPitchObj - sensorPitch) * ks;

        orbitaYaw += (orbitaYawObj - orbitaYaw) * k;
        orbitaPitch += (orbitaPitchObj - orbitaPitch) * k;
    }

    public void actualizarCamara() {

        float x = MathUtils.sin(juego.tiempo * 0.35f) * MathUtils.lerp(1.6f, 1.0f, enfoqueLab);
        float y = MathUtils.lerp(5f, 4.4f, enfoqueLab);
        float z = MathUtils.lerp(10f, 9.4f, enfoqueLab);
        float mirarY = MathUtils.lerp(0.8f, 1.7f, enfoqueLab);

        // Cámara del constructor: más centrada y desde arriba.
        x = MathUtils.lerp(x, 0f, enfoqueCons);
        y = MathUtils.lerp(y, 4.6f, enfoqueCons);
        z = MathUtils.lerp(z, 8.8f, enfoqueCons);
        mirarY = MathUtils.lerp(mirarY, 0.6f, enfoqueCons);

        // Giro del jugador: se orbita alrededor del punto al que mira la cámara.
        float giroYaw = orbitaYaw + sensorYaw;
        float giroPitch = orbitaPitch + sensorPitch;

        if (Math.abs(giroYaw) > 0.01f || Math.abs(giroPitch) > 0.01f) {

            float vy = y - mirarY;
            float radio = (float) Math.sqrt(x * x + vy * vy + z * z);

            float acimut = MathUtils.atan2(x, z) + giroYaw * MathUtils.degreesToRadians;
            float elevacion = MathUtils.asin(MathUtils.clamp(vy / radio, -1f, 1f))
                + giroPitch * MathUtils.degreesToRadians;

            elevacion = MathUtils.clamp(elevacion, 4f * MathUtils.degreesToRadians, 82f * MathUtils.degreesToRadians);

            float horizontal = radio * MathUtils.cos(elevacion);

            x = horizontal * MathUtils.sin(acimut);
            z = horizontal * MathUtils.cos(acimut);
            y = mirarY + radio * MathUtils.sin(elevacion);
        }

        juego.camera3D.position.set(x, y, z);
        juego.camera3D.up.set(0f, 1f, 0f);
        juego.camera3D.lookAt(0f, mirarY, 0f);
        juego.camera3D.update();
    }
}
