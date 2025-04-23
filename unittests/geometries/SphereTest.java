package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link geometries.Sphere} class.
 *
 * @authors- Efrat Treistman, Rut Kalimi
 */
class SphereTest {

    /**
     * Test method for testGetNormal(){@link geometries.Sphere#getNormal(Point point)}.
     */
    @Test
    void testGetNormal() {
        Point center = new Point(0, 0, 0);
        Sphere sphere = new Sphere(4.0, center);

        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(0, 0, 1), sphere.getNormal(new Point(0, 0, 4)),
                "sphere's normal wrong");
    }

    /**
     * A point used in some tests
     */
    private final Point p001 = new Point(0, 0, 1);
    /**
     * A point used in some tests
     */
    private final Point p100 = new Point(1, 0, 0);
    /**
     * A vector used in some tests
     */
    private final Vector v001 = new Vector(0, 0, 1);

    /**
     * Test method for {@link geometries.Sphere#findIntersections(primitives.Ray)}.
     */
    @Test
    public void testFindIntersections() {
        Sphere sphere = new Sphere(1.0, new Point(1, 0, 0));

        // ============ Equivalence Partitions Tests ==============

        // TC01: Ray's line is outside the sphere (0 points)
        assertEquals(null,
                sphere.findIntersections(new Ray(new Vector(1, 1, 0), new Point(-1, 0, 0))),
                "Ray's line out of sphere");

        // TC02: Ray starts before and crosses the sphere (2 points)
        Point p1 = new Point(0.0651530771650466, 0.355051025721682, 0);
        Point p2 = new Point(1.53484692283495, 0.844948974278318, 0);
        List<Point> result = sphere.findIntersections(new Ray(new Vector(3, 1, 0),
                new Point(-1, 0, 0)));
        assertEquals(2, result.size(), "Wrong number of points");
        if (result.get(0).getd1() > result.get(1).getd1())
            result = List.of(result.get(1), result.get(0));
        assertEquals(List.of(p1, p2), result, "Ray crosses sphere");

        // TC03: Ray starts inside the sphere (1 point)
        // the intersection point that intersection is (2/3,2/3,2/3)
        assertEquals(List.of(new Point(2 / 3d, 2 / 3d, 2 / 3d)),
                sphere.findIntersections(new Ray(new Vector(1 / Math.sqrt(3),
                        1 / Math.sqrt(3), 1 / Math.sqrt(3)),
                        new Point(1 / 2d, 1 / 2d, 1 / 2d))),
                "Ray crosses sphere ");

        // TC04: Ray starts after the sphere (0 points)
        // check if the result list is null
        assertNull(sphere.findIntersections(new Ray(new Vector(1, 0, 0), new Point(2, 2, 2))),
                "Ray starts after the sphere");

        // =============== Boundary Values Tests ==================

        // **** Group 1: Ray's line crosses the sphere (but not the center)
        // TC11: Ray starts at sphere and goes inside (1 points)
        assertEquals(List.of(new Point(2, 0, 0)),
                sphere.findIntersections(new Ray(new Vector(1, -1, 0), new Point(1, 1, 0))),
                "ray from sphere goes inside");
        // TC12: Ray starts at sphere and goes outside (0 points)
        assertNull(
                sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, -1, 0))),
                "Ray from sphere goes outside");

        // **** Group 2: Ray's line goes through the center
        // TC21: Ray starts before the sphere (2 points)
        result = sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, 3, 0)));
        // check if there is more then 2 points or less.
        assertEquals(2, result.size(), "Wrong number of points");
        // Sort the points according to y, that we can equal between the points
        // correctly.
        if (result.get(0).getd2() > result.get(1).getd2())
            result = List.of(result.get(1), result.get(0));
        assertEquals(List.of(new Point(1, -1, 0), new Point(1, 1, 0)), result,
                "Ray starts before the sphere through the center");

        // TC22: Ray starts at sphere and goes inside (1 points)
        assertEquals(List.of(new Point(1, -1, 0)),
                sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, 1, 0))),
                "Ray starts at sphere and goes inside through the center");

        // TC23: Ray starts inside (1 points)
        assertEquals(List.of(new Point(1, -1, 0)),
                sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, 0.5, 0))),
                "Ray starts inside through the center");

        // TC24: Ray starts at the center (1 points)
        assertEquals(List.of(new Point(1, 1, 0)),
                sphere.findIntersections(new Ray(new Vector(0, 1, 0), new Point(1, 0, 0))),
                "Ray starts at the center");

        // TC25: Ray starts at sphere and goes outside (0 points)
        assertNull(sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, -1, 0))),
                "Ray from sphere goes outside");
        // TC26: Ray starts after sphere (0 points)
        assertNull(sphere.findIntersections(new Ray(new Vector(0, -1, 0), new Point(1, -2, 0))),
                "Ray after sphere goes outside");

        // **** Group 3: Ray's line is tangent to the sphere (all tests 0 points)
        // TC31: Ray starts before the tangent point
        assertNull(sphere.findIntersections(new Ray(new Vector(1, 0, 0), new Point(0, -1, 0))),
                "Ray starts before the tangent point ");

        // TC32: Ray starts at the tangent point
        assertNull(sphere.findIntersections(new Ray(new Vector(1, 0, 0), new Point(1, -1, 0))),
                "Ray starts  at the tangent point ");
        // TC33: Ray starts after the tangent point
        assertNull(sphere.findIntersections(new Ray(new Vector(1, 0, 0), new Point(2, -1, 0))),
                "Ray starts  after the tangent point");

        // **** Group 4: Special cases
        // TC41: Ray's line is outside, ray is orthogonal to ray start to sphere's
        // center line
        assertNull(sphere.findIntersections(new Ray(new Vector(0, 0, 1), new Point(2, 0, 0))),
                "ray is orthogonal to ray start to sphere's center line");

        // TC42:Ray's starts inside , is orthogonal to ray start to sphere's center line
        // assertNull(sphere.findIntersections(new Ray(new Vector(0, 1, 0), new Point(1.5, 0, 0))),
        //    "Ray starts inside the sphere and is orthogonal to center line");


    }
}