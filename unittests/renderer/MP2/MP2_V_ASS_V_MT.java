package renderer.MP2;

import geometries.Cylinder;
import geometries.Plane;
import geometries.Sphere;
import geometries.Triangle;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import renderer.CameraWithDOF;
import renderer.RayTracerType;
import scene.Scene;

/**
 * Test class for rendering a scene with flowers in a vase using multithreading,
 * adaptive super sampling, and depth of field effects.
 */
public class MP2_V_ASS_V_MT {

    private static Scene scene = new Scene("Flowers");

    /**
     * Main test method that creates and renders a complete scene with flowers in a vase
     * using multithreading for improved performance
     */
    @Test
    void flowersInVase() {
        scene = new Scene("MP2_V_ASS_V_MT")
                .setAmbientLight(new AmbientLight(new Color(60, 55, 50))); // Warm ambient light

        // Create scene components
        createWallBackgroundWithLilacTriangles();
        createTable();
        createNarrowTurquoiseVase();

        // Add flowers at different distances for DOF effect
        scene.geometries.add(
                // Front flower - closest to camera (sharpest focus)
                new Sphere(13, new Point(-40, 70, -180))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                // Middle flower - medium distance
                new Sphere(13, new Point(10, 80, -220))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                // Back flower - farthest (will be blurred)
                new Sphere(13, new Point(60, 65, -280))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // Create stems and leaves for each flower
        createRealisticFlower(new Point(-40, 70, -180), 1);  // Front flower
        createRealisticFlower(new Point(10, 80, -220), 2);   // Middle flower
        createRealisticFlower(new Point(60, 65, -280), 3);   // Back flower

        // Add smaller petals around flowers
        addSmallerPetalsAround_Flowers(new Point(-40, 70, -180), -180);  // Close
        addSmallerPetalsAround_Flowers(new Point(10, 80, -220), -220);   // Medium
        addSmallerPetalsAround_Flowers(new Point(60, 65, -280), -280);   // Far

        // Gentle lighting setup
        scene.lights.add(
                new SpotLight(
                        new Vector(0, -1, 0),  // Directly from top to bottom
                        new Point(0, 250, -200),  // Right above the vase
                        new Color(180, 170, 160)  // Gentle warm light
                ).setKl(0.0002).setKq(0.00002) // Very gentle attenuation
        );

        scene.lights.add(
                new SpotLight(
                        new Vector(0.8, -0.8, -1),
                        new Point(-80, 100, 150),
                        new Color(150, 160, 180)  // Gentle cool light
                ).setKl(0.00015).setKq(0.000015) // Less intensive
        );

        // Create camera with Depth of Field (DOF) effect and multithreading
        CameraWithDOF camera2 = new CameraWithDOF.Builder()
                .setLocation(new Point(0, 30, 400))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(250, 250)
                .setResolution(1000, 1000)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(35)
                .setFocalDistance(622.2)
                .setNumOfRays(200)
                .setMultithreading(true, 0) // Enable multithreading with auto thread count
                .build();

        // Enable adaptive super sampling
        camera2.setAdaptiveSuperSampling(true).setAdaptiveDepth(4);

        // Render the image using multithreading
        camera2.renderImageDOF();
        camera2.writeToImage("MP2_V_ASS_V_MT");
    }

    /**
     * Creates a brown wooden table surface using a plane geometry
     */
    private void createTable() {
        scene.geometries.add(
                new Plane(
                        new Point(0, -60, -200),
                        new Vector(0, 1, 0)
                ).setEmission(new Color(139, 90, 43))  // Brown color
                        .setMaterial(new Material()
                                .setKd(0.7)   // Slight reduction in diffusion
                                .setKs(0.7)   // Increase shine
                                .setNsh(60))  // Increase shine sharpness
        );
    }

    /**
     * Creates a narrow turquoise vase using multiple spheres stacked vertically
     */
    private void createNarrowTurquoiseVase() {
        // Bottom sphere - base of the vase
        scene.geometries.add(
                new Sphere(25, new Point(0, -45, -200))
                        .setEmission(new Color(64, 224, 208))
                        .setMaterial(new Material().setKd(0.7).setKs(0.4).setNsh(80))
        );
        // Second sphere
        scene.geometries.add(
                new Sphere(20, new Point(0, -10, -200))
                        .setEmission(new Color(72, 209, 204))
                        .setMaterial(new Material().setKd(0.6).setKs(0.5).setNsh(90))
        );
        // Third sphere
        scene.geometries.add(
                new Sphere(16, new Point(0, 20, -200))
                        .setEmission(new Color(95, 158, 160))
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setNsh(100))
        );
    }

