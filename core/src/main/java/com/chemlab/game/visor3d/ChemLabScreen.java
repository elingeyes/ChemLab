package com.chemlab.game.visor3d;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.input.GestureDetector;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.Array;

public class ChemLabScreen extends ScreenAdapter {

    private PerspectiveCamera cam;
    private CameraInputController camController;
    private ModelBatch modelBatch;
    private Environment env;
    private ChemHud hud;

    private final Array<Model> models = new Array<>();
    private final Array<SelectableObject> objects = new Array<>();
    private SelectableObject selected;

    private final Vector3 hitPoint = new Vector3(); // reutilizado: sin GC por toque

    @Override
    public void show() {
        float w = Gdx.graphics.getWidth(), h = Gdx.graphics.getHeight();

        cam = new PerspectiveCamera(67, w, h);
        cam.position.set(0f, 4f, 9f);
        cam.lookAt(0f, 1f, 0f);
        cam.near = 0.1f;
        cam.far = 100f;
        cam.update();

        env = new Environment();
        env.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.5f, 0.5f, 0.5f, 1f));
        env.add(new DirectionalLight().set(1f, 1f, 1f, -1f, -0.8f, -0.2f));

        modelBatch = new ModelBatch();
        hud = new ChemHud();

        buildScene();

        // ---- Entrada: HUD -> detector de tap -> cámara orbital
        GestureDetector tapDetector = new GestureDetector(new GestureDetector.GestureAdapter() {
            @Override
            public boolean tap(float x, float y, int count, int button) {
                handleTap((int) x, (int) y);
                return true;
            }
        });
        camController = new CameraInputController(cam);
        camController.target.set(0f, 1f, 0f);

        Gdx.input.setInputProcessor(new InputMultiplexer(hud.getStage(), tapDetector, camController));
    }

    /** Escena de prueba con geometría procedural (sustituye por tus .g3db). */
    private void buildScene() {
        ModelBuilder mb = new ModelBuilder();
        long attrs = Usage.Position | Usage.Normal;

        Model beaker = mb.createCylinder(2f, 3f, 2f, 32,
                new Material(ColorAttribute.createDiffuse(0.55f, 0.8f, 1f, 1f),
                        new BlendingAttribute(0.45f)), attrs);
        Model beaker2 = mb.createCylinder(2f, 3f, 2f, 32,
                new Material(ColorAttribute.createDiffuse(0.85f, 0.6f, 1f, 1f),
                        new BlendingAttribute(0.45f)), attrs);
        Model sphereO = mb.createSphere(1.2f, 1.2f, 1.2f, 24, 24,
                new Material(ColorAttribute.createDiffuse(Color.FIREBRICK)), attrs);
        Model sphereC = mb.createSphere(1.2f, 1.2f, 1.2f, 24, 24,
                new Material(ColorAttribute.createDiffuse(Color.DARK_GRAY)), attrs);
        models.addAll(beaker, beaker2, sphereO, sphereC);

        objects.add(new SelectableObject(new ModelInstance(beaker),
                new ChemInfo("Ácido clorhídrico 1 M", "HCl (aq)", "Ácido fuerte",
                        "Disolución acuosa de cloruro de hidrógeno. Se disocia por completo en H\u207A y Cl\u207B.",
                        "Masa molar: 36,46 g/mol", "pH \u2248 0", "Corrosivo: usar guantes y gafas"),
                new Vector3(-4f, 1.5f, 0f), 1f));

        objects.add(new SelectableObject(new ModelInstance(beaker2),
                new ChemInfo("Hidróxido de sodio 1 M", "NaOH (aq)", "Base fuerte",
                        "Disolución de sosa cáustica. Neutraliza ácidos formando sal y agua.",
                        "Masa molar: 40,00 g/mol", "pH \u2248 14", "Corrosivo: evitar contacto con la piel"),
                new Vector3(-1.5f, 1.5f, 0f), 1f));

        objects.add(new SelectableObject(new ModelInstance(sphereO),
                new ChemInfo("Agua", "H\u2082O", "Molécula polar",
                        "Geometría angular (~104,5\u00B0). Los puentes de hidrógeno explican su alto punto de ebullición.",
                        "Masa molar: 18,015 g/mol", "Punto de ebullición: 100 \u00B0C (1 atm)"),
                new Vector3(1.5f, 1.5f, 0f), 1f));

        objects.add(new SelectableObject(new ModelInstance(sphereC),
                new ChemInfo("Dióxido de carbono", "CO\u2082", "Molécula apolar",
                        "Geometría lineal; los dipolos de los enlaces C=O se cancelan.",
                        "Masa molar: 44,01 g/mol", "Sublima a \u221278,5 \u00B0C (1 atm)"),
                new Vector3(4f, 1.5f, 0f), 1f));
    }

    // ------------------------------------------------------------- Ray-casting

    private void handleTap(int screenX, int screenY) {
        // 1) Pantalla -> rayo 3D (la cámara debe estar actualizada).
        //    Si usas un Viewport: viewport.getPickRay(screenX, screenY)
        Ray ray = cam.getPickRay(screenX, screenY);

        // 2) Objeto más cercano al origen del rayo
        SelectableObject best = null;
        float bestDist = Float.MAX_VALUE;
        for (SelectableObject obj : objects) {
            if (obj.intersects(ray, hitPoint)) {
                float d = ray.origin.dst2(hitPoint);
                if (d < bestDist) {
                    bestDist = d;
                    best = obj;
                }
            }
        }
        select(best);
    }

    private void select(SelectableObject obj) {
        if (selected != null) selected.setSelected(false);
        selected = obj;
        if (obj != null) {
            obj.setSelected(true);
            hud.show(obj.info);
        } else {
            hud.hide();
        }
    }

    // ------------------------------------------------------------------ Loop

    @Override
    public void render(float delta) {
        camController.update();
        for (SelectableObject o : objects) o.update(delta);

        Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        Gdx.gl.glClearColor(0.08f, 0.1f, 0.14f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        modelBatch.begin(cam);
        for (SelectableObject o : objects) modelBatch.render(o.instance, env);
        modelBatch.end();

        // El HUD 2D no debe competir con el depth buffer del 3D
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        hud.render(delta);
    }

    @Override
    public void resize(int width, int height) {
        cam.viewportWidth = width;
        cam.viewportHeight = height;
        cam.update();
        hud.resize(width, height);
    }

    @Override
    public void dispose() {
        modelBatch.dispose();
        hud.dispose();
        for (Model m : models) m.dispose();
    }
}
