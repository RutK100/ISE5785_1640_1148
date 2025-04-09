
package geometries;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract class representing radial geometry.
 */
public abstract class RadialGeometry implements Geometry {

    /**
     * The radius of the radial geometry.
     */
    protected final double radius;

    /**
     * Constructor for RadialGeometry.
     *
     * @param skalar the radius of the geometry
     * @throws IllegalArgumentException if the radius is less than or equal to zero
     */
    RadialGeometry(double skalar) {
        if (skalar <= 0) {
            throw new IllegalArgumentException("negative vector");
        }
        radius = skalar;
    }
}