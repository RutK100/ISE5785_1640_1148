package renderer;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.Color; // עבור color
import static primitives.Point.ZERO;
import static primitives.Util.isZero;
import renderer.ImageWriter; // הוספנו את ImageWriter
import renderer.RayTracerBase; // הוספנו את RayTracerBase
import scene.Scene;

import java.util.LinkedList;
import java.util.List;

/**
 * Camera class represents a simple camera in 3D space
 */
public class Camera implements Cloneable {
    private Point p0;
    private Vector vTo;
    private Vector vUp;
    private Vector vRight;
    protected double width = 0;
    protected double height = 0;
    protected double distance = 0;
    protected ImageWriter imageWriter; // שדה עבור ImageWriter
    protected RayTracerBase rayTracer; // שדה עבור RayTracerBase
    protected int nX; // רזולוציית התמונה
    protected int nY; // רזולוציית התמונה
    // new for ASS
    protected boolean isAdaptiveSuperSamplingOn = false;
    protected int adaptiveDepth = 0; // 0 = off

    //new for MT
    protected boolean useMultithreading = false;
    protected int threadsCount = 0; // 0 אומר לבחור אוטומטית לפי המעבד

    /**
     * Private default constructor
     */
    protected Camera() {
        p0 = null;
        vTo = null;
        vUp = null;
        vRight = null;
        nX = 0;
        nY = 0;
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
        double Ry = (double) height / nY;
        double Rx = (double) width / nX;

        Point Pij = Pc;

        double yI = -(i - (nY - 1) / 2d) * Ry;
        double xJ = (j - (nX - 1) / 2d) * Rx;

        if (!isZero(xJ)) {
            Pij = Pij.add(vRight.scale(xJ));
        }

        if (!isZero(yI)) {
            Pij = Pij.add(vUp.scale(yI));
        }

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
     * @return the Camera object itself
     */
    public Camera setResolution(int nX, int nY) {
        if (nX <= 0 || nY <= 0) {
            throw new IllegalArgumentException("Resolution must be positive");
        }
        this.nX = nX;
        this.nY = nY;
        this.imageWriter = new ImageWriter(nX, nY); // יצירת אובייקט ImageWriter עם רזולוציה
        if (rayTracer == null) {
            this.rayTracer = new SimpleRayTracer(null); // יצירת סצנה ריקה
        }
        return this;
    }

    /**
     * Set rayTracer for the camera
     *
     * @param scene scene to trace
     * @param rayTracerType type of ray tracer
     * @return the Camera object itself
     */
    public Camera setRayTracer(Scene scene, RayTracerType rayTracerType) {
        if (rayTracerType == RayTracerType.SIMPLE) {
            this.rayTracer = new SimpleRayTracer(scene);
        } else {
            this.rayTracer = null;
        }
        return this;
    }

    public Camera setMultithreading(boolean useMultithreading, int threadsCount) {
        this.useMultithreading = useMultithreading;
        this.threadsCount = threadsCount;
        return this;
    }

    /**
     * Casts a ray through a specific pixel and calculates the color.
     * This method is called for each pixel in the view plane.
     *
     * @param j pixel column index
     * @param i pixel row index
     */
    private void castRay(int j, int i) {
        // Construct a ray through the pixel
        Ray ray = constructRay(nX, nY, j, i);

        // Calculate the color by tracing the ray
        Color color = rayTracer.traceRay(ray);

        // Write the color to the image
        imageWriter.writePixel(j, i, color);
    }

    /**
     * Renders the image by tracing rays for each pixel.
     * This method loops over all the pixels in the view plane
     * and calls castRay to calculate and color each pixel.
     *
     * @return the Camera object for method chaining.
     */
    public Camera renderImage() {
        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                if (this instanceof CameraWithDOF) {
                    ((CameraWithDOF) this).castRayDOF(nX, nY, j, i);
                } else {
                    castRay(j, i);
                }
            }
        }
        return this;
    }

    /**
     * Draws a grid on the image.
     * The grid will only color the lines, leaving the other pixels unchanged.
     * The grid lines are drawn at regular intervals.
     *
     * @param color the color of the grid lines
     * @param interval the interval between grid lines
     * @return the Camera object itself
     */
    public Camera printGrid(Color color, int interval) {
        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                // Draw vertical lines at regular intervals
                if (j % interval == 0) {
                    imageWriter.writePixel(j, i, color);
                }
                // Draw horizontal lines at regular intervals
                else if (i % interval == 0) {
                    imageWriter.writePixel(j, i, color);
                }
            }
        }

        // Return the Camera object for chaining
        return this;
    }

    /**
     * Write the image to file
     *
     * @param fileName the name of the file (without extension)
     * @return the Camera object itself
     */
    public Camera writeToImage(String fileName) {
        imageWriter.writeToImage(fileName); // פנייה למתודה המתאימה של imageWriter
        return this;
    }

    // Getter methods
    public Vector getvTo() {
        return vTo;
    }

    public Vector getvUp() {
        return vUp;
    }

    public Vector getvRight() {
        return vRight;
    }

    public Point getP0() {
        return this.p0;
    }

    public int getNX() {
        return nX;
    }

    public int getNY() {
        return nY;
    }

    @Override
    protected Camera clone() {
        try {
            Camera copy = (Camera) super.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Camera clone not supported", e);
        }
    }

    public static Builder getBuilder() {
        return new Builder();
    }

    protected void setP0(Point p0) {
        this.p0 = p0;
    }

    protected void castRayDOF(int j, int i) {
        List<Ray> rays = constructRays(nX, nY, j, i);
        Color color = rayTracer.traceRay(rays);
        imageWriter.writePixel(j, i, color);
    }

    private List<Ray> constructRays(int nX, int nY, int j, int i) {
        List<Ray> rays = new LinkedList<>();
        rays.add(constructRay(nX, nY, j, i));
        return rays;
    }

    // Builder class for Camera------------------------------------------------------------------
    public static class Builder {
        private final Camera camera;

        public Builder(Camera camera) {
            this.camera = camera.clone();
        }

        public Builder() {
            this.camera = new Camera().clone();
        }

        public Builder setLocation(Point p0) {
            if (p0 == null) {
                throw new IllegalArgumentException("Location point cannot be null");
            }
            camera.p0 = p0;
            return this;
        }

        public Builder setDirection(Vector vTo, Vector vUp) {
            if (vTo == null || vUp == null) {
                throw new IllegalArgumentException("Vectors cannot be null");
            }
            camera.setDirection(vTo, vUp);
            return this;
        }

        public Builder setDirection(Point pAim, Vector vUp) {
            if (pAim == null || vUp == null) {
                throw new IllegalArgumentException("Point or vector cannot be null");
            }
            camera.setDirection(pAim, vUp);
            return this;
        }

        public Builder setDirection(Point pAim) {
            if (pAim == null) {
                throw new IllegalArgumentException("Point cannot be null");
            }
            camera.setDirection(pAim);
            return this;
        }

        public Builder setVpSize(double width, double height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Width and height must be positive");
            }
            camera.setVpSize(width, height);
            return this;
        }

        public Builder setVpDistance(double distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("Distance must be positive");
            }
            camera.setVpDistance(distance);
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            if (nX <= 0 || nY <= 0) {
                throw new IllegalArgumentException("Resolution must be positive");
            }
            camera.setResolution(nX, nY);
            return this;
        }

        public Builder setRayTracer(Scene scene, RayTracerType rayTracerType) {
            camera.setRayTracer(scene, rayTracerType);
            return this;
        }

        public Camera build() {
            if (camera.p0 == null) {
                throw new java.util.MissingResourceException("Missing location", "Camera", "p0");
            }
            if (camera.vTo == null || camera.vUp == null || camera.vRight == null) {
                if (camera.vTo == null || camera.vUp == null) {
                    throw new java.util.MissingResourceException("Missing direction vectors", "Camera", "vTo/vUp");
                }
                camera.vRight = camera.vTo.crossProduct(camera.vUp).normalize();
            }
            if (camera.width == 0 || camera.height == 0 || camera.distance == 0) {
                throw new java.util.MissingResourceException("Missing view plane size or distance", "Camera", "width/height/distance");
            }
            return (Camera) camera.clone();
        }
    }
}