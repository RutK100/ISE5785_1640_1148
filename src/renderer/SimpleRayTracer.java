package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;
import geometries.Intersectable. Intersection;

import java.util.List;

/**
 * A simple ray tracer that returns the ambient light color if the ray hits a geometry,
 * or the background color otherwise.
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

    @Override
    public Color traceRay(Ray ray) {
        // Find intersection points of the ray with the geometries in the scene
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);

        // If there are no intersections, return the background color
        if (intersections == null || intersections.isEmpty()) {
            return scene.background;
        }

        // Find the closest intersection point to the ray's origin
        Intersection closestIntersection = findClosestIntersection(intersections, ray);

        // Return the color at the closest point (currently only ambient light)
        return calcColor(closestIntersection);
    }

    /**
     * Calculates the color at a given point in the scene.
     * return the ambient light component and his emission.
     *
     * @param intersection the point to calculate the color for
     * @return the color at the given point
     */
    private Color calcColor(Intersection intersection) {
        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().ka)
                .add(intersection.geometry.getEmission());
    }

    /**
     * Finds the closest point to the ray's origin from a list of intersection points.
     *
     * @param intersections list of intersection points
     * @param ray the ray whose origin is used for distance calculation
     * @return the closest point to the ray's origin
     */
    private Intersection findClosestIntersection(List<Intersection> intersections, Ray ray) {
        Point origin = ray.getHead();
        Intersection closest = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Intersection i : intersections) {
            double distance = i.point.distance(origin);
            if (distance < minDistance) {
                minDistance = distance;
                closest = i;
            }
        }

        return closest;
    }
}
