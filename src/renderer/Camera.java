package renderer;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;

import static primitives.Point.ZERO;
import static primitives.Util.isZero;

/**
 * Camera class represents a simple camera in 3D space
 */
public class Camera implements Cloneable {
    private Point p0;
    private Vector vTo;
    private Vector vUp;
    private Vector vRight;
    private double width = 0;
    private double height = 0;
    private double distance = 0;

//    private int nX = 0;
//    private int nY = 0;

    /**
     * Private default constructor
     */
    private Camera() {
        p0 = null;
        vTo = null;
        vUp = null;
        vRight = null;
    }

    /**
     * Public constructor with position and orientation
     *
     * @param p0  camera location
     * @param vTo forward vector
     * @param vUp up vector
     */
    public Camera(Point p0, Vector vTo, Vector vUp) {
        this.p0 = p0;
        this.vTo = vTo.normalize();
        this.vUp = vUp.normalize();
        vRight = this.vTo.crossProduct(this.vUp).normalize();
    }

    /**
     * Constructs a ray through a specific pixel
     *
     * @param nX number of pixels in width
     * @param nY number of pixels in height
     * @param j  pixel column index
     * @param i  pixel row index
     * @return a ray through the pixel
     */
    public Ray constructRay(int nX, int nY, int j, int i) {
        //view plane center:
        Point Pc = p0.add(vTo.scale(distance));

        // calculate "size" of each pixel -
        // height per pixel = total "physical" height / number of rows
        // width per pixel = total "physical" width / number of columns
        double Ry = (double) height / nY;
        double Rx = (double) width / nY;

        // set result point to middle of view plane
        Point Pij = Pc;

        // calculate necessary "size" needed to move from
        // center of view plane to reach the middle point of pixel (i,j)
        double yI = -(i - (nY - 1) / 2d) * Ry;
        double xJ = (j - (nX - 1) / 2d) * Rx;


        // if result of xJ is > 0
        // move result point left/right on  X axis
        // to reach middle point of pixel (i,j) (on X axis direction)
        if (!isZero(xJ)) {
            Pij = Pij.add(vRight.scale(xJ));
        }

        // if result of yI is > 0
        // move result point up/down on Y axis
        // to reach middle point of pixel (i,j)
        if (!isZero(yI)) {
            Pij = Pij.add(vUp.scale(yI));
        }

        //return ray from camera to middle point of pixel(i,j) in view plane
        return new Ray(Pij.subtract(p0), p0);
    }

    /**
     * Set the size of the view plane
     *
     * @param width  width of view plane
     * @param height height of view plane
     * @return the Camera object itself
     */
    public Camera setVpSize(double width, double height) {
        this.width = width;
        this.height = height;
        return this;
    }

    /**
     * Set direction------#1------- vectors vTo and vUp, with validation that they are orthogonal.
     *
     * @param vTo forward vector
     * @param vUp upward vector
     */
    public void setDirection(Vector vTo, Vector vUp) {
        if (vTo.dotProduct(vUp) != 0) {
            throw new IllegalArgumentException("vTo and vUp must be orthogonal.");
        }
        this.vTo = vTo.normalize();
        this.vUp = vUp.normalize();
        this.vRight = this.vTo.crossProduct(this.vUp).normalize();
    }

    /**
     * Set direction------#2------- using a target point and an upward vector.
     *
     * @param pAim point to aim at
     * @param vUp  approximate up direction vector
     */
    public void setDirection(Point pAim, Vector vUp) {
        this.vTo = pAim.subtract(this.p0).normalize();
        this.vRight = this.vTo.crossProduct(vUp).normalize();
        this.vUp = this.vRight.crossProduct(this.vTo).normalize();
    }

    /**
     * Set direction------#3------- using a target point, assuming up is aligned with Y-axis.
     *
     * @param pAim point to aim at
     * @return the Camera itself
     */
    public Camera setDirection(Point pAim) {
        Vector vUpApprox = new Vector(0, 1, 0);
        this.vTo = pAim.subtract(this.p0).normalize();
        this.vRight = this.vTo.crossProduct(vUpApprox).normalize();
        this.vUp = this.vRight.crossProduct(this.vTo).normalize();
        return this;
    }


    /**
     * Set the distance to the view plane
     *
     * @param distance distance from camera to view plane
     * @return the Camera object itself
     */
    public Camera setVpDistance(double distance) {
        this.distance = distance;
        return this;
    }


    /**
     * Set the resolution of the view plane
     *
     * @param nX number of pixels in width
     * @param nY number of pixels in height
     * @return null
     */
    public Camera setResolution(int nX, int nY) {
        return null;
    }

    /**
     * Get the forward vector
     *
     * @return vTo vector
     */
    public Vector getvTo() {
        return vTo;
    }

    /**
     * Get the up vector
     *
     * @return vUp vector
     */
    public Vector getvUp() {
        return vUp;
    }

    /**
     * Get the right vector
     *
     * @return vRight vector
     */
    public Vector getvRight() {
        return vRight;
    }

