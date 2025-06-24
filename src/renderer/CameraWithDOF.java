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

public class CameraWithDOF extends Camera {

    private double apertureSize = 0;
    private double focalDistance = 1000;
    private int numOfRays = 1;

    private static final Random rand = new Random();

    public CameraWithDOF(Point p0, Vector vTo, Vector vUp) {
        super(p0, vTo, vUp);
    }

    public CameraWithDOF() {
        super();
    }

    @Override
    public Camera setMultithreading(boolean useMultithreading, int threadsCount) {
        this.useMultithreading = useMultithreading;
        this.threadsCount = threadsCount;
        return this;
    }

    public CameraWithDOF setAdaptiveSuperSampling(boolean on) {
        this.isAdaptiveSuperSamplingOn = on;
        return this;
    }

    public CameraWithDOF setAdaptiveDepth(int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Adaptive depth must be non-negative");
        }
        this.adaptiveDepth = depth;
        return this;
    }

    private Color adaptiveSuperSampling(int pixelX, int pixelY, int depth, double minX, double maxX, double minY, double maxY) {
        if (depth == 0) {
            return averageColor(constructRaysDOF((minX + maxX) / 2, (minY + maxY) / 2));
        }

        Color[] colors = new Color[5];
        double midX = (minX + maxX) / 2;
        double midY = (minY + maxY) / 2;

        colors[0] = averageColor(constructRaysDOF(minX, minY));
        colors[1] = averageColor(constructRaysDOF(minX, maxY));
        colors[2] = averageColor(constructRaysDOF(maxX, minY));
        colors[3] = averageColor(constructRaysDOF(maxX, maxY));
        colors[4] = averageColor(constructRaysDOF(midX, midY));

        if (areColorsSimilar(colors)) {
            return averageColors(colors);
        } else {
            return averageColors(new Color[]{
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, minX, midX, minY, midY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, minX, midX, midY, maxY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, midX, maxX, minY, midY),
                    adaptiveSuperSampling(pixelX, pixelY, depth - 1, midX, maxX, midY, maxY),
            });
        }
    }


    public void castRayDOF(int nX, int nY, int j, int i) {
        List<Ray> rays = constructRays(nX, nY, j, i);
        Color color = rayTracer.traceRay(rays);
        imageWriter.writePixel(j, i, color);
    }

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
     * New function for ASS: constructs DOF rays from x,y coordinates (not pixel indices)
     */
    public List<Ray> constructRaysDOF(double x, double y) {
        List<Ray> rays = new LinkedList<>();

        Point pixelCenter = getP0()
                .add(getvTo().scale(distance))
                .add(getvRight().scale(x))
                .add(getvUp().scale(y));

        if (numOfRays == 1 || apertureSize == 0) {
            rays.add(new Ray(pixelCenter.subtract(getP0()), getP0()));
            return rays;
        }

        // תיקון החישוב של הנקודה המוקדת
        Vector rayDirection = pixelCenter.subtract(getP0()).normalize();
        Point focalPoint = pixelCenter.add(rayDirection.scale(focalDistance));

        for (int i = 0; i < numOfRays; i++) {
            double r = Math.sqrt(rand.nextDouble()) * (apertureSize / 2);
            double theta = rand.nextDouble() * 2 * Math.PI;

            double dx = r * Math.cos(theta);
            double dy = r * Math.sin(theta);

            Point aperturePoint = getP0()
                    .add(getvRight().scale(dx))
                    .add(getvUp().scale(dy));

            rays.add(new Ray(focalPoint.subtract(aperturePoint), aperturePoint));
        }

        return rays;
    }

    /**
     * תיקון הבעיה הרקורסיבית - renderImageDOF מתוקן
     */
    public CameraWithDOF renderImageDOF() {
        if (imageWriter == null || rayTracer == null)
            throw new MissingResourceException("Missing resource", "", "");

        if (useMultithreading) {
            renderImageDOFMultithreaded();
            return this;
        }

        // הלוגיקה הרגילה ללא multithreading
        int nX = imageWriter.nX();
        int nY = imageWriter.nY();

        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                Color color;
                if (isAdaptiveSuperSamplingOn && adaptiveDepth > 0) {
                    double pixelWidth = width / nX;
                    double pixelHeight = height / nY;
                    double x0 = (j - nX / 2.0) * pixelWidth;
                    double x1 = x0 + pixelWidth;
                    double y0 = (nY / 2.0 - i) * pixelHeight;
                    double y1 = y0 - pixelHeight;
                    color = adaptiveSuperSampling(j, i, adaptiveDepth, x0, x1, y1, y0);
                } else {
                    List<Ray> rays = constructRays(nX, nY, j, i);
                    color = averageColor(rays);
                }
                imageWriter.writePixel(j, i, color);
            }
        }
        return this;
    }

    private void renderImageDOFMultithreaded() {
        int nX = imageWriter.nX();
        int nY = imageWriter.nY();

        int threads = threadsCount > 0 ? threadsCount : Runtime.getRuntime().availableProcessors();
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < nY; i++) {
            final int row = i;
            executor.execute(() -> {
                for (int j = 0; j < nX; j++) {
                    List<Ray> rays = constructBeam(nX, nY, j, row);
                    Color pixelColor = averageColor(rays);
                    imageWriter.writePixel(j, row, pixelColor);
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Constructs a beam of rays for a specific pixel
     * @param nX number of pixels in width
     * @param nY number of pixels in height
     * @param j pixel column index
     * @param i pixel row index
     * @return list of rays for the pixel
     */
    public List<Ray> constructBeam(int nX, int nY, int j, int i) {
        return constructRays(nX, nY, j, i);
    }

    // Setters עם validation
    public void setApertureSize(double apertureSize) {
        if (apertureSize < 0) {
            throw new IllegalArgumentException("Aperture size must be non-negative");
        }
        this.apertureSize = apertureSize;
    }

    public void setFocalDistance(double focalDistance) {
        if (focalDistance <= 0) {
            throw new IllegalArgumentException("Focal distance must be positive");
        }
        this.focalDistance = focalDistance;
    }

    public void setNumOfRays(int numOfRays) {
        if (numOfRays <= 0) {
            throw new IllegalArgumentException("Number of rays must be positive");
        }
        this.numOfRays = numOfRays;
    }

    // Getters
    public double getApertureSize() {
        return apertureSize;
    }

    public double getFocalDistance() {
        return focalDistance;
    }

    public int getNumOfRays() {
        return numOfRays;
    }

    // Builder class מתוקן
    public static class Builder {
        private final CameraWithDOF camera;

        public Builder() {
            this.camera = new CameraWithDOF();
        }

        public Builder(CameraWithDOF camera) {
            this.camera = camera; // clone if needed
        }

        public Builder setLocation(Point p0) {
            if (p0 == null) {
                throw new IllegalArgumentException("Location point cannot be null");
            }
            camera.setP0(p0);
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

        public Builder setAdaptiveSuperSampling(boolean on) {
            camera.setAdaptiveSuperSampling(on);
            return this;
        }

        public Builder setAdaptiveDepth(int depth) {
            camera.setAdaptiveDepth(depth);
            return this;
        }

        public Builder setMultithreading(boolean useMultithreading, int threadsCount) {
            camera.setMultithreading(useMultithreading, threadsCount);
            return this;
        }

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
    private Color averageColor(List<Ray> rays) {
        Color sum = Color.BLACK;
        for (Ray ray : rays) {
            sum = sum.add(rayTracer.traceRay(ray));
        }
        return sum.reduce(rays.size());
    }

    private Color averageColors(Color[] colors) {
        Color sum = Color.BLACK;
        for (Color c : colors) {
            sum = sum.add(c);
        }
        return sum.reduce(colors.length);
    }

    private boolean areColorsSimilar(Color[] colors) {
        final double threshold = 20.0; // אפשר לכוון רגישות לפי צורך

        for (int i = 1; i < colors.length; i++) {
            if (!isSimilar(colors[0], colors[i], threshold)) {
                return false;
            }
        }
        return true;
    }

    private boolean isSimilar(Color c1, Color c2, double threshold) {
        double diffR = Math.abs(c1.getColor().getRed() - c2.getColor().getRed());
        double diffG = Math.abs(c1.getColor().getGreen() - c2.getColor().getGreen());
        double diffB = Math.abs(c1.getColor().getBlue() - c2.getColor().getBlue());
        return diffR <= threshold && diffG <= threshold && diffB <= threshold;
    }
}