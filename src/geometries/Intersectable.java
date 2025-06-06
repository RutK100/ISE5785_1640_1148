package geometries;

import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;
import java.util.Objects;

public abstract class Intersectable {

    /**
     * Finds intersection points between the given ray and geometries.
     *
     * @param ray the ray to intersect with geometries
     * @return list of intersection points or null if none found
     */
    public final List<Point> findIntersections(Ray ray) {
        var list = calculateIntersections(ray);
        return list == null ? null : list.stream().map(intersection -> intersection.point).toList();
    }

    /**
     * Calculates all intersections between a ray and geometries
     * without limiting the distance (uses infinite distance).
     *
     * @param ray the ray to check for intersections
     * @return list of intersections or null if none
     */
    public final List<Intersection> calculateIntersections(Ray ray) {
        return calculateIntersections(ray, Double.POSITIVE_INFINITY);
    }

    /**
     * Calculates all intersections between a ray and geometries
     * within a given maximum distance.
     *
     * @param ray the ray to check for intersections
     * @param maxDistance maximum allowed distance for intersection points
     * @return list of intersections or null if none
     */
    public final List<Intersection> calculateIntersections(Ray ray, double maxDistance) {
        return calculateIntersectionsHelper(ray, maxDistance);
    }

    /**
     * Abstract method for implementing intersection logic in derived geometry classes.
     *
     * @param ray the ray to check for intersections
     * @param maxDistance maximum allowed distance for intersection points
     * @return list of intersections or null if none
     */
    protected abstract List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance);




    //the class------------------------------------------------------------------------------------
    public static class Intersection {
        public final Geometry geometry;
        public final Point point;
        /** Material properties at the intersection point */
        public final Material material;
        /** Direction vector of the incoming ray */
        public Vector rayDirection;
        /** Normal vector at the intersection point before hit */
        public Vector normalBeforeHit;
        /** Dot product between ray direction and normal vector */
        public double rayNormalDotProduct;
        /** Light source affecting this intersection point */
        public LightSource lightSource;
        /** Direction vector from light source to intersection point */
        public Vector lightDirection;
        /** Dot product between light direction and normal vector */
        public double lightNormalDotProduct;

        /**
         * constructor to init two filed
         * @params: new point and geometry
         */
        public Intersection (Point point, Geometry geometry)
        {
            this.point=point;
            this.geometry=geometry;
            if(geometry!=null) {
                this.material=geometry.getMaterial();

            }
            else {
                this.material=null;
            }
        }

        /**
         * @param o -the object to equals it
         * @return if the objects are equals or not
         */
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Intersection that = (Intersection) o;
            return Objects.equals(geometry, that.geometry) && Objects.equals(point, that.point);
        }
    } //end class
}
