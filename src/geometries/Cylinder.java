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
    private final double height;

    /**
     * Constructor for Cylinder.
     *
     * @param height the height of the cylinder
     * @param radius the radius of the tube
     * @param ray the ray representing the axis of the tube
     */
    public Cylinder(double height, double radius, Ray ray) {
        super(radius, ray);
        this.height = height;
    }

    /**
     * Get the height of the cylinder.
     *
     * @return the height
     */
    public double getHeight() {
        return height;
    }

    /**
     * Returns the normal vector at a given point on the cylinder surface.
     * Distinguishes between side surface and bases for accurate normal calculation.
     *
     * @param point the point on the surface
     * @return the normal vector
     */
    @Override
    public Vector getNormal(Point point) {
        Point p0 = axis.getPoint(0);
        Vector dir = axis.getDirection();

        // Calculate projection of point onto axis
        Vector pointToP0;
        try {
            pointToP0 = point.subtract(p0);
        } catch (IllegalArgumentException e) {
            // Point is at p0, return opposite direction
            return dir.scale(-1);
        }

        double projection = pointToP0.dotProduct(dir);

        // Check if point is on bottom base
        if (Util.isZero(projection)) {
            return dir.scale(-1);
        }

        // Check if point is on top base
        if (Util.isZero(projection - height)) {
            return dir;
        }

        // Point is on the side surface - use tube's normal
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
                return Util.alignZero(projection) < 0 || Util.alignZero(projection - height) > 0;
            });
        }

        // Check for intersections with the bases
        Vector v = axis.getDirection();
        Point p0 = axis.getPoint(0);
        Point pTop = p0.add(v.scale(height));

        double denom = v.dotProduct(ray.getDirection());
        if (!Util.isZero(denom)) {
            // Bottom base intersection
            double tBottom = v.dotProduct(p0.subtract(ray.getPoint(0))) / denom;
            if (tBottom > 0 && Util.alignZero(tBottom - maxDistance) <= 0) {
                Point p = ray.getPoint(tBottom);
                if (p.subtract(p0).lengthSquared() <= radius * radius) {
                    intersections.add(new Intersection(p, this));
                }
            }

            // Top base intersection
            double tTop = v.dotProduct(pTop.subtract(ray.getPoint(0))) / denom;
            if (tTop > 0 && Util.alignZero(tTop - maxDistance) <= 0) {
                Point p = ray.getPoint(tTop);
                if (p.subtract(pTop).lengthSquared() <= radius * radius) {
                    intersections.add(new Intersection(p, this));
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