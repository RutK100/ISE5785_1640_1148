package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

public class PointLight extends Light implements LightSource {

    private final Point position;
    public  Point getPosition()
    {
        return position;
    }

    private double kc = 1;
    private double kl = 0;
    private double kq = 0;

    public PointLight(Point position, Color intensity) {
        super(intensity);
        this.position = position;
    }


    public PointLight setKc(double kc) {
        this.kc = kc;
        return this;
    }

    public PointLight setKl(double kl) {
        this.kl = kl;
        return this;

    }

    public PointLight setKq(double kq) {
        this.kq = kq;
        return this;

    }

    /**
     * get color of intensity of the point light at a given point
     * @param p {@link Point} to get intensity at
     * @return {@link Color} of intensity of light
     */
    @Override
    public Color getIntensity(Point p) {

        // intensity for point light holds
        //Ip = I0 / (kC + kL*distance + kQ*distance²)
        // calculate distance from light to point
        double distance =p.distance(position);
        // calculate denominator
        double factor=kc+ kl *distance+kq*distance*distance;
        // scale color by 1/denominator
        return getIntensity().scale(1/factor);

    }


    /**
     * return the direction from the point light to a given point
     * @param p {@link Point} to get intensity at
     * @return {@link Vector} from point light to the point
     */
    @Override
    public Vector getL(Point p) {
        try {
            Vector v = p.subtract(position).normalize();
            return v;
        }
        // point light is at given point
        catch (Exception ex) {
            return null;
        }
    }
    @Override
    public double getDistance(Point point) {
        return position.distance(point);
    }

}
