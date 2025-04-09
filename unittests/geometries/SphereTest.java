package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link geometries.Sphere} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class SphereTest {

    /**
     * Test method for testGetNormal(){@link geometries.Sphere#getNormal(Point point)}.
     */
    @Test
    void testGetNormal() {
        Point center=new Point(0,0,0);
        Sphere sphere=new Sphere( 4.0,center);

        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(0, 0, 1), sphere.getNormal(new Point(0, 0, 4)),"sphere's normal wrong");
    }
    /** A point used in some tests */
    private final Point p001 = new Point(0, 0, 1);
    /** A point used in some tests */
    private final Point p100 = new Point(1, 0, 0);
    /** A vector used in some tests */
    private final Vector v001 = new Vector(0, 0, 1);
    /**
     * Test method for {@link geometries.Sphere#findIntersections(primitives.Ray)}.
     */
    @Test
    void testFindIntersections() {

            Sphere sphere = new Sphere( 1d,p100);
            final Point gp1 = new Point(0.0651530771650466, 0.355051025721682, 0);
            final Point gp2 = new Point(1.53484692283495, 0.844948974278318, 0);
            final var exp = List.of(gp1, gp2);
            final Vector v310 = new Vector(3, 1, 0);
            final Vector v110 = new Vector(1, 1, 0);
            final Point p01 = new Point(-1, 0, 0);
            // ============ Equivalence Partitions Tests ==============
            // TC01: Ray's line is outside the sphere (0 points)
            assertNull(sphere.findIntersections(new Ray( v110,p01)), "Ray's line out of sphere");
            // TC02: Ray starts before and crosses the sphere (2 points)
            final var result1 = sphere.findIntersections(new Ray( v310,p01));
            assertNotNull(result1, "Can't be empty list");
            assertEquals(2, result1.size(), "Wrong number of points");
            assertEquals(exp, result1, "Ray crosses sphere");

        // TC03: Ray starts inside the sphere (1 point)
        Ray rayInside = new Ray(new Vector(1, 0, 0),new Point(1, 0.5, 0));
        var result2 = sphere.findIntersections(rayInside);
        assertNotNull(result2, "Ray starts inside - should hit once");
        assertEquals(1, result2.size(), "Ray starts inside sphere - wrong number of points");

        // TC04: Ray starts after the sphere (0 points)
        Ray rayAfter = new Ray( new Vector(1, 0, 0),new Point(3, 0, 0));
        assertNull(sphere.findIntersections(rayAfter), "Ray starts after sphere - should not hit");
    }


    //check length
}