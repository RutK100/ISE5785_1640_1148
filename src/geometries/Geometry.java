package geometries;

import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;

/**
 * Abstract class representing geometric shapes.
 */
public abstract class Geometry extends Intersectable
{

    /**
     * the color of the geometry called emission
     */
     protected Color emission =Color.BLACK;
     private Material material= new Material();

     public Material getMaterial()
     {
         return material;
     }

    public Geometry setMaterial(Material material) {
        this.material = material;
        return this;
    }

    public Color getEmission() {

        return this.emission;
    }

    /**
     * change emission
     * @param emission the new color to this filed
     * @return this geometry with new color
     */
    public Geometry setEmission(Color emission) {
        this.emission =emission;
        return this;
    }

    /**
     * Method to get the normal vector at a given point on the geometry.
     * @param point the point on the geometry where the normal is calculated
     * @return the normal vector at the given point
     */
    public abstract Vector getNormal(Point point);

}
