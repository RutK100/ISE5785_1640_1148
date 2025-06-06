package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

public interface LightSource {
    /**
     * get color of intensity of light at a given point in a 3D space
     * @param p {@link Point} to get intensity at
     * @return {@link Color} of intensity of light
     */
    Color getIntensity(Point p);

    /**
     * get a direction vector from light source to a given point in 3D space
     * @param p {@link Point} to get intensity at
     * @return {@link  Vector} from light source to the point
     */
    Vector getL(Point p);
    double getDistance(Point point);

}
