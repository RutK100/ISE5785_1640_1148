package primitives;

/**
 * Class representing a vector in 3D space, inheriting from Point.
 */
public class Vector extends Point {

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
        if (x == 0 && y == 0 && z == 0) {
            throw new IllegalArgumentException("zero vector");
        }
    }

    /**
     * Constructor for Vector using a Double3 object.
     *
     * @param dub the Double3 object representing the coordinates
     * @throws IllegalArgumentException if the vector is the zero vector
     */
    public Vector(Double3 dub) {
        super(dub);
        if (dub.equals(ZERO)) {
            throw new IllegalArgumentException("zero vector");
        }
    }

    /**
     * Calculates the squared length of the vector.
     *
     * @return the squared length of the vector
     */
    public double lengthSquared() {
        double num = this.dotProduct(this);
        return num;
    }

    /**
     * Calculates the length of the vector.
     *
     * @return the length of the vector
     */
    public double length() {
        double lengthVector = Math.sqrt(this.lengthSquared());
        return lengthVector;
    }

    /**
     * Adds another vector to this vector and returns a new vector.
     *
     * @param v the vector to add
     * @return a new vector resulting from the addition
     */
    public Vector add(Vector v) {
        Vector tempV = new Vector(this.xyz.d1() + v.xyz.d1(), this.xyz.d2() + v.xyz.d2(), this.xyz.d3() + v.xyz.d3());
        return tempV;
    }

    /**
     * Scales this vector by a given factor and returns a new vector.
     *
     * @param num the scaling factor
     * @return a new vector resulting from the scaling
     */
    public Vector scale(double num) {
        Vector tempV = new Vector(num * this.xyz.d1(), num * this.xyz.d2(), num * this.xyz.d3());
        return tempV;
    }

    /**
     * Calculates the dot product of this vector with another vector.
     *
     * @param v1 the vector to dot with
     * @return the dot product of the two vectors
     */
    public double dotProduct(Vector v1) {
        double a = v1.xyz.d1() * this.xyz.d1();
        double b = v1.xyz.d2() * this.xyz.d2();
        double c = v1.xyz.d3() * this.xyz.d3();
        return (a + b + c);
    }

    /**
     * Calculates the cross product of this vector with another vector.
     *
     * @param v the vector to cross with
     * @return a new vector resulting from the cross product
     */
    public Vector crossProduct(Vector v) {
        double x = this.xyz.d2() * v.xyz.d3() - this.xyz.d3() * v.xyz.d2();
        double y = this.xyz.d3() * v.xyz.d1() - this.xyz.d1() * v.xyz.d3();
        double z = this.xyz.d1() * v.xyz.d2() - this.xyz.d2() * v.xyz.d1();
        return new Vector(x, y, z);
    }

    /**
     * Normalizes this vector and returns a new normalized vector.
     *
     * @return a new normalized vector
     */
    public Vector normalize() {
        double num = Math.pow(this.xyz.d1(), 2) + Math.pow(this.xyz.d2(), 2) + Math.pow(this.xyz.d3(), 2);
        double lengthVector = Math.sqrt(num);
        Vector newV = new Vector(((this.xyz.d1()) / lengthVector), ((this.xyz.d2()) / lengthVector), ((this.xyz.d3()) / lengthVector));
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
}