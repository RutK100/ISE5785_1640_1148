package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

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

    @Override
    public List<Point> findIntersections(Ray ray) {
        return null;
    }
}