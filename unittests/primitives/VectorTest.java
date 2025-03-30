package primitives;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link primitives.Vector} class.
 * This class tests various vector operations such as length, addition, scaling, dot product, cross product, and normalization.
 *
 * @author Efrat Treistman, Rut Kalimi
 */
class VectorTest {

    Vector vector = new Vector(1, 2, 3);
    Vector vector2 = new Vector(2 ,4, 6);
    Vector vector3 = new Vector(-1 ,-2, -3);
    Vector vector4 = new Vector(1 ,4, -3);
    Vector vector5 = new Vector(0 ,4, 3);

    /**
     * Test method for {@link primitives.Vector#subtract(Point)} .
     * This test checks if the substruct fanction is correct.
     */
    @Test
     void testSubtract() {

        // ============ Equivalence Partitions Tests ==============a
        assertEquals( new Vector(-1, -2, -3), vector.subtract(vector2));
        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () -> vector.subtract(vector));

    }
    /**
     * Test method for {@link primitives.Vector#lengthSquared()}.
     * This test checks if the squared length of a vector is calculated correctly.
     */
    @Test
    void testLengthSquared() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(14, vector.lengthSquared(), 0.00001, "ERROR: lengthSquared() wrong value");
    }

    /**
     * Test method for {@link primitives.Vector#length()}.
     * This test verifies the correct calculation of the vector length.
     */
    @Test
    void testLength() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(3, vector3.length(), 0.00001, "ERROR: length() wrong value");
    }

    /**
     * Test method for {@link primitives.Vector#add(Vector)}.
     * This test checks vector addition, ensuring correct results and handling of boundary cases.
     */
    @Test
    void testAdd() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(3, 6, 9), vector.add(vector2));

        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () -> vector.add(vector3));
    }

    /**
     * Test method for {@link primitives.Vector#scale(double)}.
     * This test ensures correct scaling of vectors and checks for an exception when scaling by zero.
     */
    @Test
    void testScale() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(2, 4, 6), vector.scale(2));

        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () -> vector.scale(0));
    }

    /**
     * Test method for {@link primitives.Vector#dotProduct(Vector)}.
     * This test verifies correct computation of the dot product and ensures proper handling of boundary cases.
     */
    @Test
    void testDotProduct() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(28, vector.dotProduct(vector2));

        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () -> vector.dotProduct(vector4));
    }

    /**
     * Test method for {@link primitives.Vector#crossProduct(Vector)}.
     * This test ensures the correctness of the cross product calculation and verifies exception handling for edge cases.
     */
    @Test
    void testCrossProduct() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(-18, 6, 2), vector.crossProduct(vector4));
        assertThrows(IllegalArgumentException.class, () -> vector.crossProduct(vector3));
        assertThrows(IllegalArgumentException.class, () -> vector.crossProduct(vector));
        assertThrows(IllegalArgumentException.class, () -> vector.crossProduct(new Vector(0, 0, 0)));

        // =============== Boundary Values Tests ==================
        assertThrows(IllegalArgumentException.class, () -> vector.crossProduct(vector2));
    }

    /**
     * Test method for {@link primitives.Vector#normalize()}.
     * This test checks if vector normalization is correctly implemented.
     */
    @Test
    void testNormalize() {
        // ============ Equivalence Partitions Tests ==============
        assertEquals(new Vector(0.0, 0.8, 0.6), vector5.normalize());
    }
}
