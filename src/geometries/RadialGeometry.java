
package geometries;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract class representing radial geometry.
 */
public abstract class RadialGeometry extends Geometry {

    /**
     * The radius of the radial geometry.
     */
    protected final double radius;

    /**
     * Constructor for RadialGeometry.
     *
     * @param num the radius of the geometry
     * @throws IllegalArgumentException if the radius is less than or equal to zero
     */
    RadialGeometry(double num) {
        if (num <= 0) {
            throw new IllegalArgumentException("negative vector");
        }
        radius = num;
    }
}