    /**
     * Creates leaves along the flower stem
     *
     * @param stemStart    Starting point of the stem
     * @param flowerCenter Center point of the flower
     * @param index        Flower index for variation
     */
    private void createLeavesOnStem(Point stemStart, Point flowerCenter, int index) {
        Vector stemVector = flowerCenter.subtract(stemStart);
        double stemLength = stemVector.length();

        if (stemLength < 0.1) {
            stemVector = new Vector(0, 1, 0);
            stemLength = 10;
        }

        Vector stemDirection = stemVector.normalize();
        int numLeaves = 2 + (index % 2);

        // Create leaves at different positions along the stem
        for (int i = 0; i < numLeaves; i++) {
            double t = 0.3 + (i * 0.3);
            Point leafBase = stemStart.add(stemDirection.scale(stemLength * t));

            Vector leafDirection;
            switch (i % 3) {
                case 0:
                    leafDirection = new Vector(0.3, 0, 0);
                    break;
                case 1:
                    leafDirection = new Vector(-0.3, 0, 0);
                    break;
                default:
                    leafDirection = new Vector(0, 0, 0.3);
                    break;
            }

            // Create leaf segments using small spheres
            for (int j = 0; j < 6; j++) {
                double leafT = j / 3.0;
                double leafSize = 2.5 * Math.sin(Math.PI * leafT);
                if (leafSize < 0.1) leafSize = 0.1;

                double scaleValue = 6 * leafT;
                if (Math.abs(scaleValue) < 0.01) scaleValue = 0.01;

                Point leafPoint = leafBase.add(leafDirection.scale(scaleValue));

                scene.geometries.add(
                        new Sphere(leafSize, leafPoint)
                                .setEmission(new Color(50, 150, 50))
                                .setMaterial(new Material().setKd(0.7).setKs(0.3).setNsh(40))
                );
            }
        }
    }

