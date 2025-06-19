package geometries;

import primitives.*;

import java.util.LinkedList;
import java.util.List;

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
     * Get the height of the cylinder.
     *
     * @return the height
     */
    public double getHeight() {
        return hight;
    }

    /**
     * Returns the normal vector at a given point on the cylinder surface.
     * This is a placeholder implementation that simply defers to the tube's normal.
     * For more accurate shading, this should distinguish between side and base.
     *
     * @param point the point on the surface
     * @return the normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        return super.getNormal(point);
    }


    /**
     * Calculate intersections with a finite cylinder (not just the infinite tube).
     *
     * @param ray the ray to intersect with
     * @param maxDistance the max distance for valid intersections
     * @return list of intersections, or null if none
     */
    @Override
    public List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersection> intersections = super.calculateIntersectionsHelper(ray, maxDistance);
        if (intersections == null) {
            intersections = new LinkedList<>();
        } else {
            // Filter points that are within the finite height of the cylinder
            intersections.removeIf(i -> {
                double projection = i.point.subtract(axis.getPoint(0)).dotProduct(axis.getDirection());
                return Util.alignZero(projection) < 0 || Util.alignZero(projection - hight) > 0;
            });
        }

        // Check for intersections with the bases
        Vector v = axis.getDirection();
        Point p0 = axis.getPoint(0);
        Point pTop = p0.add(v.scale(hight));

        double denom = v.dotProduct(ray.getDirection());
        if (!Util.isZero(denom)) {
            double tBottom = v.dotProduct(p0.subtract(ray.getPoint(0))) / denom;
            if (tBottom > 0 && Util.alignZero(tBottom - maxDistance) <= 0) {
                Point p = ray.getPoint(tBottom);
                if (p.subtract(p0).lengthSquared() <= radius * radius) {
                    intersections.add(new Intersection(p,this));
                }
            }

            double tTop = v.dotProduct(pTop.subtract(ray.getPoint(0))) / denom;
            if (tTop > 0 && Util.alignZero(tTop - maxDistance) <= 0) {
                Point p = ray.getPoint(tTop);
                if (p.subtract(pTop).lengthSquared() <= radius * radius) {
                    intersections.add(new Intersection(p,this));
                }
            }
        }

        return intersections.isEmpty() ? null : intersections;
    }




    /**
     * Sets the material of the cylinder.
     *
     * @param material the material to set
     * @return the cylinder itself
     */
    @Override
    public Cylinder setMaterial(Material material) {
        super.setMaterial(material);
        return this;
    }


    /**
     * Sets the emission color of the cylinder.
     *
     * @param emission the emission color
     * @return the cylinder itself
     */
    @Override
    public Cylinder setEmission(Color emission) {
        super.setEmission(emission);
        return this;
    }

}