    /**
     * Get the right vector
     *
     * @return vRight vector
     */
    public Point getP0() {
        return this.p0;
    }

    /**
     * Clone the camera
     *
     * @return cloned Camera object
     */
    @Override
    protected Camera clone() {
        try {
            Camera copy = (Camera) super.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Camera clone not supported", e);
        }
    }

    /**
     * Get a new Builder object
     *
     * @return Builder object
     */
    public static Builder getBuilder() {
        return new Builder();
    }


    /**
     * Builder class for Camera------------------------------------------------------------------
     */
    public static class Builder {
        private final Camera camera;

        /**
         * Builder constructor with existing camera
         *
         * @param camera Camera object
         */
        public Builder(Camera camera) {
            this.camera = camera.clone();
        }

        /**
         * Default Builder constructor
         */
        public Builder() {
            this.camera = new Camera().clone();
        }



        /**
         * Set camera location
         *
         * @param p0 location point
         * @return Builder object
         */
        public Builder setLocation(Point p0) {
            if (p0 == null) {
                throw new IllegalArgumentException("Location point cannot be null");
            }
            camera.p0 = p0;
            return this;
        }

        /**
         * Set camera direction with two vectors
         *
         * @param vTo forward vector
         * @param vUp up vector
         * @return Builder object
         */
        public Builder setDirection(Vector vTo, Vector vUp) {
            if (vTo == null || vUp == null) {
                throw new IllegalArgumentException("Vectors cannot be null");
            }
            camera.setDirection(vTo, vUp);
            return this;
        }

        /**
         * Set camera direction with point and up vector
         *
         * @param pAim point to aim at
         * @param vUp  up vector
         * @return Builder object
         */
        public Builder setDirection(Point pAim, Vector vUp) {
            if (pAim == null || vUp == null) {
                throw new IllegalArgumentException("Point or vector cannot be null");
            }
            camera.setDirection(pAim, vUp);
            return this;
        }

        /**
         * Set camera direction with point
         *
         * @param pAim point to aim at
         * @return Builder object
         */
        public Builder setDirection(Point pAim) {
            if (pAim == null) {
                throw new IllegalArgumentException("Point cannot be null");
            }
            camera.setDirection(pAim);
            return this;
        }

        /**
         * Set the view plane size
         *
         * @param width  width of view plane
         * @param height height of view plane
         * @return Builder object
         */
        public Builder setVpSize(double width, double height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Width and height must be positive");
            }
            camera.setVpSize(width, height);
            return this;
        }

        /**
         * Set distance to the view plane
         *
         * @param distance distance from camera to view plane
         * @return Builder object
         */
        public Builder setVpDistance(double distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("Distance must be positive");
            }
            camera.setVpDistance(distance);
            return this;
        }

        /**
         * Set view plane resolution
         *
         * @param nX number of pixels in width
         * @param nY number of pixels in height
         * @return Builder object
         */
        public Builder setResolution(int nX, int nY) {
            if (nX <= 0 || nY <= 0) {
                throw new IllegalArgumentException("Resolution must be positive");
            }
            camera.setResolution(nX, nY);
            return this;
        }

        /**
         * Finalize building the camera
         *
         * @return built Camera object
         */
        public Camera build() {
            if (camera.p0 == null) {
                throw new java.util.MissingResourceException("Missing location", "Camera", "p0");
            }
            if (camera.vTo == null || camera.vUp == null || camera.vRight == null) {
                if (camera.vTo == null || camera.vUp == null) {
                    throw new java.util.MissingResourceException("Missing direction vectors", "Camera", "vTo/vUp");
                }

                // if vRight is missing- count it
                if (camera.vRight == null) {
                    // count this vector
                    camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();
                }
            }
            if (camera.width == 0 || camera.height == 0 || camera.distance == 0) {
                throw new java.util.MissingResourceException("Missing view plane size or distance", "Camera", "width/height/distance");
            }
            return (Camera) camera.clone();
        }
        /**
         * Translate the camera's position by the given delta vector.
         * @param delta the vector representing how much to move the camera in each direction
         * @return this builder for chaining
         */
        public Builder translate(Vector delta) {
            if (delta == null) {
                throw new IllegalArgumentException("Translation vector cannot be null");
            }
            Point currentPosition = camera.p0;
            if (currentPosition != null) {
                camera.p0 = currentPosition.add(delta);
            }
            return this;
        }

        /**
         * Rotates the camera around the given axis by the specified angle (in degrees).
         * @param angleDegrees the angle in degrees to rotate
         * @param axis the axis to rotate around (must be normalized)
         * @return this builder for chaining
         */
        public Builder rotate(double angleDegrees, Vector axis) {
            if (axis == null || axis.length() == 0) {
                throw new IllegalArgumentException("Rotation axis must be non-null and non-zero");
            }

            double angleRad = Math.toRadians(angleDegrees);
            // Rotate all direction vectors (vTo, vUp) using Rodrigues' rotation formula
            camera.vTo = camera.vTo.rotate(axis, angleRad);
            camera.vUp = camera.vUp.rotate(axis, angleRad);
            camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();
            return this;
        }



    }
}

