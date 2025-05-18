package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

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

    @Override
    protected List<Intersection> calculateIntersectionsHelper(Ray ray) {
        List<Intersection> intersections = plane.calculateIntersectionsHelper(ray);

        if (intersections == null)
            return null;// there is no intersection point
        // if the list isn't empty check if the point is on the triangle;
        Point p0 = ray.getHead();
        Vector v = ray.getDirection();
        Vector v1 = vertices.get(0).subtract(p0);
        Vector v2 = vertices.get(1).subtract(p0);
        Vector v3 = vertices.get(2).subtract(p0);
        double t1 = v.dotProduct(v1.crossProduct(v2).normalize());
        if (isZero(t1))// if it is zero -no intersection and return.
            return null;
        double t2 = v.dotProduct(v2.crossProduct(v3).normalize());
        if (isZero(t2))
            return null;
        double t3 = v.dotProduct(v3.crossProduct(v1).normalize());
        // if all positive or negative so the point is on the triangle.
        if ((t1 > 0 && t2 > 0 && t3 > 0) || (t1 < 0 && t2 < 0 && t3 < 0))
            return List.of( new Intersection(intersections.getFirst().point,this));
        return null;// no intersection.
        // return super.findIntersections(ray);
    }
}
