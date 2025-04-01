package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Vector;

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
}