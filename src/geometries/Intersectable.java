package geometries;

import lighting.LightSource;
import primitives.Material;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;
import java.util.Objects;

public abstract class Intersectable {

    public final List<Point> findIntersections(Ray ray)
    {
        var list = calculateIntersections(ray);
        return list == null ? null : list.stream().map(intersection -> intersection.point).toList();
    }
    protected abstract List<Intersection>calculateIntersectionsHelper(Ray ray);

    public final List<Intersection> calculateIntersections(Ray ray)
    {
        return calculateIntersectionsHelper(ray);
    }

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
            if(geometry== null)
            {
                throw new IllegalArgumentException("geometry cannot be null");
            }
            this.geometry=geometry;
            this.material=geometry.getMaterial();
            this.point=point;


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
