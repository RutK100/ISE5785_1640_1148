package geometries;

import primitives.Point;
import primitives.Ray;
import primitives.Util;
import primitives.Vector;

import java.util.LinkedList;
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
        Vector v = axis.getDirection();
        Point p0 = axis.getPoint(0);
        Vector pToPoint = point.subtract(p0);
        double t = Util.alignZero(pToPoint.dotProduct(v));
        Point o = t == 0 ? p0 : p0.add(v.scale(t));
        return point.subtract(o).normalize();
    }

    /**
     * Placeholder for intersection calculation logic.
     *
     * @param ray the ray to intersect with
     * @param maxDistance the maximum distance to consider
     * @return list of intersections (currently null)
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        return null;
    }

    /**
     * Returns the axis ray of the tube.
     *
     * @return the axis ray
     */
    public Ray getAxis() {
        return axis;
    }

    /**
     * Calculates the intersections between the ray and the infinite tube.
     *
     * @param ray the ray to intersect with
     * @return list of intersections or null if none
     */
//    @Override
//    public List<Intersection> calculateIntersectionsHelper(Ray ray) {
//        Point p0 = ray.getPoint(0);
//        Vector v = ray.getDirection();
//        Point pa = axis.getPoint(0);
//        Vector va = axis.getDirection();
//
//        Vector deltaP = p0.subtract(pa);
//
//        Vector vVa = v.subtract(va.scale(v.dotProduct(va)));
//        Vector deltaPVa = deltaP.subtract(va.scale(deltaP.dotProduct(va)));
//
//        double a = vVa.lengthSquared();
//        double b = 2 * vVa.dotProduct(deltaPVa);
//        double c = deltaPVa.lengthSquared() - radius * radius;
//
//        double discriminant = Util.alignZero(b * b - 4 * a * c);
//        if (discriminant <= 0) return null;
//
//        double sqrtD = Math.sqrt(discriminant);
//        double t1 = Util.alignZero((-b - sqrtD) / (2 * a));
//        double t2 = Util.alignZero((-b + sqrtD) / (2 * a));
//
//        List<Intersection> result = new LinkedList<>();
//
//        if (t1 > 0) {
//            result.add(new Intersection( ray.getPoint(t1),this));
//        }
//        if (t2 > 0) {
//            result.add(new Intersection(ray.getPoint(t2),this));
//        }
//
//        return result.isEmpty() ? null : result;
//    }

}
