package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;
import java.util.List;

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

    /**
     * Traces multiple rays and returns the average color.
     *
     * @param rays list of rays to trace
     * @return average color from all rays
     */
    public Color traceRay(List<Ray> rays) {
        Color sum = Color.BLACK;
        for (Ray ray : rays) {
            sum = sum.add(traceRay(ray)); // שימוש בפונקציה הקיימת
        }
        return sum.reduce(rays.size()); // ממוצע
    }


}
