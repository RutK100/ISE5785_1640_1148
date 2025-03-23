package geometries;

import primitives.Point;
import primitives.Vector;

/**
 * Class representing a plane in 3D space.
 */
public class Plane {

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
     * @param p the point on the plane
     * @param v the normal vector to the plane
     */
    Plane(Point p, Vector v) {
        this.q = p;
        Vector newV = v.normalize();
        this.normal = newV;
    }

    /**
     * Constructor for Plane using three points on the plane.
     *
     * @param p1 the first point on the plane
     * @param p2 the second point on the plane
     * @param p3 the third point on the plane
     */
    Plane(Point p1, Point p2, Point p3) {
        this.q = p1;
        this.normal = null;
        /**
         * Vector v1 = p2.subtract(p1);
         * Vector v2 = p3.subtract(p1);
         * this.normal = v1.crossProduct(v2).normalize();
         */
    }

    /**
     * Method to get the normal vector at a given point on the plane.
     *
     * @param point the point on the plane where the normal is calculated
     * @return the normal vector at the given point
     */
    public Vector getNormal(Point point) {
        return normal;
    }
}