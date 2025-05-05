package geometries;

import primitives.Point;
import primitives.Ray;

import java.util.LinkedList;
import java.util.List;

/**
 * A collection of intersectable geometries.
 */
public class Geometries implements Intersectable {
    private List<Intersectable> _geometries = new LinkedList<>();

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
            _geometries.add(geo);
        }
    }

        @Override
        public List<Point> findIntersections(Ray ray) {
            List<Point> intersections = new LinkedList<>();

            // Iterate over all geometries in the collection and add their intersections to the list
            for (Intersectable geometry : _geometries) {
                List<Point> geoIntersections = geometry.findIntersections(ray);

                if (geoIntersections != null) {
                    intersections.addAll(geoIntersections);
                }
            }

            // Return the list of all intersection points found
            return intersections.isEmpty() ? null : intersections;
        }

    }
