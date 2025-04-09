package geometries;
import org.junit.jupiter.api.Test;
import primitives.Double3;
import primitives.Point;
import primitives.Vector;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link geometries.Plane} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class PlaneTest {

    Point point1 = new Point(1, 0, 0);
    Point point2 = new Point(0, 1, 0);
    Point point3 = new Point(0, 0, 1);
    /**
     * Test method for Plane-cotor{@link geometries.Plane#Plane(Point point, Vector vector)}.
     */

    @Test
    void testPlane() {
        // ============ Equivalence Partitions Tests ==============
        //create new plane
        Plane plane = new Plane(point1, point2, point3);
        Vector normal =plane.getNormal(new Point(0,1,0));
        Vector vector1= point2.subtract(point1);
        Vector vector2= point3.subtract(point1);

        //is the vector perpendicular to
        assertEquals(0, vector1.dotProduct(normal), "normal need to be perpendicular to vector1");
        assertEquals(0, vector2.dotProduct(normal), "normal need to be perpendicular to vector2");
        assertEquals(1, normal.length(), "check if vector length is 1");



        // =============== Boundary Values Tests ==================

        //all points are same
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(point1, point1, point1),
                "all points are same");

        //two points same (the first and the secsnd)
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(point1, point1, point2),
                "two points same (the first and the second)");

        //two points same (the first and the last)
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(point1, point2, point1),
                "two points same (the first and the last)");

        //two poinst same (the second and the last)
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(point2, point1, point1),
                "two poinst same (the second and the last)");

        //all points on one line
        assertThrows(IllegalArgumentException.class,
                () -> new Plane(new Point(0, 0, 1), new Point(0, 0, 2), new Point(0, 0, 3)),
                "all points on one line");

    }


    /**
     * Test method for getNormal {@link geometries.Plane#getNormal(Point point)}.
     */
    @Test
    void testGetNormal() {
        // ============ Equivalence Partitions Tests ==============

        // Create a plane using three points
        Plane plane = new Plane(new Point(0, 0, 1),
                      new Point(1, 0, 0),
                      new Point(0, 1, 0));

        // Check if the calculated normal of the plane matches the expected normal
        assertEquals(new Vector(1/Math.sqrt(3),1/Math.sqrt(3),1/Math.sqrt(3)), plane.getNormal(new Point(0,1,0)), "GetNormal() wrong result");
    }


    @Test
    void testFindIntersections() {
    }
}