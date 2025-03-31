package geometries;

import org.junit.jupiter.api.Test;
import primitives.Double3;
import primitives.Point;

import static org.junit.jupiter.api.Assertions.*;

class PlaneTest {

    Point point0=new Point(1,0,0);
    Point point1=new Point(0,1,0);
    Point point2=new Point(0,0,1);
    Point point3=new Point(2,0,0);
    Point point4=new Point(4,0,0);

    Plane plane=new Plane(point0,point1,point2);
    // ============ Equivalence Partitions Tests ==============

    //  assertEquals("Wrong normal to plane", new Vector(1,1,1).normalize(),plane.getNormal(p1));
    // =============== Boundary Values Tests ==================

    @Test
    void testGetNormal() {
        //all points are the same
        assertThrows(IllegalArgumentException.class,()-> new Plane(point0,point0,point0));
        //two points are the same
        assertThrows(IllegalArgumentException.class,()-> new Plane(point0,point0,point1));
        assertThrows(IllegalArgumentException.class,()-> new Plane(point0,point1,point0));
        assertThrows(IllegalArgumentException.class,()-> new Plane(point1,point0,point0));
        assertThrows(IllegalArgumentException.class,()-> new Plane(point1,point3,point4));
    }
}