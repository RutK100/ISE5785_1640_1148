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
     * @param radius the radius of the tube
     * @param ray the axis ray of the tube
     */
    public Tube(double radius, Ray ray) {
        super(radius);
        this.axis = ray;
    }

    public Vector getNormal(Point point) {
        Vector v = axis.getDirection();
        Point p0 = axis.getPoint(0);

        try {
            Vector pToPoint = point.subtract(p0);
            double t = Util.alignZero(pToPoint.dotProduct(v));
            Point o = t == 0 ? p0 : p0.add(v.scale(t));

            Vector normal = point.subtract(o);
            if (normal.length() == 0) {
                return new Vector(1, 0, 0); // וקטור ברירת מחדל
            }
            return normal.normalize();
        } catch (IllegalArgumentException e) {
            return new Vector(0, 1, 0); // וקטור ברירת מחדל במקרה של שגיאה
        }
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
     * @param maxDistance the maximum distance to consider
     * @return list of intersections or null if none
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        Point p0 = ray.getPoint(0); // תיקון: הסרת הפרמטר 0
        Vector v = ray.getDirection();
        Point pa = axis.getPoint(0); // תיקון: הסרת הפרמטר 0
        Vector va = axis.getDirection();

        // Handle case where ray starts at axis point
        Vector deltaP;
        try {
            deltaP = p0.subtract(pa);
        } catch (IllegalArgumentException e) {
            // Ray starts at axis point - special case
            deltaP = null;
        }

        // Calculate components perpendicular to axis
        Vector vVa;
        try {
            double vDotVa = v.dotProduct(va);
            vVa = vDotVa == 0 ? v : v.subtract(va.scale(vDotVa));
        } catch (IllegalArgumentException e) {
            // Ray is parallel to axis - no intersections
            return null;
        }

        Vector deltaPVa = null;
        if (deltaP != null) {
            try {
                double deltaPDotVa = deltaP.dotProduct(va);
                deltaPVa = deltaPDotVa == 0 ? deltaP : deltaP.subtract(va.scale(deltaPDotVa));
            } catch (IllegalArgumentException e) {
                // deltaP is parallel to axis
                deltaPVa = null;
            }
        }

        double a = vVa.lengthSquared();
        if (Util.isZero(a)) {
            // Ray is parallel to axis - no intersections
            return null;
        }

        double b = deltaPVa != null ? 2 * vVa.dotProduct(deltaPVa) : 0;
        double c = (deltaPVa != null ? deltaPVa.lengthSquared() : 0) - radius * radius;

        double discriminant = Util.alignZero(b * b - 4 * a * c);
        if (discriminant <= 0) return null;

        double sqrtD = Math.sqrt(discriminant);
        double t1 = Util.alignZero((-b - sqrtD) / (2 * a));
        double t2 = Util.alignZero((-b + sqrtD) / (2 * a));

        List<Intersection> result = new LinkedList<>();

        if (t1 > 0 && Util.alignZero(t1 - maxDistance) <= 0) {
            result.add(new Intersection(ray.getPoint(t1), this));
        }
        if (t2 > 0 && Util.alignZero(t2 - maxDistance) <= 0) {
            result.add(new Intersection(ray.getPoint(t2), this));
        }

        return result.isEmpty() ? null : result;
    }
}