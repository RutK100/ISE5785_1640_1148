package geometries;
import org.junit.jupiter.api.Test;
import primitives.Double3;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import java.util.List;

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



    /**
     * Test method for {@link geometries.Plane#findIntersections(Ray ray)}.
     */
    @Test
    public void testFindIntersections() {
        // The plane equation is x+y+z=1 or (1,0,0)+t(1,-1,0)+p(1,0,-1).
        // The tow directions is {(1,-1,0),(1,0,-1)} and the normal is (1,1,1).
        Plane plane = new Plane(new Point(1, 0, 0), new Vector(1, 1, 1));

        // ============ Equivalence Partitions Tests ==============

        // TC01: Ray intersects the plane
        // The ray is (0,0,0.5)+t(0,0,1),
        // the intersection point that expected is (0,0,1).
        assertEquals(   List.of(new Point(0, 0, 1)),
                plane.findIntersections(new Ray( new Vector(0, 0, 1),new Point(0, 0, 0.5))),
                "Ray intersects the plane");

        // TC02: Ray does not intersects the plane
        // The ray is (0,0,0.5)+t(0,0,-1) there is no intersection point that expected
        assertNull(plane.findIntersections(new Ray( new Vector(0, 0, 1),new Point(4, 4, 4))),
                        "Ray does not intersects the plane");

        // =============== Boundary Values Tests ==================

        // **** Group: Ray is parallel to the plane - not orthogonal
        // TC11: The ray included in the plane
        // if the ray included in the plane the expected result is null
        assertNull(plane.findIntersections(new Ray( new Vector(1, 0, -1),new Point(0, 0, 1))),
                "The ray included in the plane");

        // TC12: The ray not included in the plane
        assertNull(plane.findIntersections( new Ray(new Vector(1, 0, -1),new Point(5, 4, 4))),
                "The ray not included in the plane");

        // **** Group: Ray is orthogonal to the plane.
        // TC21:Ray start before the plane
        assertEquals(List.of(new Point(1 / 3d, 1 / 3d, 1 / 3d)),
                plane.findIntersections( new Ray(new Vector(2, 2, 2),new Point(0.1, 0.1, 0.1))),
                "Ray start before the plane");
        // TC22: Ray start in the plane.
        assertNull(plane.findIntersections(new Ray(new Vector(1, 1, 1),
                        new Point(1 / 3d, 1 / 3d, 1 / 3d)))
                        ,"Ray start in the plane");

        // TC23: Ray start after the plane.
        assertNull(plane.findIntersections(new Ray( new Vector(1, 1, 1),new Point(4, 4, 4))),
                "Ray start after the plane");

        // **** Group:Ray is neither orthogonal nor parallel to and begins at the plane.
        // TC31:P0 is in the plane.
        assertNull(
                plane.findIntersections(new Ray( new Vector(2, 2, 1),
                        new Point(1 / 3d, 1 / 3d, 1 / 3d))),"P0 is in the plane");

        // TC32:Ray begins in the same point that appears in the plane.
        assertNull( plane.findIntersections(new Ray( new Vector(2, 2, 1),new Point(1, 0, 0)))
                ,"P0 is in the plane");

    }

}