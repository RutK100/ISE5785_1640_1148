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
 * Test class for rendering a beautiful scene of flowers in a vase
 */
class SomeFlowers2 {
    private static Scene scene = new Scene("Flowers");

    /**
     * Main test method that creates and renders a complete scene with flowers in a vase
     */
    @Test
    void flowersInVase() {
        scene = new Scene("MP1")
                .setAmbientLight(new AmbientLight(new Color(60, 55, 50))); // Warm ambient light

        // Create scene components
        createWallBackgroundWithLilacTriangles();
        createTable();
        createNarrowTurquoiseVase();

        // Create flowers at different heights and positions - moved down and behind the vase
        createRealisticFlower(new Point(50, 65, -175), 1);    // Right flower - moved down and behind
        createRealisticFlower(new Point(0, 85, -165), 2);     // Central highest flower - moved down and behind
        createRealisticFlower(new Point(-15, 60, -195), 3);   // Left low flower - moved down and behind
        createRealisticFlower(new Point(20, 70, -190), 4);    // Right-center flower - moved down and behind
        createRealisticFlower(new Point(-50, 60, -180), 5);   // Additional left extreme flower - moved down and behind


        // Gentle lighting - less intense
        scene.lights.add(
                new SpotLight(
                        new Vector(0, -1, 0),  // Directly from top to bottom
                        new Point(0, 250, -200),  // Right above the vase (X=0, Z=-200 like the vase)
                        new Color(180, 170, 160)  // Gentle warm light
                ).setKl(0.0002).setKq(0.00002) // Very gentle
        );

        scene.lights.add(
                new SpotLight(
                        new Vector(0.8, -0.8, -1),
                        new Point(-80, 100, 150),
                        new Color(150, 160, 180)  // Gentle cool light and less strong
                ).setKl(0.00015).setKq(0.000015) // Less intensive
        );

        CameraWithDOF camera2 = new CameraWithDOF.Builder()
                .setLocation(new Point(0, 30, 400))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(250, 250)
                .setResolution(800, 800)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(0)
                .setFocalDistance(622.2)
                .setNumOfRays(1)
                .setMultithreading(true, 0) // Enable multithreading with auto thread count
                .build();

        // Enable adaptive super sampling
        camera2.setAdaptiveSuperSampling(true).setAdaptiveDepth(4);

        // Render the image using multithreading
        camera2.renderImage();
        camera2.writeToImage("SomeFlowers2");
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
                                .setKd(0.7)   // Slight reduction in diffusion (was 0.9)
                                .setKs(0.7)   // Increase shine (was 0.2)
                                .setNsh(60))  // Increase shine sharpness (was 30)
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
     * Creates a realistic flower with stem, leaves, and colorful petals
     * @param center The center point of the flower head
     * @param index The flower index for color variation
     */
    private void createRealisticFlower(Point center, int index) {
        // Calculate stem starting point - stems start from the end of the vase (Y=32, behind it)
        Point stemStart = new Point(center.getd1() * 0.15, 32, center.getd3() - 5); // Updated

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


        // Array of flower center colors
        Color[] flowerColors = {
                new Color(255, 220, 50),
                new Color(255, 255, 100),
                new Color(255, 200, 80),
                new Color(255, 240, 150),
                new Color(255, 180, 60)
        };

        // Create flower center
        scene.geometries.add(
                new Sphere(6, center)
                        .setEmission(flowerColors[index % flowerColors.length])
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setNsh(100))
        );

        // Array of petal color sets for different flowers
        Color[][] petalColors = {
                {new Color(255, 192, 203), new Color(255, 182, 193), new Color(255, 160, 180)},
                {new Color(255, 20, 147), new Color(255, 105, 180), new Color(255, 69, 142)},  // Fuchsia pink instead of purple
                {new Color(220, 20, 60), new Color(255, 69, 80), new Color(200, 50, 70)},      // Red shades instead of white
                {new Color(255, 180, 120), new Color(255, 200, 140), new Color(255, 160, 100)},
                {new Color(255, 130, 170), new Color(255, 150, 190), new Color(255, 110, 150)}
        };

        Color[] colors = petalColors[index % petalColors.length];

        // Create outer ring of petals
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            double radius = 10;
            double dx = Math.cos(angle) * radius;
            double dy = Math.sin(angle) * radius * 0.8;

            scene.geometries.add(
                    new Sphere(5, new Point(
                            center.getd1() + dx,
                            center.getd2() + dy,
                            center.getd3() + (i % 3) - 1))
                            .setEmission(colors[i % colors.length])
                            .setMaterial(new Material().setKd(0.6).setKs(0.4).setNsh(70))
            );
        }

        // Create inner ring of smaller petals
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60 + 30);
            double radius = 7;
            double dx = Math.cos(angle) * radius;
            double dy = Math.sin(angle) * radius * 0.7;

            scene.geometries.add(
                    new Sphere(3, new Point(
                            center.getd1() + dx,
                            center.getd2() + dy,
                            center.getd3() + ((i % 2) * 0.5)))
                            .setEmission(colors[(i + 1) % colors.length])
                            .setMaterial(new Material().setKd(0.7).setKs(0.3).setNsh(60))
            );
        }
    }

    /**
     * Creates leaves along the flower stem
     * @param stemStart Starting point of the stem
     * @param flowerCenter Center point of the flower
     * @param index Flower index for variation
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
                case 0: leafDirection = new Vector(0.3, 0, 0); break;  // Less extreme
                case 1: leafDirection = new Vector(-0.3, 0, 0); break; // Less extreme
                default: leafDirection = new Vector(0, 0, 0.3); break; // Less extreme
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
        Point topLeft = new Point(-wallWidth/2, baseY + wallHeight, wallZ);
        Point topRight = new Point(wallWidth/2, baseY + wallHeight, wallZ);
        Point bottomLeft = new Point(-wallWidth/2, baseY, wallZ);
        Point bottomRight = new Point(wallWidth/2, baseY, wallZ);

        // Middle points for triangle division
        Point topMiddle = new Point(0, baseY + wallHeight, wallZ);
        Point middleMiddle = new Point(0, baseY + wallHeight/2, wallZ);
        Point bottomMiddle = new Point(0, baseY, wallZ);
        Point leftMiddle = new Point(-wallWidth/2, baseY + wallHeight/2, wallZ);
        Point rightMiddle = new Point(wallWidth/2, baseY + wallHeight/2, wallZ);

        // Additional points for complex design - like in original
        Point quarterLeft = new Point(-wallWidth/4, baseY + wallHeight*0.75, wallZ);
        Point quarterRight = new Point(wallWidth/4, baseY + wallHeight*0.75, wallZ);
        Point quarterLeftLow = new Point(-wallWidth/4, baseY + wallHeight*0.25, wallZ);
        Point quarterRightLow = new Point(wallWidth/4, baseY + wallHeight*0.25, wallZ);

        // New additional points - not too many!
        Point leftTop = new Point(-wallWidth/6, baseY + wallHeight*0.85, wallZ);
        Point rightTop = new Point(wallWidth/6, baseY + wallHeight*0.85, wallZ);
        Point leftBottom = new Point(-wallWidth/6, baseY + wallHeight*0.15, wallZ);
        Point rightBottom = new Point(wallWidth/6, baseY + wallHeight*0.15, wallZ);

        int colorIndex = 0;

        // Original triangles - exactly as they were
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

        // Only a few additional triangles - not too many!
        // Triangles in upper section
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

        // Triangles in lower section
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

        // Small additional triangles in middle for details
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
}