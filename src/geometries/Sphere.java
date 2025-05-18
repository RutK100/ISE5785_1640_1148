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
     * Finds the intersection points of a ray with a sphere.
     * <p>
     * This method calculates the points where a given ray intersects with the sphere centered at the "center"
     * with a specified radius. If no intersection is found, the method returns null.
     * If the ray starts at the center of the sphere, it will return a point on the sphere's surface.
     *
     * @param ray the ray to check for intersections
     * @return a list of intersection points, or null if no intersections are found
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray) {
        Vector u;
        try {
            u = center.subtract(ray.getHead()); // o - p0
        } catch (IllegalArgumentException e) {
            // If the ray starts at the center of the sphere
            return List.of(new Intersection(ray.getPoint(radius), this)); // A point on the sphere
        }

        double tm = alignZero(ray.getDirection().dotProduct(u)); // tm is the projection of vector u onto the ray's direction
        double dSquared = alignZero(u.lengthSquared() - tm * tm); // The squared distance from the ray to the center of the sphere
        if (dSquared > radius * radius) {
            return null; // If the distance is greater than the radius of the sphere, no intersection
        }

        double d = Math.sqrt(dSquared); // The distance from the ray to the center of the sphere
        double th = Math.sqrt(radius * radius - d * d); // The length of the intersection segment

        double t1 = tm + th; // The first intersection
        double t2 = tm - th; // The second intersection

        List<Intersection> intersections = new ArrayList<>();

        if (t1 > 0) {
            intersections.add( new Intersection(ray.getPoint(t1),this)); // If the first intersection is positive, add it
        }
        if (t2 > 0 && t1 != t2) { // If the second intersection is positive, add it (and it's different from the first one)
            intersections.add(new Intersection(ray.getPoint(t2), this));
        }

        return intersections.isEmpty() ? null : intersections; // If no intersections, return null
    }



}