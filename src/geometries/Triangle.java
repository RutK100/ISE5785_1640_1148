package geometries;

import primitives.Point;
import primitives.Vector;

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

//    @Override
//    public Vector getNormal(Point point) {
//        return super.getNormal(point);
//    }
}
