package lighting;

import primitives.Color;
import primitives.Point;
import primitives.Vector;

import static java.lang.Math.max;
import static java.lang.Math.pow;

public class SpotLight extends PointLight {
    private final Vector direction;
    private int narrowBeam = 1;

    public SpotLight(Vector direction, Point position, Color intensity) {
        super(position, intensity);
        this.direction = direction.normalize();
    }

    @Override
    public SpotLight setKc(double kc) {
        super.setKc(kc);
        return this;
    }

    @Override

    public SpotLight setKl(double kl) {
        super.setKl(kl);
        return this;

    }

    @Override

    public SpotLight setKq(double kq) {
        super.setKq(kq);
        return this;

    }

    public SpotLight setNarrowBeam(int narrowBeam) {
        this.narrowBeam = narrowBeam;
        return this;
    }


    @Override
    public Color getIntensity(Point p) {
        // intensity for spotlight holds
        //Ip = (I0 / (kC + kL*distance + kQ*distance²)) * max(normalVector.dotProduct(vector from light to point), 0 )
        //  (I0 / (kC + kL*distance + kQ*distance²)) = intensity for point light
        //  calculated in parent class
        Color color =super.getIntensity(p);
        //vector from light origin point to point p on geometry
        Vector v=super.getL(p);
        // get max between dot product and 0 )
        double factor=Math.pow(Math.max(0, direction.dotProduct(v)), narrowBeam);
        // scale intensity returned from parent class with factor
        return color.scale(factor);
    }

    @Override
    public double getDistance(Point point) {
        return getPosition().distance(point);
    }


}
