package renderer;

import geometries.Geometry;
import lighting.LightSource;
import primitives.*;
import scene.Scene;
import geometries.Intersectable.Intersection;

import java.util.List;

import static primitives.Util.alignZero;

/**
 * A simple ray tracer that returns the ambient light color if the ray hits a geometry,
 * or the background color otherwise.
 */
public class SimpleRayTracer extends RayTracerBase {

    /**
     * The maximum depth of recursive ray tracing to calculate global illumination effects like reflection and refraction.
     * A higher number increases visual realism but also computation time.
     */
    private static final int MAX_CALC_COLOR_LEVEL = 10;

    private static final double MIN_CALC_COLOR_K = 0.001;
    private static final Double3 INITIAL_K = Double3.ONE;

    private static final double DELTA = 0.1;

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
    @Override
    public Color traceRay(List<Ray> rays) {
        Color sum = Color.BLACK;
        for (Ray ray : rays) {
            sum = sum.add(traceRay(ray));
        }
        return sum.reduce(rays.size());
    }
//    /**
//     * Traces multiple rays and returns the average color.
//     * Used for Depth of Field and other multi-ray techniques.
//     *
//     * @param rays list of rays to trace
//     * @return the averaged color from all rays
//     */
//    @Override
//    public Color traceRay(List<Ray> rays) {
//        if (rays == null || rays.isEmpty()) {
//            throw new IllegalArgumentException("Ray list is null or empty");
//        }
//
//        Color average = Color.BLACK;
//        for (Ray ray : rays) {
//            average = average.add(traceRay(ray));
//        }
//        return average.reduce(rays.size());
//    }

    private Intersection findClosestIntersection(Ray ray) {
        List<Intersection> intersections = scene.geometries.calculateIntersections(ray);
        if (intersections == null || intersections.isEmpty()) {
            return null;
        }
        return findClosestIntersection(intersections, ray);
    }

