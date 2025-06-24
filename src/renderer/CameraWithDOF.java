package renderer;

import primitives.*;
import scene.Scene;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * A camera class with Depth of Field (DOF) simulation.
 * Supports rendering with adjustable aperture size, focal distance, and ray sampling.
 */
public class CameraWithDOF extends Camera {

    private double apertureSize = 0;
    private double focalDistance = 1000;
    private int numOfRays = 1;

    //new for ass
    private int assMaxDepth = 0;
    private boolean assEnabled = false;
    private double assThreshold = 0.1;



    private static final Random rand = new Random();

    /**
     * Constructor using camera position and orientation.
     */
    public CameraWithDOF(Point p0, Vector vTo, Vector vUp) {
        super(p0, vTo, vUp);
    }

    /**
     * Default constructor.
     */
    public CameraWithDOF() {
        super();
    }

    /**
     * Casts DOF rays for a single pixel and writes the color to the image.
     */
    public void castRayDOF(int nX, int nY, int j, int i) {
        List<Ray> rays = constructRays(nX, nY, j, i);
        Color color = rayTracer.traceRay(rays);
        imageWriter.writePixel(j, i, color);
    }

    /**
     * Constructs a list of rays through an aperture towards the focal point.
     */
    public List<Ray> constructRays(int nX, int nY, int j, int i) {
        List<Ray> rays = new LinkedList<>();

        Ray centerRay = super.constructRay(nX, nY, j, i);
        if (numOfRays == 1 || apertureSize == 0) {
            rays.add(centerRay);
            return rays;
        }

        Point focalPoint = centerRay.getPoint(focalDistance / getvTo().dotProduct(centerRay.getDirection()));

        for (int k = 0; k < numOfRays; k++) {
            double r = Math.sqrt(rand.nextDouble()) * (apertureSize / 2);
            double theta = rand.nextDouble() * 2 * Math.PI;

            double dx = r * Math.cos(theta);
            double dy = r * Math.sin(theta);

            Point aperturePoint = getP0()
                    .add(getvRight().scale(dx))
                    .add(getvUp().scale(dy));

            Vector dir = focalPoint.subtract(aperturePoint);
            rays.add(new Ray(dir, aperturePoint));
        }

        return rays;
    }

    /**
     * Renders the image using DOF ray tracing.
     */
    public void renderImageDOF() {
        for (int i = 0; i < imageWriter.nY(); i++) {
            for (int j = 0; j < imageWriter.nX(); j++) {
                castRayDOF(imageWriter.nX(), imageWriter.nY(), j, i);
            }
        }
    }

    // Setters and Getters

    /** Sets the aperture size. */
    public void setApertureSize(double apertureSize) {
        this.apertureSize = apertureSize;
    }

    /** Sets the focal distance. */
    public void setFocalDistance(double focalDistance) {
        this.focalDistance = focalDistance;
    }

    /** Sets the number of rays per pixel. */
    public void setNumOfRays(int numOfRays) {
        this.numOfRays = numOfRays;
    }

    /** Returns the aperture size. */
    public double getApertureSize() {
        return apertureSize;
    }

    /** Returns the focal distance. */
    public double getFocalDistance() {
        return focalDistance;
    }

    /** Returns the number of rays per pixel. */
    public int getNumOfRays() {
        return numOfRays;
    }

    /**
     * Builder class for CameraWithDOF to enable fluent configuration.
     */
    public static class Builder {
        private final CameraWithDOF camera;

        public Builder() {
            this.camera = new CameraWithDOF();
        }

        public Builder setLocation(Point p0) {
            camera.setP0(p0);
            return this;
        }

        public Builder setDirection(Vector vTo, Vector vUp) {
            camera.setDirection(vTo, vUp);
            return this;
        }

        public Builder setDirection(Point pAim, Vector vUp) {
            camera.setDirection(pAim, vUp);
            return this;
        }

        public Builder setDirection(Point pAim) {
            camera.setDirection(pAim);
            return this;
        }

        public Builder setVpSize(double width, double height) {
            camera.setVpSize(width, height);
            return this;
        }

        public Builder setVpDistance(double distance) {
            camera.setVpDistance(distance);
            return this;
        }

        public Builder setResolution(int nX, int nY) {
            camera.setResolution(nX, nY);
            return this;
        }

        public Builder setRayTracer(Scene scene, RayTracerType rayTracerType) {
            camera.setRayTracer(scene, rayTracerType);
            return this;
        }

        public Builder setApertureSize(double apertureSize) {
            camera.setApertureSize(apertureSize);
            return this;
        }

        public Builder setFocalDistance(double focalDistance) {
            camera.setFocalDistance(focalDistance);
            return this;
        }

        public Builder setNumOfRays(int numOfRays) {
            camera.setNumOfRays(numOfRays);
            return this;
        }

        public CameraWithDOF build() {
            return camera;
        }
    }
}