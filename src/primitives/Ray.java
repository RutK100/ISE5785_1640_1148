package primitives;

import java.util.List;
import geometries.Intersectable.Intersection;


import static primitives.Util.isZero;

/**
 * Class representing a ray in 3D space.
 */
public class Ray {
    public static final double DELTA = 0.1;

    /**
     * The starting point (head) of the ray.
     */
    private final Point head;

    /**
     * The direction vector of the ray.
     */
    private final Vector direction;

    /**
     * Constructor for Ray.
     *
     * @param dir the direction vector of the ray
     * @param point the starting point (head) of the ray
     */
    public Ray(Vector dir, Point point) {
        this.head = point;
        direction = dir.normalize();
    }
    
    /**
     * Construct a ray with a small shift along a normal to avoid self-intersection
     *
     * @param point  the point to start the ray from
     * @param direction the direction of the ray
     * @param normal the normal to use for shifting the origin
     */
    public Ray(Point point, Vector direction, Vector normal) {
        this.direction = direction.normalize();
        double dotProduct = normal.dotProduct(this.direction);
        Vector delta = normal.scale((dotProduct > 0 ? DELTA : -DELTA));
        this.head = point.add(delta);
    }


    public Vector getDirection() {return direction;}
    /**
     * Checks if this ray is equal to another object.
     *
     * @param obj the object to compare with
     * @return true if the object is a Ray with the same head and direction, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Ray otherRay)) return false;
        return this.head.equals(otherRay.head) && this.direction.equals(otherRay.direction);
    }

    /**
     * Returns a string representation of the ray.
     *
     * @return a string representation of the ray
     */
    @Override
    public String toString() {
        return null;
    }


    public Point getPoint(double t) {
        if (isZero(t))
            return head;
        return head.add(direction.scale(t));
    }

    public Object getPoint() {
        return null;
    }

    /**
     * Finds the closest point to the ray origin from a list of points.
     *
     * @param points list of points to check
     * @return the closest point to the ray's origin, or null if the list is empty or null
     */
    public Intersection findClosestIntersection(List<Intersection> points) {
        if (points == null || points.isEmpty()) {
            return null;
        }

        Intersection closestPoint = null;
        double minDistance = Double.POSITIVE_INFINITY;

        for (Intersection intersection : points) {
            double distance = intersection.point.distance(head);
            if (distance < minDistance) {
                minDistance = distance;
                closestPoint = intersection;
            }

        }

        return closestPoint;
    }

    public Point findClosestPoint(List<Point> points) {
        return points == null ? null
                : findClosestIntersection(points.stream().map(p -> new Intersection(p,null)).toList()).point;
    }
}