    private Intersection findClosestIntersection(List<Intersection> intersections, Ray ray) {
        Point origin = ray.getPoint(0);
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
    /**
     * Preprocesses an intersection by calculating the surface normal and the dot product
     * between the ray direction and the normal at the intersection point.
     *
     * @param intersection The intersection object to update.
     * @param direction    The direction of the incoming ray.
     * @return true if the dot product is not zero (i.e., ray is not perpendicular to the surface), false otherwise.
     */
    private boolean preprocessIntersection(Intersection intersection, Vector direction) {
        intersection.rayDirection = direction;
        intersection.normalBeforeHit = intersection.geometry.getNormal(intersection.point);
        intersection.rayNormalDotProduct = alignZero(direction.dotProduct(intersection.normalBeforeHit));
        return (intersection.rayNormalDotProduct != 0);
    }

    /**
     * Sets light source properties at the intersection point, including the direction
     * of light and the dot product between light direction and surface normal.
     *
     * @param intersection The intersection object to update.
     * @param lightSource  The light source affecting this intersection.
     * @return true if the light direction and ray direction are on the same side of the surface, false otherwise.
     */
    private boolean setLightSource(Intersection intersection, LightSource lightSource) {
        intersection.lightSource = lightSource;
        intersection.lightDirection = lightSource.getL(intersection.point);
        intersection.lightNormalDotProduct = alignZero(intersection.lightDirection.dotProduct(intersection.normalBeforeHit));
        return intersection.lightNormalDotProduct * intersection.rayNormalDotProduct > 0;
    }

    /**
     * Checks if a point is not in shadow.
     * For each light source, casts a shadow ray toward the light and checks if any object blocks the light.
     *
     * @param intersection the intersection point to check for shadow
     * @return true if the point is illuminated (no object blocks the light), false if it's in shadow
     */
    private boolean unshaded(Intersection intersection) {
        for (LightSource light : scene.lights) {
            Vector l = light.getL(intersection.point);
            Vector lightDirection = l.scale(-1);
            Ray lightRay = new Ray(intersection.point, lightDirection, intersection.normalBeforeHit);
            double lightDistance = light.getDistance(intersection.point);

            List<Intersection> shadowIntersections = scene.geometries.calculateIntersections(lightRay, lightDistance);
            if (shadowIntersections != null) {
                Double3 ktr = Double3.ONE;
                for (Intersection shadowIntersection : shadowIntersections) {
                    ktr = ktr.product(shadowIntersection.geometry.getMaterial().kt);
                    if (ktr.lowerThan(MIN_CALC_COLOR_K)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    /**
     * Calculates the transparency factor (ktr) from a light source to an intersection point.
     * This method checks if there are any geometries between the light source and the point,
     * and accumulates how much light is blocked (shadowing with transparency).
     *
     * @param intersection The intersection point to check transparency for.
     * @param light        The light source illuminating the point.
     * @return A Double3 representing the transparency factor (1 = fully transparent, 0 = fully blocked).
     */
    private Double3 transparency(Intersection intersection, LightSource light) {
        Vector l = light.getL(intersection.point);
        Vector lightDirection = l.scale(-1);
        Ray lightRay = new Ray(intersection.point, lightDirection, intersection.normalBeforeHit);
        double lightDistance = light.getDistance(intersection.point);

        List<Intersection> intersections = scene.geometries.calculateIntersections(lightRay, lightDistance);
        if (intersections == null) return Double3.ONE;

        Double3 ktr = Double3.ONE;
        for (Intersection shadowIntersection : intersections) {
            ktr = ktr.product(shadowIntersection.geometry.getMaterial().kt);
            if (ktr.lowerThan(MIN_CALC_COLOR_K)) {
                return Double3.ZERO;
            }
        }
        return ktr;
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

    private Ray constructReflectedRay(Intersection intersection) {
        Vector v = intersection.rayDirection;
        Vector n = intersection.normalBeforeHit;
        Vector r = v.subtract(n.scale(2 * v.dotProduct(n)));
        return new Ray(intersection.point, r, n);
    }

    private Ray constructRefractedRay(Intersection intersection) {
        return new Ray(intersection.point, intersection.rayDirection, intersection.normalBeforeHit);
    }

    /**
     * Calculates the color at a single intersection by initiating recursive ray tracing.
     * Acts as the entry point for color computation from a specific ray intersection.
     *
     * @param intersection the closest intersection point
     * @param ray the original ray that hit this point
     * @return the final computed color
     */
    private Color calcColor(Intersection intersection, Ray ray) {
        intersection.rayDirection = ray.getDirection();
        return calcColor(intersection, MAX_CALC_COLOR_LEVEL, INITIAL_K);
    }

    /**
     * Recursively calculates the color at a given intersection, factoring in global and local lighting effects.
     * This method is called with decreasing depth (level) and adjusted attenuation factor (k) for realism.
     * It stops when the depth limit is reached or the contribution becomes negligible.
     *
     * @param intersection the intersection point
     * @param level current recursion depth
     * @param k current attenuation factor (reflection/refraction)
     * @return the total color calculated at the intersection point
     */
    private Color calcColor(Intersection intersection, int level, Double3 k) {
        if (level == 0 || k.lowerThan(MIN_CALC_COLOR_K) || !preprocessIntersection(intersection, intersection.rayDirection)) {
            return Color.BLACK;
        }

        Color ambientAndEmission = scene.ambientLight.getIntensity()
                .scale(intersection.geometry.getMaterial().ka)
                .add(intersection.geometry.getEmission());

        Color localEffects = calcColorLocalEffects(intersection);
        Color globalEffects = calcGlobalEffects(intersection, level, k);

        return ambientAndEmission.add(localEffects).add(globalEffects.scale(0.3));
    }
    /**
     * Calculates the local color effects at a given intersection point.
     * This includes the diffuse and specular lighting from all light sources,
     * while also considering transparency (partial shadows).
     *
     * @param intersection The intersection point on a geometry.
     * @return The resulting color from local lighting effects at the point.
     */
    private Color calcColorLocalEffects(Intersection intersection) {
        Color color = Color.BLACK;

        for (LightSource lightSource : scene.lights) {
            if (!setLightSource(intersection, lightSource))
                continue;

            Double3 ktr = transparency(intersection, lightSource);
            if (ktr.lowerThan(MIN_CALC_COLOR_K))
                continue;

            Color iL = lightSource.getIntensity(intersection.point).scale(ktr);
            color = color.add(
                    iL.scale(calcDiffusive(intersection)),
                    iL.scale(calcSpecular(intersection))
            );
        }
        return color;
    }
    /**
     * Calculates the global lighting effects at a given intersection point.
     * This includes reflection and refraction (mirror and transparent effects).
     *
     * @param intersection The point where a ray hit a geometry.
     * @param level        The current recursion depth (limits how far reflections/refractions go).
     * @param k            The accumulated attenuation factor (light reduction from previous steps).
     * @return The resulting color from reflection and refraction at the point.
     */
    private Color calcGlobalEffects(Intersection intersection, int level, Double3 k) {
        Vector normal = intersection.normalBeforeHit;
        Ray reflectedRay = constructReflectedRay(intersection);
        Ray refractedRay = constructRefractedRay(intersection);

        Material material = intersection.geometry.getMaterial();

        Color reflectedColor = calcGlobalEffect(reflectedRay, level, k, material.kr);
        Color refractedColor = calcGlobalEffect(refractedRay, level, k, material.kt);

        return reflectedColor.add(refractedColor);
    }

    private Color calcGlobalEffect(Ray ray, int level, Double3 k, Double3 kx) {
        Intersection intersection = findClosestIntersection(ray);
        if (intersection == null) {
            return scene.background;
        }

        intersection.rayDirection = ray.getDirection();

        return calcColor(intersection, level - 1, k.product(kx));
    }
}
