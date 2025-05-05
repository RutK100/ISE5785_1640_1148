package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

/**
 * Abstract base class for ray tracers.
 * Defines the basic structure and interface for tracing rays through a scene.
 */
public abstract class RayTracerBase {

    /**
     * The scene to be rendered using ray tracing.
     */
    protected final Scene scene;

    /**
     * Constructs a ray tracer with the given scene.
     *
     * @param scene the scene to be rendered
     */
    public RayTracerBase(Scene scene) {
        this.scene = scene;
    }

    /**
     * Traces a single ray and calculates the resulting color.
     * This method must be implemented by subclasses.
     *
     * @param ray the ray to trace
     * @return the color returned from the traced ray
     */
    public abstract Color traceRay(Ray ray);
}
