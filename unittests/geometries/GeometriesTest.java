package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link geometries.Geometries} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class GeometriesTest {

    /**
     * Test method for Plane-cotor{@link geometries.Geometries#findIntersections(Ray)}}.
     */
    @Test
    void testFindIntersections() {
        // ============ Equivalence Partitions Tests ==============
        //create new geometries and check how many Intersections wuth the rays
        Triangle triangle = new Triangle(new Point(1, 0, 0), new Point(1, 3, 0),
                new Point(5, 0, 0));
        Sphere sphere = new Sphere(1,new Point(-2, 0, 0));
        Plane plane = new Plane(new Point(-6, -2, 0), new Vector(0, 0, 1));
        Geometries geometries = new Geometries(triangle, sphere, plane);
        List<Point> result = geometries.findIntersections(new Ray( new Vector(0, 0, -1),
                new Point(-2, 0, 3)));
        //TC01
        assertEquals(3, result.size(), "Wrong number of points");


        // =============== Boundary Values Tests ==================
        // TC11: checks find intersections on an empty collection
        Geometries geometries1 = new Geometries();
            assertEquals(null,geometries1.findIntersections(new Ray( new Vector(0, 1, 0),new Point(0, 2, 0))),
                    "geometries was not found as an empty collection");

        // TC12: no shape intersects with a body
            assertEquals(null,geometries.findIntersections(new Ray( new Vector(1, 0, 0),new Point(0, 0, 5))),
                "wrong Intersections found");

        // TC13: only one shape intersects
        Geometries geometries2 = new Geometries(triangle, sphere);
        List<Point> result2 = geometries2.findIntersections(new Ray(new Vector(0, 0, -1),
                new Point(-2, 0, 3)));
        assertEquals(2, result2.size(), "Wrong number of points");

        // TC14: all shapes intersects
        Geometries geometries3 = new Geometries(triangle, new Sphere(1,new Point(2, 0, 0)));
        List<Point> result3 = geometries3.findIntersections(new Ray(new Vector(0, 0, -1),
                new Point(2, 0.25, 4)));
        assertEquals(3, result3.size(), "Wrong number of points");
    }
}
