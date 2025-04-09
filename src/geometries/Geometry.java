package geometries;

import primitives.Point;
import primitives.Vector;

/**
 * Abstract class representing geometric shapes.
 */
public abstract interface  Geometry extends Intersectable
{

    /**
     * Method to get the normal vector at a given point on the geometry.
     *
     * @param point the point on the geometry where the normal is calculated
     *
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);
}
