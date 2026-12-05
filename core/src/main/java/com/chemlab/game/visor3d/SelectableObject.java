package com.chemlab.game.visor3d;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.math.collision.Ray;

/**
 * Envuelve un ModelInstance y le añade:
 *  - BoundingBox en coordenadas de mundo (se recalcula solo si el transform cambió)
 *  - Test de intersección con un Ray
 *  - Feedback visual: escala animada + emisivo + opacidad (si el material es transparente)
 */
public class SelectableObject {

    private static final Color HIGHLIGHT = new Color(0.95f, 0.75f, 0.15f, 1f);
    private static final float SELECT_SCALE = 1.15f;

    public final ModelInstance instance;
    public final ChemInfo info;

    // Transform "fuente de verdad": evita acumular escalados sobre la matriz
    private final Vector3 position = new Vector3();
    private final Quaternion rotation = new Quaternion();
    private final Vector3 scaleVec = new Vector3(1, 1, 1);
    private final float baseScale;
    private float currentScale;
    private float targetScale;

    private final BoundingBox bounds = new BoundingBox();
    private boolean boundsDirty = true;

    private final float[] originalOpacity;
    private boolean selected;

    public SelectableObject(ModelInstance instance, ChemInfo info,
                            Vector3 position, float baseScale) {
        this.instance = instance;
        this.info = info;
        this.position.set(position);
        this.baseScale = baseScale;
        this.currentScale = baseScale;
        this.targetScale = baseScale;

        // Guardamos la opacidad original para poder restaurarla al deseleccionar
        originalOpacity = new float[instance.materials.size];
        for (int i = 0; i < originalOpacity.length; i++) {
            BlendingAttribute ba = (BlendingAttribute)
                    instance.materials.get(i).get(BlendingAttribute.Type);
            originalOpacity[i] = ba != null ? ba.opacity : 1f;
        }
        applyTransform();
    }

    // ---------------------------------------------------------------- Colisión

    /** BoundingBox en mundo. Se recalcula solo cuando el transform cambió. */
    public BoundingBox getBounds() {
        if (boundsDirty) {
            // Aplica instance.transform y los nodos del modelo
            instance.calculateBoundingBox(bounds);
            boundsDirty = false;
        }
        return bounds;
    }

    /** @param out recibe el punto de impacto (puede ser null) */
    public boolean intersects(Ray ray, Vector3 out) {
        return Intersector.intersectRayBounds(ray, getBounds(), out);
    }

    // --------------------------------------------------------------- Feedback

    public void setSelected(boolean value) {
        if (selected == value) return;
        selected = value;
        targetScale = value ? baseScale * SELECT_SCALE : baseScale;

        for (int i = 0; i < instance.materials.size; i++) {
            Material m = instance.materials.get(i);
            BlendingAttribute ba = (BlendingAttribute) m.get(BlendingAttribute.Type);
            if (value) {
                m.set(ColorAttribute.createEmissive(HIGHLIGHT));
                if (ba != null) ba.opacity = Math.min(1f, originalOpacity[i] + 0.25f);
            } else {
                m.remove(ColorAttribute.Emissive);
                if (ba != null) ba.opacity = originalOpacity[i];
            }
        }
    }

    public boolean isSelected() { return selected; }

    /** Llamar cada frame: anima la escala suavemente. */
    public void update(float delta) {
        if (Math.abs(currentScale - targetScale) > 0.0005f) {
            currentScale = MathUtils.lerp(currentScale, targetScale, Math.min(1f, delta * 12f));
            applyTransform();
        }
    }

    private void applyTransform() {
        scaleVec.set(currentScale, currentScale, currentScale);
        instance.transform.set(position, rotation, scaleVec);
        boundsDirty = true;
    }

    /** Si mueves el objeto, usa este método para mantener el BoundingBox correcto. */
    public void setPosition(Vector3 p) {
        position.set(p);
        applyTransform();
    }
}
