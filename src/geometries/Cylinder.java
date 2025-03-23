package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Class representing a cylinder, which is a type of tube with a specific height.
 */
public class Cylinder extends Tube {

    /**
     * The height of the cylinder.
     */
    private final double height;

    /**
     * Constructor for Cylinder.
     *
     * @param h the height of the cylinder
     * @param num the radius of the tube
     * @param r the ray representing the axis of the tube
     */
    public Cylinder(double h, double num, Ray r) {
        super(num, r);
        height = h;
    }

    /**
     * Method to get the normal vector at a given point on the cylinder.
     *
     * @return the normal vector at the given point
     */
    public Vector getNormal() {
        return null;
    }
}
