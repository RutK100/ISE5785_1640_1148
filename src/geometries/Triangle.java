package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static primitives.Util.alignZero;
import static primitives.Util.isZero;

/**
 * Class representing a triangle, which is a type of polygon.
 */
public class Triangle extends Polygon
{

    //constructor of tringle
    public Triangle(Point point1, Point point2, Point point3)
    {
        super(point1, point2, point3);
    }

    /**
     * Calculates intersection between the triangle and a given ray,
     * only if the intersection point lies inside the triangle and within the max distance.
     *
     * @param ray the ray to intersect with the triangle
     * @param maxDistance the maximum allowed distance from the ray's origin
     * @return list with one intersection if valid and within range, or null
     */
    @Override
    protected List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersection> intersections = plane.calculateIntersectionsHelper(ray, maxDistance);
        if (intersections == null)
            return null; // No intersection with the plane

        // Check if the point lies inside the triangle
        Point p0 = ray.getPoint(0);
        Vector v = ray.getDirection();
        Vector v1 = vertices.get(0).subtract(p0);
        Vector v2 = vertices.get(1).subtract(p0);
        Vector v3 = vertices.get(2).subtract(p0);

        double t1, t2, t3;
        try {
            t1 = v.dotProduct(v1.crossProduct(v2).normalize());
            if (isZero(t1)) return null;

            t2 = v.dotProduct(v2.crossProduct(v3).normalize());
            if (isZero(t2)) return null;

            t3 = v.dotProduct(v3.crossProduct(v1).normalize());
        } catch (IllegalArgumentException e) {
            return null; // ray starts on the line of an edge
        }

        // If all signs are the same → point is inside the triangle
        if ((t1 > 0 && t2 > 0 && t3 > 0) || (t1 < 0 && t2 < 0 && t3 < 0)) {
            Point intersectionPoint = intersections.getFirst().point;
            double distance = intersectionPoint.distance(p0);
            if (alignZero(distance - maxDistance) <= 0) {
                return List.of(new Intersection(intersectionPoint, this));
            }
        }

        return null;
    }

}
