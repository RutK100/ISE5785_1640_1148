package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.*;

class TubeTest {
    @Test
    public void testGetNormal() {

        Ray ray = new Ray( new Vector(0, 0, 2),new Point(0, 0, 0));//P0=(0,0,0) V=(0,1,0)
        Tube tube = new Tube( 4.0,ray);

        //the Point (2,8,0) on the tube the Tube equation is x^2+z^2=4
        Point point = new Point(0, 0, 4);
        Vector normal = new Vector(0, 0, 1);


        // ============ Equivalence Partitions Tests ==============
        assertEquals(normal, tube.getNormal(point));
        // =============== Boundary Values Tests ==================
        assertEquals(new Vector(0, 0, 1), tube.getNormal(new Point(1, 0, 0)));

    }
}