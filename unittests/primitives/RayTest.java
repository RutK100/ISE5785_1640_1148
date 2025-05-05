package primitives;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RayTest {

    @Test
    void testGetHead() {
    }

    @Test
    void testGetDirection() {
    }

    @Test
    void testGetPoint() {
        // ============ Equivalence Partitions Tests ==============
        // T01: Test that the point that starts at p0 and scaled by t (positive) is calculated correctly
        Point p0 = new Point(1, 0, 0);
        Ray ray = new Ray( new Vector(0, 5, 0),p0);
        assertEquals(new Point(1, 5, 0), ray.getPoint(5),
                "Ray getPoint function gives wrong distance!");

        // T02: Test that the point that starts at p0 and scaled by t (negative) is calculated correctly
        assertEquals(new Point(1, -5, 0), ray.getPoint(-5),
                "Ray getPoint function gives wrong distance!");

        // =============== Boundary Values Tests ==================
        // T11: Test that the point that starts at p0 and scaled by 0 is calculated correctly
        assertEquals(p0, ray.getPoint(0),
                "Ray getPoint function gives wrong distance!");
    }

    /**
     * Test case for finding the closest point in the middle of the list.
     */
    @Test
    public void testFindClosestPointMidList() {
        // Arrange
        Point p0 = new Point(0, 0, 0);
        Vector direction = new Vector(1, 0, 0);
        Ray ray = new Ray(direction, p0);

        Point p1 = new Point(2, 2, 0); // Closer to the ray than others
        Point p2 = new Point(5, 5, 0);
        List<Point> points = Arrays.asList(p1, p2);

        // Act
        Point closestPoint = ray.findClosestPoint(points);

        // Assert
        assertEquals(p1, closestPoint,"The closest point should be p1");
    }

    /**
     * Test case for null list input.
     */
    @Test
    public void testFindClosestPointNullList() {
        // Arrange
        Point p0 = new Point(0, 0, 0);
        Vector direction = new Vector(1, 0, 0);
        Ray ray = new Ray(direction, p0);

        // Act
        Point closestPoint = ray.findClosestPoint(null);

        // Assert
        assertNull(closestPoint,"If the list is null, the result should be null");
    }

    /**
     * Test case for empty list input.
     */
    @Test
    public void testFindClosestPointEmptyList() {
        // Arrange
        Point p0 = new Point(0, 0, 0);
        Vector direction = new Vector(1, 0, 0);
        Ray ray = new Ray(direction, p0);

        List<Point> points = Arrays.asList();

        // Act
        Point closestPoint = ray.findClosestPoint(points);

        // Assert
        assertNull(closestPoint,"If the list is empty, the result should be null");
    }

    /**
     * Test case for the first point being the closest to the ray's origin.
     */
    @Test
    public void testFindClosestPointFirstPoint() {
        // Arrange
        Point p0 = new Point(0, 0, 0);
        Vector direction = new Vector(1, 0, 0);
        Ray ray = new Ray(direction, p0);

        Point p1 = new Point(1, 0, 0); // Closer to the ray than others
        Point p2 = new Point(5, 5, 0);
        List<Point> points = Arrays.asList(p1, p2);

        // Act
        Point closestPoint = ray.findClosestPoint(points);

        // Assert
        assertEquals( p1, closestPoint,"The closest point should be p1");
    }

    /**
     * Test case for the last point being the closest to the ray's origin.
     */
    @Test
    public void testFindClosestPointLastPoint() {
        // Arrange
        Point p0 = new Point(0, 0, 0);
        Vector direction = new Vector(1, 0, 0);
        Ray ray = new Ray(direction, p0);

        Point p1 = new Point(5, 5, 0); // Closer to the ray than others
        Point p2 = new Point(1, 0, 0);
        List<Point> points = Arrays.asList(p1, p2);

        // Act
        Point closestPoint = ray.findClosestPoint(points);

        // Assert
        assertEquals(p2, closestPoint,"The closest point should be p2");
    }

}
