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

    private static final int MAX_CALC_COLOR_LEVEL = 10;
    private static final double MIN_CALC_COLOR_K = 0.001;
    private static final Double3 INITIAL_K = Double3.ONE;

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
            if (shadowIntersections != null) {
                for (Intersection i : shadowIntersections) {
                    if (i.geometry.getMaterial().kt.lowerThan(MIN_CALC_COLOR_K)) {
                        return false; // only opaque enough objects block light
                    }
                }
            }
        }
        return true; // No blocking geometry – fully lit
    }



    /**
     * Finds the closest intersection point between the ray and the scene.
     *
     * @param ray the ray to trace
     * @return the closest intersection point, or null if none
     */
    private Intersection findClosestIntersection(Ray ray) {
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
        if (intersections == null || intersections.isEmpty()) {
            return null;
        }
        return findClosestIntersection(intersections, ray);
    }



    public SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    public Color traceRay(Ray ray) {
        Intersection closestIntersection = findClosestIntersection(ray);
        if (closestIntersection == null) {
            return scene.background;
        }
        return calcColor(closestIntersection, ray);
    }

    /**
     * Calculates the color at the point of intersection using recursive ray tracing.
     * This method initializes the recursive calculation by setting the ray direction
     * and invoking the detailed recursive method with the maximum allowed depth and initial attenuation.
     *
     * @param intersection the intersection data including the geometry and hit point
     * @param ray          the original ray that caused the intersection
     * @return the calculated color at the intersection point
     */
    private Color calcColor(Intersection intersection, Ray ray) {
        intersection.rayDirection = ray.getDirection();
        return calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K);
    }


    /**
     * Calculates the color at the intersection point including local lighting effects only.
     *
     * @param intersection the intersection point
     * @param level recursion depth (not used yet)
     * @param k accumulated transparency/reflection factor (not used yet)
     * @return the calculated color
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        if (!preprocessIntersection(intersection, intersection.rayDirection)) {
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



    /**
     * Constructs a reflected ray from a given point and normal.
     *
     * @param intersection the intersection data (includes point, direction, normal)
     * @return the reflected ray
     */
    private Ray constructReflectedRay(Intersection intersection) {
        Vector v = intersection.rayDirection;
        Vector n = intersection.normalBeforeHit;
        Vector r = v.subtract(n.scale(2 * v.dotProduct(n))); // reflection direction
        return new Ray(intersection.point, r, n);
    }

    /**
     * Constructs a refracted ray (same direction, shifted by the normal).
     *
     * @param intersection the intersection data
     * @return the refracted ray
     */
    private Ray constructRefractedRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.rayDirection, intersection.normalBeforeHit);
    }

    /**
     * Calculates the global color effect (reflection or refraction) recursively.
     *
     * @param ray the secondary ray (reflected or refracted)
     * @param level the current recursion depth
     * @param k the current accumulated attenuation
     * @param kx the transparency/reflection coefficient (kt or kr)
     * @return the resulting color from the global effect
     */
    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
        Intersection intersection = findClosestIntersection(ray);
        if (intersection == null) {
            return scene.background;
        }
        return calcColor(intersection, level - 1, k.product(kx)).scale(kx);
    }

    /**
     * Calculates the combined global lighting effects at the intersection point,
     * by recursively tracing reflection and refraction rays.
     *
     * @param intersection the intersection point
     * @param level current recursion depth
     * @param k accumulated transparency/reflection factor
     * @return the total color contribution from global effects
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        Color color = Color.BLACK;
        Vector normal = intersection.normalBeforeHit;
        Point point = intersection.point;

        // Reflection
        Double3 kR = intersection.material.kr;
        if (!kR.equals(Double3.ZERO)) {
            Vector rDir = intersection.rayDirection
                    .subtract(normal.scale(2 * intersection.rayNormalDotProduct));
            Ray reflectedRay = new Ray(point, rDir, normal);
            color = color.add(calcGlobalEffect(reflectedRay, level, k, kR));
        }

        // Refraction
        Double3 kT = intersection.material.kt;
        if (!kT.equals(Double3.ZERO)) {
            Ray refractedRay = new Ray(point, intersection.rayDirection, normal);
            color = color.add(calcGlobalEffect(refractedRay, level, k, kT));
        }

        return color;
    }





}