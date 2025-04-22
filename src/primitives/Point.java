package primitives;

/**
 * Class representing a point in 3D space.
 */
public class Point {


    /**
     * Constant representing the zero point (0,0,0).
     */
    public static final Point ZERO = new Point(Double3.ZERO);

    /**
     * The coordinates of the point.
     * We add final for immutable class.
     */
    final protected Double3 xyz;

    /**
     * Constructor for Point using three double values.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param z the z-coordinate
     */
    public Point(double x, double y, double z) {
        xyz = new Double3(x, y, z);
    }


    /**
     * Constructor for Point using a Double3 object.
     *
     * @param xyz the Double3 object representing the coordinates
     */
    public Point(Double3 xyz) {
        this.xyz = xyz;
    }


    /**
     * Adds a vector to this point and returns a new point.
     *
     * @param vector the vector to add
     * @return a new point resulting from the addition
     */
    public Point add(Vector vector) {
        return new Point(xyz.add(vector.xyz));
    }

    /**
     * Subtracts another point from this point and returns a vector.
     *
     * @param p1 the point to subtract
     * @return a vector resulting from the subtraction
     * @throws IllegalArgumentException if the resulting vector is the zero vector
     */
    public Vector subtract(Point p1) {
        Vector newVec = new Vector(xyz.subtract(p1.xyz));
        if (newVec.equals(ZERO)) {
            throw new IllegalArgumentException("ZERO vector");
        }
        return newVec;
    }

    /**
     * Calculates the distance to another point.
     *
     * @param point the point to calculate the distance to
     * @return the distance to the given point
     */
    public double distance(Point point) {
        return Math.sqrt(distanceSquared(point));
    }

    /**
     * Calculates the squared distance to another point.
     *
     * @param point the point to calculate the squared distance to
     * @return the squared distance to the given point
     */
    public double distanceSquared(Point point) {
        double sub1 = point.xyz.d1() - this.xyz.d1();
        double sub2 = point.xyz.d2() - this.xyz.d2();
        double sub3 = point.xyz.d3() - this.xyz.d3();
        return ((sub1 * sub1) + (sub2 * sub2) + (sub3 * sub3));
    }
    /**
     * The function receives two points, subtracts vectors, and returns the
     * resulting vector
     *
     * @param point
     * @return
     */

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return (obj instanceof Point other) && xyz.equals(other.xyz);
    }

    @Override
    public String toString() {
        return "Point{" +
                "xyz=" + xyz +
                '}';
    }

    public double getd1() {
        return xyz.d1();
    }
    public double getd2() {
        return xyz.d2();
    }
    public double getd3() {
        return xyz.d3();
    }
}