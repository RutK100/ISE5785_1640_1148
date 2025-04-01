package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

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
}