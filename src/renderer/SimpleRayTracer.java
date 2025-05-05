package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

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
        List<Point> intersections = scene.geometries.findIntersections(ray);

        // If there are no intersections, return the background color
        if (intersections == null || intersections.isEmpty()) {
            return scene.background;
        }

        // Find the closest intersection point to the ray's origin
        Point closestPoint = findClosestPoint(intersections, ray);

        // Return the color at the closest point (currently only ambient light)
        return calcColor(closestPoint);
    }

    /**
     * Calculates the color at a given point in the scene.
     * Currently returns only the ambient light component.
     *
     * @param point the point to calculate the color for
     * @return the color at the given point
     */
    private Color calcColor(Point point) {
        return scene.ambientLight.getIntensity();
    }

    /**
     * Finds the closest point to the ray's origin from a list of intersection points.
     *
     * @param points list of intersection points
     * @param ray the ray whose origin is used for distance calculation
     * @return the closest point to the ray's origin
     */
    private Point findClosestPoint(List<Point> points, Ray ray) {
        Point origin = ray.getHead();
        Point closest = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Point p : points) {
            double distance = p.distance(origin);
            if (distance < minDistance) {
                minDistance = distance;
                closest = p;
            }
        }

        return closest;
    }
}
