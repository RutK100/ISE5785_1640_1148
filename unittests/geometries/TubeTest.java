package geometries;

import org.junit.jupiter.api.Test;
import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for {@link geometries.Tube} class.
 * @authors- Efrat Treistman, Rut Kalimi
 */
class TubeTest {

    /**
     * testing method {@link  geometries.Tube#getNormal(Point)}
     */
    @Test
    void testGetNormal() {
            //create new tube
            Tube tube = new Tube(1, new Ray( new Vector(0,1,0),new Point(0, 0, 1)));

            // ============ Equivalence Partitions Tests ==============
            assertEquals(new Vector(0, 0, 1), tube.getNormal(new Point(0,0.5,2))
                    ,"wrong normal");

            // =============== Boundary Values Tests =================
            assertEquals(new Vector(1, 0, 0), tube.getNormal(new Point(1,0,1)),
                    "Bad normal to tube - point on tube's surface in line with the axis start point");
        }
    }
