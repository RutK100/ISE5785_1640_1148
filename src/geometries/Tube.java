package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

/**
 * Class representing a tube, which is a type of radial geometry.
 */
public class Tube extends RadialGeometry {

    /**
     * The axis ray of the tube.
     */
    protected Ray axis;

    /**
     * The radius of the tube.
     */
    protected RadialGeometry radius;

    /**
     * Constructor for Tube.
     *
     * @param num the radius of the tube
     * @param r the axis ray of the tube
     */
    public Tube(double num, Ray r) {
        super(num);
        this.axis = r;
    }

    /**
     * Method to get the normal vector at a given point on the tube.
     *
     * @param p the point on the tube where the normal is calculated
     * @return the normal vector at the given point
     */
    public Vector getNormal(Point p) {
        return null;
    }
}