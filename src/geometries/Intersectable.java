package geometries;

import primitives.Point;
import primitives.Ray;

import java.util.List;
import java.util.Objects;

public abstract class Intersectable {

    public List<Point> findIntersections(Ray ray)
    {
        var list = calculateIntersections(ray);
        return list == null ? null : list.stream().map(intersection -> intersection.point).toList();
    }
    protected List<Intersection>calculateIntersectionsHelper(Ray ray)
    {
         return null;
    }
    public final List<Intersection> calculateIntersections(Ray ray)
    {
        return calculateIntersectionsHelper(ray);
    }

    public static class Intersection {
        public final Geometry geometry;
        public final Point point;

        /**
         * constructor to init two filed
         * @params: new point and geometry
         */
        public Intersection (Point point, Geometry geometry)
        {
            this.geometry=geometry;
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
