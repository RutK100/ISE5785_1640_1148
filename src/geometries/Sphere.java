package geometries;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract class representing a sphere in 3D space.
 */
public abstract class Sphere extends RadialGeometry {

    /**
     * The center point of the sphere.
     */
    private final Point center;

    /**
     * Constructor for Sphere.
     *
     * @param radius the radius of the sphere
     * @param p the center point of the sphere
     */
    public Sphere(double radius, Point p) {
        super(radius);
        this.center = p;
    }

    /**
     * Method to get the normal vector at a given point on the sphere.
     *
     * @return the normal vector at the given point .
     */
    public Vector getNormal() {
        return null;
    }
}