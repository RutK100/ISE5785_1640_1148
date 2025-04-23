package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link geometries.Triangle} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class TriangleTest {

    /**
     * Test method for testGetNormal(){@link geometries.Triangle#getNormal(Point)}.
     */

    @Test
    public void testGetNormal() {

        //create 3 Point and make the Triangle
        Point p0 = new Point(1, 0, 0);
        Point p1 = new Point(0, 1, 0);
        Point p2 = new Point(0, 0, 1);
        Triangle triangle = new Triangle(p0, p1, p2);
        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(1, 1, 1).normalize(), triangle.getNormal(p1)
                , "Wrong normal to triangle");//check if the real normal are equal to the function getNormal


}
    /**
     * Test method for {@link Triangle#findIntersections(Ray)}.
     */
    @Test
    public void testFindIntersections() {
        Point x = new Point(0, 0, 0);
        Point y = new Point(0, 4, 0);
        Point z = new Point(3, 0, 0);
        Triangle triangle = new Triangle(x, y, z);

        // ============ Equivalence Partitions Tests ==============

        // TC01: the point is inside the triangle
        Point p1 = new Point(1, 1, 0);
        List<Point> result1 = triangle.findIntersections(new Ray(new Vector(0, 0, -1),
                new Point(1, 1, 1)));
        assertEquals(1, result1.size(), "Wrong number of points");
        assertEquals(List.of(p1), result1, "Ray crosses triangle");

        // TC02: the point is outside against edge
        assertNull(triangle.findIntersections(new Ray( new Vector(0, 0, -1),new Point(2, 3, 5))),
                "Ray's line out of plane");

        // TC03: the point is outside against vertex
        assertNull(triangle.findIntersections(new Ray( new Vector(0, 0, -1),new Point(-1, -0.5, 2))),
                "Ray's line out of plane");

        // =============== Boundary Values Tests ==================
        // TC11: the point is on edge
        assertNull(triangle.findIntersections(new Ray( new Vector(0, 0, -1),new Point(0, 3, 2))),
                "Ray's line out of plane");

        // TC12: the point is in vertex
        assertNull(triangle.findIntersections(new Ray( new Vector(0, 0, -1),new Point(3, 0, 2))),
                "Ray's line out of plane");

        // TC13: the point is on edge's continuation
        assertNull(triangle.findIntersections(new Ray( new Vector(0, 0, -1),new Point(5, -1, 2))),
                "Ray's line out of plane");

    }
}