    /**
     * Creates a geometric wall background using multiple triangles in lilac colors
     */
    private void createWallBackgroundWithLilacTriangles() {
        Material wallMat = new Material().setKd(0.9).setKs(0.1).setNsh(10);

        // Array of 5 colors in darker purple-lilac shades
        Color[] lilacColors = {
                new Color(180, 150, 200), // Dark purple-lilac
                new Color(160, 130, 180), // Darker purple
                new Color(200, 170, 220), // Medium lilac
                new Color(170, 140, 190), // Deep purple-lilac
                new Color(190, 160, 210)  // Dark lilac
        };

        // Create complex wall with many triangles in geometric style
        double wallZ = -300;  // Move wall further back
        int wallWidth = 600;  // Widen the wall
        int wallHeight = 300; // Raise the wall
        int baseY = -60;      // Start from table level

        // Main wall corner points
        Point topLeft = new Point(-wallWidth / 2, baseY + wallHeight, wallZ);
        Point topRight = new Point(wallWidth / 2, baseY + wallHeight, wallZ);
        Point bottomLeft = new Point(-wallWidth / 2, baseY, wallZ);
        Point bottomRight = new Point(wallWidth / 2, baseY, wallZ);

        // Middle points for triangle division
        Point topMiddle = new Point(0, baseY + wallHeight, wallZ);
        Point middleMiddle = new Point(0, baseY + wallHeight / 2, wallZ);
        Point bottomMiddle = new Point(0, baseY, wallZ);
        Point leftMiddle = new Point(-wallWidth / 2, baseY + wallHeight / 2, wallZ);
        Point rightMiddle = new Point(wallWidth / 2, baseY + wallHeight / 2, wallZ);

        // Additional points for complex design
        Point quarterLeft = new Point(-wallWidth / 4, baseY + wallHeight * 0.75, wallZ);
        Point quarterRight = new Point(wallWidth / 4, baseY + wallHeight * 0.75, wallZ);
        Point quarterLeftLow = new Point(-wallWidth / 4, baseY + wallHeight * 0.25, wallZ);
        Point quarterRightLow = new Point(wallWidth / 4, baseY + wallHeight * 0.25, wallZ);

        // Additional detail points
        Point leftTop = new Point(-wallWidth / 6, baseY + wallHeight * 0.85, wallZ);
        Point rightTop = new Point(wallWidth / 6, baseY + wallHeight * 0.85, wallZ);
        Point leftBottom = new Point(-wallWidth / 6, baseY + wallHeight * 0.15, wallZ);
        Point rightBottom = new Point(wallWidth / 6, baseY + wallHeight * 0.15, wallZ);

        int colorIndex = 0;

        // Main triangular divisions
        scene.geometries.add(
                new Triangle(topLeft, topMiddle, leftMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(topMiddle, topRight, rightMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(leftMiddle, middleMiddle, bottomLeft)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(middleMiddle, rightMiddle, bottomRight)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(topMiddle, quarterLeft, middleMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(topMiddle, quarterRight, middleMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(middleMiddle, quarterLeftLow, bottomMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(middleMiddle, quarterRightLow, bottomMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(leftMiddle, quarterLeft, middleMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(rightMiddle, quarterRight, middleMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(quarterLeftLow, bottomMiddle, bottomLeft)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(quarterRightLow, bottomMiddle, bottomRight)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        // Additional detail triangles
        scene.geometries.add(
                new Triangle(quarterLeft, leftTop, topMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(quarterRight, rightTop, topMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(quarterLeftLow, leftBottom, bottomMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(quarterRightLow, rightBottom, bottomMiddle)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(leftTop, middleMiddle, leftBottom)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );

        scene.geometries.add(
                new Triangle(rightTop, middleMiddle, rightBottom)
                        .setEmission(lilacColors[colorIndex++ % lilacColors.length])
                        .setMaterial(wallMat)
        );
    }

    /**
     * Adds smaller petals around the flower centers
     *
     * @param center The center point of the flower
     * @param z      The z-coordinate for the petals
     */
    private void addSmallerPetalsAround_Flowers(Point center, double z) {
        double radius = 25; // Smaller radius for petals
        Color[] pinks = {
                new Color(255, 105, 180),
                new Color(255, 182, 193),
                new Color(219, 112, 147),
                new Color(255, 160, 122)
        };
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60);
            double dx = Math.cos(angle) * radius;
            double dy = Math.sin(angle) * radius;
            scene.geometries.add(
                    new Sphere(13, new Point(center.getd1() + dx, center.getd2() + dy, z))
                            .setEmission(pinks[i % pinks.length])
                            .setMaterial(new Material().setKd(0.4).setKs(0.4).setNsh(50))
            );
        }
    }

    /**
     * Creates a realistic flower with stem and leaves
     *
     * @param center The center point of the flower
     * @param index  The flower index for variation
     */
    private void createRealisticFlower(Point center, int index) {
        // Calculate stem starting point - stems start from the end of the vase
        Point stemStart = new Point(center.getd1() * 0.15, 32, center.getd3() - 5);

        Vector stemVector = center.subtract(stemStart);
        double stemLength = stemVector.length();

        if (stemLength < 0.1) {
            stemVector = new Vector(0, 1, 0);
            stemLength = 10;
        }

        Vector stemDirection = stemVector.normalize();
        Ray stemAxis = new Ray(stemDirection, stemStart);

        scene.geometries.add(
                new Cylinder(stemLength, 1.5, stemAxis)
                        .setEmission(new Color(34, 139, 34))
                        .setMaterial(new Material().setKd(0.8).setKs(0.2).setNsh(30))
        );

        if (index < 3) {
            createLeavesOnStem(stemStart, center, index);
        }
    }
}