package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.ArrayList;
import java.util.List;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

/**
 * Abstract class representing a sphere in 3D space.
 */
public class Sphere extends RadialGeometry {

    /**
     * The center point of the sphere.
     */
    private final Point center;

    /**
     * Constructor for Sphere.
     *
     * @param radius the radius of the sphere
     * @param point the center point of the sphere
     */
    public Sphere(double radius, Point point) {
        super(radius);
        this.center = point;
    }

    /**
     * Method to get the normal vector at a given point on the sphere.
     *
     * @return the normal vector at the given point .
     */
    @Override
    public Vector getNormal(Point point) {

        return (point.subtract(center)).normalize();
    }

    /**
     * Calculates the intersection points of a ray with a sphere,
     * considering only points up to a maximum distance from the ray's origin.
     *
     * @param ray the ray to intersect with the sphere
     * @param maxDistance the maximum distance from the ray's origin to consider intersections
     * @return a list of intersection points within the given distance, or null if none are found
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        Vector u;
        try {
            u = center.subtract(ray.getPoint(0)); // o - p0
        } catch (IllegalArgumentException e) {
            // If the ray starts at the center of the sphere
            return alignZero(radius - maxDistance) <= 0
                    ? List.of(new Intersection(ray.getPoint(radius), this))
                    : null;
        }

        double tm = alignZero(ray.getDirection().dotProduct(u));
        double dSquared = alignZero(u.lengthSquared() - tm * tm);
        double radiusSquared = alignZero(radius * radius);

        if (dSquared > radiusSquared) {
            return null;
        }

        if (alignZero(dSquared - radiusSquared) == 0) {
            return null;
        }

        double th = Math.sqrt(radiusSquared - dSquared);
        double t1 = alignZero(tm + th);
        double t2 = alignZero(tm - th);

        List<Intersection> intersections = new ArrayList<>();

        if (t1 > 0 && alignZero(t1 - maxDistance) <= 0) {
            intersections.add(new Intersection(ray.getPoint(t1), this));
        }
        if (t2 > 0 && t1 != t2 && alignZero(t2 - maxDistance) <= 0) {
            intersections.add(new Intersection(ray.getPoint(t2), this));
        }

        return intersections.isEmpty() ? null : intersections;
    }




}