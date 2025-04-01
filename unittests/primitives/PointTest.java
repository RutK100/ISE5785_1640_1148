package primitives;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link primitives.Point} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class PointTest {
    /**
     * testing method {@link primitives.Point#add(Vector)}
     */
    Point point =new Point(2,4,6);
    Point point2= new Point(1,1,1);
    @Test
    void testAdd() {
        // =============== Boundary Values Tests ==================
        assertEquals( new Point(0,0,0), point.add(new Vector(-2,-4,-6)),"add point failed");
    }


    /**
     * testing method {@link  primitives.Point#subtract(Point)}
     */
    @Test
    void testSubtract() {

        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Point(1,3,5),point.subtract(point2),"subtract point failed");

        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () ->point.subtract(point),"subtract point failed");
    }


    /**
     * testing method {@link  primitives.Point#distance(Point)}
     */
    @Test
    void testDistance() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(5.916079783099616,point.distance(point2),"distance failed");
    }



    /**
     * testing method {@link  primitives.Point#distanceSquared(Point)}
     */
    @Test
    void testDistanceSquared() {
    // =============== Boundary Values Tests ==================
        assertEquals(35.0,point.distanceSquared(point2),"distanceSquared failed");
    }

}
