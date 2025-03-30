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
    private final double hight;

    /**
     * Constructor for Cylinder.
     *
     * @param hight the height of the cylinder
     * @param num the radius of the tube
     * @param ray the ray representing the axis of the tube
     */
    public Cylinder(double hight, double num, Ray ray) {
        super(num, ray);
        this.hight = hight;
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
