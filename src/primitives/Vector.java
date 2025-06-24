package primitives;

/**
 * Class representing a vector in 3D space, inheriting from Point.
 */
public class Vector extends Point {

    public static final Vector AXIS_X = new Vector(1, 0, 0);
    public static final Vector AXIS_Y = new Vector(0, 1, 0);
    public static final Vector AXIS_Z = new Vector(0, 0, 1); // כפי שהוזכר קודם

    /**
     * Constructor for Vector using three double values.
     *
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param z the z-coordinate
     * @throws IllegalArgumentException if the vector is the zero vector
     */
    public Vector(double x, double y, double z) {
        super(x, y, z);
//        if (x == 0 && y == 0 && z == 0) {
//            throw new IllegalArgumentException("zero vector");
//        }
    }

    /**
     * Constructor for Vector using a Double3 object.
     *
     * @param xyz the Double3 object representing the coordinates
     * @throws IllegalArgumentException if the vector is the zero vector
     */
    public Vector(Double3 xyz) {
        super(xyz);
        if (xyz.equals(ZERO)) {
            throw new IllegalArgumentException("zero vector");
        }
    }

    /**
     * Calculates the squared length of the vector.
     *
     * @return the squared length of the vector
     */
    public double lengthSquared() {
      return this.dotProduct(this);
    }

    /**
     * Calculates the length of the vector.
     *
     * @return the length of the vector
     */
    public double length() {
       return Math.sqrt(this.lengthSquared());
    }

    /**
     * Adds another vector to this vector and returns a new vector.
     *
     * @param vector the vector to add
     * @return a new vector resulting from the addition
     */
    public Vector add(Vector vector) {
        return new Vector(xyz.d1() + vector.xyz.d1(), xyz.d2() + vector.xyz.d2(), xyz.d3() + vector.xyz.d3());

    }

    /**
     * Scales this vector by a given factor and returns a new vector.
     *
     * @param skalar the scaling factor
     * @return a new vector resulting from the scaling
     */
    public Vector scale(double skalar) {
        return new Vector(skalar *xyz.d1(), skalar *xyz.d2(), skalar * xyz.d3());
    }


    /**
     * Calculates the dot product of this vector with another vector.
     *
     * @param vector the vector to dot with
     * @return the dot product of the two vectors
     */
    public double dotProduct(Vector vector) {
        double a = vector.xyz.d1() * xyz.d1();
        double b = vector.xyz.d2() * xyz.d2();
        double c = vector.xyz.d3() * xyz.d3();
        return (a + b + c);
    }

    /**
     * Calculates the cross product of this vector with another vector.
     *
     * @param vector the vector to cross with
     * @return a new vector resulting from the cross product
     */
    public Vector crossProduct(Vector vector) {
        double x = xyz.d2() * vector.xyz.d3() - xyz.d3() * vector.xyz.d2();
        double y = xyz.d3() * vector.xyz.d1() - xyz.d1() * vector.xyz.d3();
        double z = xyz.d1() * vector.xyz.d2() - xyz.d2() * vector.xyz.d1();
        return new Vector(x, y, z);
    }

    /**
     * Normalizes this vector and returns a new normalized vector.
     *
     * @return a new normalized vector
     */

    public Vector normalize() {
        double num = Math.pow(this.xyz.d1(), 2) + Math.pow(this.xyz.d2(), 2) + Math.pow(this.xyz.d3(), 2);
        double length = Math.sqrt(num);
        Vector newV = new Vector(((this.xyz.d1()) / length), ((this.xyz.d2()) / length), ((this.xyz.d3()) / length));
        return newV;
    }

    /**
     * Checks if this vector is equal to another object.
     *
     * @param obj the object to compare with
     * @return true if the object is a Point with the same coordinates, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        return (obj instanceof Point other) && super.equals(other);
    }

    /**
     * Returns a string representation of the vector.
     *
     * @return a string representation of the vector
     */

    @Override
    public String toString()
    {
        return "->" + super.toString();
    }

    /**
     * Rotates this vector around a given axis by a given angle using Rodrigues' formula.
     * @param axis the axis to rotate around (must be normalized)
     * @param angleRadians the angle in radians
     * @return a new rotated vector
     */
    public Vector rotate(Vector axis, double angleRadians) {
        Vector v = this;
        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        Vector term1 = v.scale(cos);
        Vector term2 = axis.crossProduct(v).scale(sin);
        Vector term3 = axis.scale(axis.dotProduct(v) * (1 - cos));

        return term1.add(term2).add(term3);
    }


}
