package renderer;
import primitives.*;
import scene.Scene;
import java.util.LinkedList;
import java.util.List;
import java.util.MissingResourceException;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * CameraWithDOF extends Camera to provide Depth of Field rendering capabilities.
 * This class implements DOF by generating multiple rays through different points
 * on a virtual aperture and focusing them on a focal plane.

 * Features:
 * - Depth of Field (DOF) rendering
 * - Adaptive Super Sampling (ASS) for improved quality
 * - Multi-threading support for faster rendering
 * - Thread-safe random number generation
 */
public class CameraWithDOF extends Camera {

    /** Size of the camera aperture - larger values create stronger DOF effect */
    private double apertureSize = 0;
    /** Distance from camera to the focal plane where objects appear sharp */
    private double focalDistance = 1000;
    /** Number of rays to cast per pixel for DOF effect */
    private int numOfRays = 1;

    /** Thread-safe random number generator to ensure consistent results across threads */
    private static final ThreadLocal<Random> threadLocalRand =
            ThreadLocal.withInitial(Random::new);

    /**
     * Default constructor for CameraWithDOF
     */
    public CameraWithDOF() {
        super();
    }

    /**
     * Implements Adaptive Super Sampling by recursively subdividing pixels
     * when color variance is detected
     * @param pixelX pixel x coordinate
     * @param pixelY pixel y coordinate
     * @param depth current recursion depth
     * @param minX minimum x boundary of current pixel region
     * @param maxX maximum x boundary of current pixel region
     * @param minY minimum y boundary of current pixel region
     * @param maxY maximum y boundary of current pixel region
     * @return averaged color for the pixel region
     */
    private Color adaptiveSuperSampling(int pixelX, int pixelY, int depth,
                                        double minX, double maxX, double minY, double maxY) {
        // Base case: no more recursion
        if (depth == 0) {
            return averageColor(constructRaysDOF((minX + maxX) / 2, (minY + maxY) / 2));
        }

        // Sample 9 points for better accuracy
        Color[] colors = new Color[9];
        double midX = (minX + maxX) / 2;
        double midY = (minY + maxY) / 2;
        double quarterX1 = (minX + midX) / 2;
        double quarterX2 = (midX + maxX) / 2;
        double quarterY1 = (minY + midY) / 2;
        double quarterY2 = (midY + maxY) / 2;

        // Sample 9 strategic points within the pixel region
        colors[0] = averageColor(constructRaysDOF(minX, minY));
        colors[1] = averageColor(constructRaysDOF(minX, maxY));
        colors[2] = averageColor(constructRaysDOF(maxX, minY));
        colors[3] = averageColor(constructRaysDOF(maxX, maxY));
        colors[4] = averageColor(constructRaysDOF(midX, midY));
        colors[5] = averageColor(constructRaysDOF(quarterX1, quarterY1));
        colors[6] = averageColor(constructRaysDOF(quarterX1, quarterY2));
        colors[7] = averageColor(constructRaysDOF(quarterX2, quarterY1));
        colors[8] = averageColor(constructRaysDOF(quarterX2, quarterY2));

        // If colors are similar, no need for further subdivision
        if (areColorsSimilar(colors)) {
            return averageColors(colors);
        } else {
            // Recursively subdivide into four quadrants
            return averageColors(new Color[]{
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, minX, midX, minY, midY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, minX, midX, midY, maxY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, midX, maxX, minY, midY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, midX, maxX, midY, maxY),
            });
        }
    }

    /**
     * Casts DOF rays for a specific pixel and writes the result to the image
     * @param nX total number of pixels in width
     * @param nY total number of pixels in height
     * @param j pixel column index
     * @param i pixel row index
     */
    public void castRayDOF(int nX, int nY, int j, int i) {
        List<Ray> rays = constructRays(nX, nY, j, i);
        Color color = rayTracer.traceRay(rays);
        imageWriter.writePixel(j, i, color);
    }

    /**
     * Constructs multiple rays for DOF effect based on pixel coordinates
     * @param nX total number of pixels in width
     * @param nY total number of pixels in height
     * @param j pixel column index
     * @param i pixel row index
     * @return list of rays originating from different aperture points
     */
    public List<Ray> constructRays(int nX, int nY, int j, int i) {
        List<Ray> rays = new LinkedList<>();
        Random rand = threadLocalRand.get(); // Get thread-local random instance

        Ray centerRay = super.constructRay(nX, nY, j, i);

        // If no DOF effect needed, return single ray
        if (numOfRays == 1 || apertureSize == 0) {
            rays.add(centerRay);
            return rays;
        }

        // Calculate focal point where all rays should converge
        Point focalPoint = centerRay.getPoint(focalDistance / getvTo().dotProduct(centerRay.getDirection()));

        // Generate multiple rays from different aperture positions
        for (int k = 0; k < numOfRays; k++) {
            // Generate random point on circular aperture using polar coordinates
            double r = Math.sqrt(rand.nextDouble()) * (apertureSize / 2);
            double theta = rand.nextDouble() * 2 * Math.PI;

            double dx = r * Math.cos(theta);
            double dy = r * Math.sin(theta);

            // Calculate aperture point position
            Point aperturePoint = getP0()
                    .add(getvRight().scale(dx))
                    .add(getvUp().scale(dy));

            // Create ray from aperture point towards focal point
            Vector dir = focalPoint.subtract(aperturePoint);
            rays.add(new Ray(dir, aperturePoint));
        }

        return rays;
    }

    /**
     * Constructs DOF rays from specific x,y coordinates on the view plane
     * Used for Adaptive Super Sampling
     * @param x x coordinate on view plane
     * @param y y coordinate on view plane
     * @return list of rays for DOF effect
     */
    public List<Ray> constructRaysDOF(double x, double y) {
        List<Ray> rays = new LinkedList<>();
        Random rand = threadLocalRand.get(); // Get thread-local random instance

        // Calculate pixel center position on view plane
        Point pixelCenter = getP0().add(getvTo().scale(distance));
        if (x != 0) pixelCenter = pixelCenter.add(getvRight().scale(x));
        if (y != 0) pixelCenter = pixelCenter.add(getvUp().scale(y));

        // If no DOF effect needed, return single ray
        if (numOfRays == 1 || apertureSize == 0) {
            rays.add(new Ray(pixelCenter.subtract(getP0()).normalize(), getP0()));
            return rays;
        }

        // Calculate focal point for ray convergence
        Vector rayDirection = pixelCenter.subtract(getP0()).normalize();
        Point focalPoint = getP0().add(rayDirection.scale(focalDistance));

        // Generate multiple rays from different aperture positions
        for (int i = 0; i < numOfRays; i++) {
            // Generate random point on circular aperture
            double r = Math.sqrt(rand.nextDouble()) * (apertureSize / 2);
            double theta = rand.nextDouble() * 2 * Math.PI;

            double dx = r * Math.cos(theta);
            double dy = r * Math.sin(theta);

            // Calculate aperture point position
            Point aperturePoint = getP0()
                    .add(getvRight().scale(dx))
                    .add(getvUp().scale(dy));

            // Create ray from aperture point towards focal point
            Vector direction = focalPoint.subtract(aperturePoint).normalize();
            rays.add(new Ray(direction, aperturePoint));
        }

        return rays;
    }

    /**
     * Renders the image with DOF effect
     * Supports both single-threaded and multi-threaded rendering
     *
     * @throws MissingResourceException if imageWriter or rayTracer is null
     */
    public void renderImageDOF() {
        if (imageWriter == null || rayTracer == null)
            throw new MissingResourceException("Missing resource", "", "");

        if (useMultithreading) {
            renderImageDOFMultithreaded();
            return;
        }

        renderImageDOFSingleThreaded();
    }

    /**
     * Renders image using single thread with consistent pixel processing
     */
    private void renderImageDOFSingleThreaded() {
        int nX = imageWriter.nX();
        int nY = imageWriter.nY();

        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                Color color = computePixelColor(nX, nY, j, i);
                imageWriter.writePixel(j, i, color);
            }
        }
    }

    /**
     * Renders image using multiple threads for improved performance
     */
    private void renderImageDOFMultithreaded() {
        int nX = imageWriter.nX();
        int nY = imageWriter.nY();

        int threads = threadsCount > 0 ? threadsCount : Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        // Process each row in a separate thread task
        for (int i = 0; i < nY; i++) {
            final int row = i;
            executor.execute(() -> {
                for (int j = 0; j < nX; j++) {
                    Color color = computePixelColor(nX, nY, j, row);
                    imageWriter.writePixel(j, row, color);
                }
            });
        }

        // Wait for all threads to complete
        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Computes the color for a specific pixel using either ASS or regular DOF
     * This method ensures consistent behavior between single-threaded and multi-threaded rendering
     * @param nX total number of pixels in width
     * @param nY total number of pixels in height
     * @param j pixel column index
     * @param i pixel row index
     * @return computed color for the pixel
     */
    private Color computePixelColor(int nX, int nY, int j, int i) {
        if (isAdaptiveSuperSamplingOn && adaptiveDepth > 0) {
            // Use Adaptive Super Sampling
            double pixelWidth = width / nX;
            double pixelHeight = height / nY;

            // Calculate pixel center relative to view plane
            double centerX = (j - (nX - 1) / 2.0) * pixelWidth;
            double centerY = ((nY - 1) / 2.0 - i) * pixelHeight;

            // Define smaller boundaries for better sensitivity
            double halfPixelWidth = pixelWidth / 3;
            double halfPixelHeight = pixelHeight / 3;

            double minX = centerX - halfPixelWidth;
            double maxX = centerX + halfPixelWidth;
            double minY = centerY - halfPixelHeight;
            double maxY = centerY + halfPixelHeight;

            return adaptiveSuperSampling(j, i, adaptiveDepth, minX, maxX, minY, maxY);
        } else {
            // Use regular DOF rendering
            List<Ray> rays = constructRays(nX, nY, j, i);
            return averageColor(rays);
        }
    }

    // Setters with validation

    /**
     * Sets the aperture size for DOF effect
     * @param apertureSize size of aperture (must be non-negative)
     * @throws IllegalArgumentException if aperture size is negative
     */
    public void setApertureSize(double apertureSize) {
        if (apertureSize < 0) {
            throw new IllegalArgumentException("Aperture size must be non-negative");
        }
        this.apertureSize = apertureSize;
    }

    /**
     * Sets the focal distance where objects appear sharp
     * @param focalDistance distance to focal plane (must be positive)
     * @throws IllegalArgumentException if focal distance is not positive
     */
    public void setFocalDistance(double focalDistance) {
        if (focalDistance <= 0) {
            throw new IllegalArgumentException("Focal distance must be positive");
        }
        this.focalDistance = focalDistance;
    }

    /**
     * Sets the number of rays to cast per pixel for DOF effect
     * @param numOfRays number of rays (must be positive)
     * @throws IllegalArgumentException if number of rays is not positive
     */
    public void setNumOfRays(int numOfRays) {
        if (numOfRays <= 0) {
            throw new IllegalArgumentException("Number of rays must be positive");
        }
        this.numOfRays = numOfRays;
    }
    /**
     * Sets multi-threading configuration for rendering
     * @param useMultithreading whether to use multi-threading
     * @param threadsCount number of threads to use (0 for auto-detect)
     * @return this camera instance for method chaining
     */

    public Camera setMultithreading(boolean useMultithreading, int threadsCount) {
        this.useMultithreading = useMultithreading;
        this.threadsCount = threadsCount;
        return this;
    }

    /**
     * Enables or disables Adaptive Super Sampling
     * @param on true to enable ASS, false to disable
     * @return this camera instance for method chaining
     */
    public CameraWithDOF setAdaptiveSuperSampling(boolean on) {
        this.isAdaptiveSuperSamplingOn = on;
        return this;
    }

    /**
     * Sets the maximum depth for Adaptive Super Sampling recursion
     *
     * @param depth maximum recursion depth (must be non-negative)
     * @throws IllegalArgumentException if depth is negative
     */
    public void setAdaptiveDepth(int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Adaptive depth must be non-negative");
        }
        this.adaptiveDepth = depth;
    }

    /**
     * Builder class for constructing CameraWithDOF instances
     * Provides a fluent interface for setting camera parameters
     */
    public static class Builder {
        private final CameraWithDOF camera;

        /**
         * Creates a new builder with default camera settings
         */
        public Builder() {
            this.camera = new CameraWithDOF();
        }

        /**
         * Creates a new builder with existing camera settings
         * @param camera existing camera to copy settings from
         */
        public Builder(CameraWithDOF camera) {
            this.camera = camera; // clone if needed
        }

        /**
         * Sets the camera location
         * @param p0 camera position point
         * @return this builder for method chaining
         * @throws IllegalArgumentException if point is null
         */
        public Builder setLocation(Point p0) {
            if (p0 == null) {
                throw new IllegalArgumentException("Location point cannot be null");
            }
            camera.setP0(p0);
            return this;
        }

        /**
         * Sets the camera direction using direction vectors
         * @param vTo direction vector (towards target)
         * @param vUp up vector for camera orientation
         * @return this builder for method chaining
         * @throws IllegalArgumentException if vectors are null
         */
        public Builder setDirection(Vector vTo, Vector vUp) {
            if (vTo == null || vUp == null) {
                throw new IllegalArgumentException("Vectors cannot be null");
            }
            camera.setDirection(vTo, vUp);
            return this;
        }

        /**
         * Sets the camera direction using target point and up vector
         * @param pAim target point to look at
         * @param vUp up vector for camera orientation
         * @return this builder for method chaining
         * @throws IllegalArgumentException if point or vector is null
         */
        public Builder setDirection(Point pAim, Vector vUp) {
            if (pAim == null || vUp == null) {
                throw new IllegalArgumentException("Point or vector cannot be null");
            }
            camera.setDirection(pAim, vUp);
            return this;
        }

        /**
         * Sets the camera direction using only target point
         * @param pAim target point to look at
         * @return this builder for method chaining
         * @throws IllegalArgumentException if point is null
         */
        public Builder setDirection(Point pAim) {
            if (pAim == null) {
                throw new IllegalArgumentException("Point cannot be null");
            }
            camera.setDirection(pAim);
            return this;
        }

        /**
         * Sets the view plane size
         * @param width view plane width
         * @param height view plane height
         * @return this builder for method chaining
         * @throws IllegalArgumentException if width or height is not positive
         */
        public Builder setVpSize(double width, double height) {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Width and height must be positive");
            }
            camera.setVpSize(width, height);
            return this;
        }

        /**
         * Sets the distance from camera to view plane
         * @param distance distance to view plane
         * @return this builder for method chaining
         * @throws IllegalArgumentException if distance is not positive
         */
        public Builder setVpDistance(double distance) {
            if (distance <= 0) {
                throw new IllegalArgumentException("Distance must be positive");
            }
            camera.setVpDistance(distance);
            return this;
        }

        /**
         * Sets the image resolution
         * @param nX number of pixels in width
         * @param nY number of pixels in height
         * @return this builder for method chaining
         * @throws IllegalArgumentException if resolution is not positive
         */
        public Builder setResolution(int nX, int nY) {
            if (nX <= 0 || nY <= 0) {
                throw new IllegalArgumentException("Resolution must be positive");
            }
            camera.setResolution(nX, nY);
            return this;
        }

        /**
         * Sets the ray tracer for the camera
         * @param scene scene to render
         * @param rayTracerType type of ray tracer to use
         * @return this builder for method chaining
         */
        public Builder setRayTracer(Scene scene, RayTracerType rayTracerType) {
            camera.setRayTracer(scene, rayTracerType);
            return this;
        }

        /**
         * Sets the aperture size for DOF effect
         * @param apertureSize aperture size
         * @return this builder for method chaining
         */
        public Builder setApertureSize(double apertureSize) {
            camera.setApertureSize(apertureSize);
            return this;
        }

        /**
         * Sets the focal distance
         * @param focalDistance focal distance
         * @return this builder for method chaining
         */
        public Builder setFocalDistance(double focalDistance) {
            camera.setFocalDistance(focalDistance);
            return this;
        }

        /**
         * Sets the number of rays per pixel
         * @param numOfRays number of rays
         * @return this builder for method chaining
         */
        public Builder setNumOfRays(int numOfRays) {
            camera.setNumOfRays(numOfRays);
            return this;
        }

        /**
         * Enables or disables Adaptive Super Sampling
         * @param on true to enable ASS
         * @return this builder for method chaining
         */
        public Builder setAdaptiveSuperSampling(boolean on) {
            camera.setAdaptiveSuperSampling(on);
            return this;
        }

        /**
         * Sets the maximum depth for ASS recursion
         * @param depth maximum recursion depth
         * @return this builder for method chaining
         */
        public Builder setAdaptiveDepth(int depth) {
            camera.setAdaptiveDepth(depth);
            return this;
        }

        /**
         * Sets multi-threading configuration
         * @param useMultithreading whether to use multi-threading
         * @param threadsCount number of threads to use
         * @return this builder for method chaining
         */
        public Builder setMultithreading(boolean useMultithreading, int threadsCount) {
            camera.setMultithreading(useMultithreading, threadsCount);
            return this;
        }

        /**
         * Builds and validates the camera instance
         * @return configured camera instance
         * @throws MissingResourceException if required parameters are missing
         */
        public CameraWithDOF build() {
            if (camera.getP0() == null) {
                throw new java.util.MissingResourceException("Missing location", "CameraWithDOF", "p0");
            }
            if (camera.getvTo() == null || camera.getvUp() == null) {
                throw new java.util.MissingResourceException("Missing direction vectors", "CameraWithDOF", "vTo/vUp");
            }
            if (camera.width == 0 || camera.height == 0 || camera.distance == 0) {
                throw new java.util.MissingResourceException("Missing view plane size or distance", "CameraWithDOF", "width/height/distance");
            }
            return camera;
        }
    }

    // Helper methods

    /**
     * Averages the colors from multiple rays by tracing each ray
     * @param rays list of rays to trace
     * @return average color from all rays
     */
    private Color averageColor(List<Ray> rays) {
        Color sum = Color.BLACK;
        for (Ray ray : rays) {
            sum = sum.add(rayTracer.traceRay(ray));
        }
        return sum.reduce(rays.size());
    }

    /**
     * Averages an array of colors
     * @param colors array of colors to average
     * @return average color
     */
    private Color averageColors(Color[] colors) {
        Color sum = Color.BLACK;
        for (Color c : colors) {
            sum = sum.add(c);
        }
        return sum.reduce(colors.length);
    }

    /**
     * Checks if an array of colors are similar enough to avoid further subdivision
     * Uses both individual color comparison and variance analysis
     * @param colors array of colors to compare
     * @return true if colors are similar, false if more subdivision is needed
     */
    private boolean areColorsSimilar(Color[] colors) {
        final double threshold = 3.0; // Low threshold for high sensitivity

        // Check if all colors are similar to the first one
        for (int i = 1; i < colors.length; i++) {
            if (!isSimilar(colors[0], colors[i])) {
                return false;
            }
        }
        // Additional check: overall variance
        double avgR = 0, avgG = 0, avgB = 0;
        for (Color c : colors) {
            avgR += c.getColor().getRed();
            avgG += c.getColor().getGreen();
            avgB += c.getColor().getBlue();
        }
        avgR /= colors.length;
        avgG /= colors.length;
        avgB /= colors.length;
        // Calculate variance for each color component
        double varianceR = 0, varianceG = 0, varianceB = 0;
        for (Color c : colors) {
            varianceR += Math.pow(c.getColor().getRed() - avgR, 2);
            varianceG += Math.pow(c.getColor().getGreen() - avgG, 2);
            varianceB += Math.pow(c.getColor().getBlue() - avgB, 2);
        }
        varianceR /= colors.length;
        varianceG /= colors.length;
        varianceB /= colors.length;

        // If variance is high, colors are not similar
        final double varianceThreshold = 25.0;
        return varianceR <= varianceThreshold &&
                varianceG <= varianceThreshold &&
                varianceB <= varianceThreshold;
    }

    /**
     * Checks if two colors are similar within a given threshold
     *
     * @param c1 first color
     * @param c2 second color
     * @return true if colors are similar, false otherwise
     */
    private boolean isSimilar(Color c1, Color c2) {
        double diffR = Math.abs(c1.getColor().getRed() - c2.getColor().getRed());
        double diffG = Math.abs(c1.getColor().getGreen() - c2.getColor().getGreen());
        double diffB = Math.abs(c1.getColor().getBlue() - c2.getColor().getBlue());
        return diffR <= 3.0 && diffG <= 3.0 && diffB <= 3.0;
    }
}