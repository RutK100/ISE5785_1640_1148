package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.List;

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
     * @param skalar the radius of the tube
     * @param ray the axis ray of the tube
     */
    public Tube(double skalar, Ray ray) {
        super(skalar);
        this.axis = ray;
    }

    /**
     * Method to get the normal vector at a given point on the tube.
     *
     * @param point the point on the tube where the normal is calculated
     * @return the normal vector at the given point
     */

    @Override
    public Vector getNormal(Point point) {

        Vector pMinusP0 = point.subtract(axis.getPoint(0));
        double t = pMinusP0.dotProduct(axis.getDirection());
        return point.subtract(axis.getPoint(t)).normalize();

    }


    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray,double maxDistance) {
        return null;
    }
}