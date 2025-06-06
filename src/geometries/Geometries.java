package geometries;

import primitives.Point;
import primitives.Ray;

import java.util.LinkedList;
import java.util.List;

/**
 * A collection of intersectable geometries.
 */
public class Geometries extends Intersectable {
    private List<Intersectable> geometriesList = new LinkedList<>();

    /**
     * Default constructor that creates an empty geometries list.
     */
    public Geometries() {}

    /**
     * Constructor that adds multiple geometries to the list.
     *
     * @param geometries geometries to add
     */
    public Geometries(Intersectable... geometries) {
        add(geometries);
    }

    /**
     * Adds one or more geometries to the collection.
     *
     * @param geometries geometries to add
     */
    public void add(Intersectable... geometries) {
        for (Intersectable geo : geometries) {
            geometriesList.add(geo);
        }
    }

    /**
     * Calculates all intersection points between a ray and all geometries in this collection,
     * but only includes intersections within the given maximum distance.
     *
     * @param ray the ray to intersect with the geometries
     * @param maxDistance the maximum allowed distance from the ray origin
     * @return list of intersections within range, or null if none
     */
    @Override
    protected List<Intersection> calculateIntersectionsHelper(Ray ray, double maxDistance) {
        List<Intersection> intersections = new LinkedList<>();

        for (Intersectable geometry : geometriesList) {
            List<Intersection> geoIntersections = geometry.calculateIntersections(ray, maxDistance);
            if (geoIntersections != null) {
                intersections.addAll(geoIntersections);
            }
        }

        return intersections.isEmpty() ? null : intersections;
    }


}
