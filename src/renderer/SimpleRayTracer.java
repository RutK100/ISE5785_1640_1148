package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

/**
 * Simple ray tracer that returns only the emission color
 * of the first intersected geometry.
 */
public class SimpleRayTracer extends RayTracerBase {

    /**
     * Constructs a SimpleRayTracer with the given scene.
     *
     * @param scene the scene to be rendered
     */
    public SimpleRayTracer(Scene scene) {
        super(scene);
    }


    /**
     * Traces a ray and returns the emission color of the closest geometry it hits.
     * If the ray does not hit anything, returns black.
     *
     * @param ray the ray to trace through the scene
     * @return the emission color of the closest intersected geometry, or black if none
     */
    @Override
    public Color traceRay(Ray ray) {
        // Find the closest point where the ray intersects a geometry in the scene
        Point closestPoint = findClosestIntersection(ray);

        // If no intersection is found, return black
        if (closestPoint == null) {
            return Color.BLACK;
        }

        // Return the emission color of the geometry at the intersection point
        return closestPoint.geometry.getEmission();
    }



    /**
     * Finds the closest intersection point of the ray with the scene geometries.
     *
     * @param ray the ray to check
     * @return the closest intersection point or null if none found
     */
    private Point findClosestIntersection(Ray ray) {
        return scene.geometries.findClosestIntersection(ray);
    }
}
