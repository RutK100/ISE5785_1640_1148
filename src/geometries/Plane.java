package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

/**
 * Class representing a plane in 3D space.
 */
public class Plane extends Geometry {

    /**
     * A point on the plane.
     */
    private final Point q;

    /**
     * The normal vector to the plane.
     */
    private final Vector normal;

    /**
     * Constructor for Plane using a point and a normal vector.
     *
     * @param point  the point on the plane
     * @param vector the normal vector to the plane
     */
    public Plane(Point point, Vector vector) {
        this.q = point;
        this.normal = vector.normalize();
    }

    /**
     * Constructor for Plane using three points on the plane.
     *
     * @param p1 the first point on the plane
     * @param p2 the second point on the plane
     * @param p3 the third point on the plane
     */
    Plane(Point p1, Point p2, Point p3) {
        Vector vector1 = p2.subtract(p1);
        Vector vector2 = p3.subtract(p1);
        this.normal = vector1.crossProduct(vector2).normalize();
        this.q = p1;
    }

    /**
     * Vector v1 = p2.subtract(p1);
     * Vector v2 = p3.subtract(p1);
     * this.normal = v1.crossProduct(v2).normalize();
     */


    /**
     * Method to get the normal vector at a given point on the plane.
     */

    @Override
    public Vector getNormal(Point point) {
        return normal;
    }

    /**
     * Calculates intersection between the plane and a given ray,
     * only if the intersection point is within the specified maximum distance.
     *
     * @param ray the ray to intersect with the plane
     * @param maxDistance the maximum allowed distance from the ray's origin
     * @return list with one intersection if within range, or null if none
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        Vector QP0; // Vector from ray start to plane point

        try {
            QP0 = q.subtract(ray.getPoint(0));
        } catch (IllegalArgumentException ex) {
            return null; // Ray starts on the plane
        }

        double numerator = alignZero(normal.dotProduct(QP0));
        double denominator = alignZero(normal.dotProduct(ray.getDirection()));

        // Ray is parallel or lies in the plane — no intersection
        if (isZero(numerator) || isZero(denominator))
            return null;

        double t = alignZero(numerator / denominator);

        // Only add if t is in front of ray and within max distance
        if (t > 0 && alignZero(t - maxDistance) <= 0)
            return List.of(new Intersection(ray.getPoint(t), this));

        return null;
    }

}

