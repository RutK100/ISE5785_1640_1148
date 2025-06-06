package renderer;

import geometries.Geometry;
import lighting.LightSource;
import primitives.*;
import scene.Scene;
import geometries.Intersectable. Intersection;

import java.util.List;

import static primitives.Util.alignZero;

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

    private static final double DELTA = 0.1;


    /**
     * Checks if a point of intersection is not blocked from all light sources.
     * If any object is found between the intersection point and a light source,
     * the point is considered shaded (not fully lit).
     *
     * @param intersection the intersection point to check for shading
     * @return true if the point is not blocked from any light source (fully lit), false if it is shaded
     */
    private boolean unshaded(Intersection intersection) {
        for (LightSource light : scene.lights) {
            Vector l = light.getL(intersection.point);
            Vector lightDirection = l.scale(-1);

            // Shadow ray is moved from the point – uses normal
            Ray lightRay = new Ray(intersection.point, lightDirection, intersection.normalBeforeHit);

            // Distance from the intersection point to the light source
            double lightDistance = light.getDistance(intersection.point);

            // Call with maximum distance
            List<Intersection> shadowIntersections = scene.geometries.calculateIntersections(lightRay, lightDistance);
            if (shadowIntersections != null && !shadowIntersections.isEmpty()) {
                return false; // A blocking object exists
            }
        }
        return true; // No block → illuminated
    }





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
        return calcColor(closestIntersection,ray);
    }

    /**
     * Calculates the color at a given point in the scene.
     * return the ambient light component and his emission.
     *
     * @param intersection the point to calculate the color for
     * @return the color at the given point
     */
    private Color calcColor(Intersection intersection,Ray ray) {
        if (!preprocessIntersection(intersection, ray.getDirection())) {
            return Color.BLACK;
        }
        return scene.ambientLight.getIntensity().scale(intersection.geometry.getMaterial().ka)
                .add(calcColorLocalEffects(intersection));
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

    private boolean preprocessIntersection(Intersection intersection, Vector direction) {
        intersection.rayDirection = direction;
        intersection.normalBeforeHit = intersection.geometry.getNormal(intersection.point);
        intersection.rayNormalDotProduct = alignZero(direction.dotProduct(intersection.normalBeforeHit));
        return (intersection.rayNormalDotProduct != 0);
    }

    private boolean setLightSource(Intersection intersection, LightSource lightSource) {
        intersection.lightSource = lightSource;
        intersection.lightDirection = lightSource.getL(intersection.point);
        intersection.lightNormalDotProduct = alignZero(intersection.lightDirection.dotProduct(intersection.normalBeforeHit));
        return intersection.lightNormalDotProduct * intersection.rayNormalDotProduct > 0;
    }


    private Color calcColorLocalEffects(Intersection intersection) {
        Color color = intersection.geometry.getEmission();

        for (LightSource lightSource : scene.lights) {
            if (!setLightSource(intersection, lightSource))
                continue;
            if (!unshaded(intersection))
                continue;
            Color iL = lightSource.getIntensity(intersection.point);
            color = color.add(
                    iL.scale(calcDiffusive(intersection)),
                    iL.scale(calcSpecular(intersection))
            );
        }
        return color;
    }



    private Double3 calcDiffusive(Intersection intersection) {
        return intersection.material.kd.scale(Math.abs(intersection.lightNormalDotProduct));
    }

    private Double3 calcSpecular(Intersection intersection) {
        Vector r = intersection.lightDirection
                .subtract(intersection.normalBeforeHit.scale(2 * intersection.lightNormalDotProduct));
        double minusVR = -alignZero(intersection.rayDirection.dotProduct(r));
        return minusVR <= 0 ? Double3.ZERO
                : intersection.material.ks.scale(Math.pow(minusVR, intersection.material.nsh));
    }


}
