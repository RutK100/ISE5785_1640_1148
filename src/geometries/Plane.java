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
public class Plane implements Geometry {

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
    Plane(Point point, Vector vector) {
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
           this.normal=vector1.crossProduct(vector2).normalize();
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

    @Override
    public List<Point> findIntersections(Ray ray) {
            Vector QP0;// Q-P0
            try {
                // check if the ray start in the plane
                QP0 = q.subtract(ray.getHead());
            } catch (IllegalArgumentException ex) {
                return null;// The ray start in the plane
            }
            double numerator = alignZero(normal.dotProduct(QP0));
            double denominator = alignZero(normal.dotProduct(ray.getDirection()));
            // if the ray start at the plane or parallel to the plane or composed in the
            // plane there is no intersection point
            if (isZero(numerator) || isZero(denominator))
                return null;
            double t = alignZero(numerator / denominator);
            if (t > 0)
                return List.of(ray.getPoint(t));
            return null;
        }
    }

