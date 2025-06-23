package renderer;

import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import geometries.*;
import primitives.*;
import scene.Scene;

public class minip1 {

    private static Scene scene = new Scene("Minip1");
    /**
     * Test rendering a scene with Depth of Field effect using three colored balloons
     * placed at different depths. The green balloon is in focus, while the red and blue
     * balloons are closer and farther, and will appear blurred.
     */
    @Test
    void depthOfField_ThreeBalloons() {
        // Create a new scene with dark background and soft ambient light
        scene = new Scene("DOF - Three Balloons")
                .setBackground(new Color(30, 30, 30))
                .setAmbientLight(new AmbientLight(new Color(50, 50, 50)));

        // Add three balloons (spheres) at different Z positions
        scene.geometries.add(
                // Left red balloon - closer to the camera
                new Sphere(80, new Point(-120, 0, -500))
                        .setEmission(new Color(255, 0, 0))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                // Center green balloon - at the focus distance
                new Sphere(80, new Point(0, 0, -800))
                        .setEmission(new Color(0, 255, 0))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                // Right blue balloon - farther away from the camera
                new Sphere(80, new Point(120, 0, -1100))
                        .setEmission(new Color(0, 0, 255))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // Add a soft spotlight coming from above to illuminate the balloons
        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 600, 600)
                ).setKl(0.00001).setKq(0.000005)
        );

        new CameraWithDOF.Builder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(45)     // Size of the aperture (larger = more blur)
                .setFocalDistance(1100)  // Focus distance (red balloon)
                .setNumOfRays(300)
                .build()
                .renderImage()
                .writeToImage("1_DOF_ThreeBalloons");
    }

    /**
     * Test rendering a scene with Depth of Field effect.
     * Three pink-colored spheres are placed at different depths:
     * one close, one in focus, and one far away.
     */
    @Test
    void depthOfField_Pink() {
        // Create a scene with soft background and ambient light
        scene = new Scene("DOF - Pink ")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));

        // Three pink spheres at different depths
        scene.geometries.add(
                new Sphere(80, new Point(-120, 0, -400))  // Left – close to camera
                        .setEmission(new Color(255, 105, 180))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(0, 0, -800))     // Center – at focus distance
                        .setEmission(new Color(255, 182, 193))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(120, 0, -1200))  // Right – far from camera
                        .setEmission(new Color(219, 112, 147))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );




        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 500, 500)
                ).setKl(0.00001).setKq(0.000005)
        );

        // יצירת מצלמה עם DOF, כולל renderImageDOF
        CameraWithDOF camera = new CameraWithDOF.Builder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(35) // Size of the aperture (larger = more blur)
                .setFocalDistance(1200) // Focus distance (red balloon)
                .setNumOfRays(350)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("2_DOF_Pink");


    }


    /**
     * Test rendering a scene with Depth of Field effect.
     * Three yellow spheres (representing flower centers) are placed at different depths,
     * each surrounded by pink petals to create a flower-like structure.
     * The middle flower is in focus, while the others appear more blurred.
     */
    @Test
    void depthOfField_YellowFlowers() {
        // Create a scene with soft background and ambient light
        scene = new Scene("DOF - Flowers")
                //.setBackground(new Color(34, 139, 34))
                .setBackground (new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));
        scene.geometries.add(
                // Three yellow spheres at different depths
                new Sphere(45, new Point(-120, 0, -400))  // Left – close
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(45, new Point(0, 0, -600))     // Center – in focus
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(45, new Point(180, 0, -1200))  // Right – far
                        .setEmission(new Color(255, 255, 100))  // Slightly lemon yellow
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // Add pink petals around each flower center
        addPetalsAround_Flowers(new Point(-120, 0, -400), -400);
        addPetalsAround_Flowers(new Point(0, 0, -600), -600);
        addPetalsAround_Flowers(new Point(180, 0, -1200), -1200);

        // Add a soft spotlight from above
        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 500, 500)
                ).setKl(0.00001).setKq(0.000005)
        );

        // Create a camera with Depth of Field (DOF) effect
        CameraWithDOF camera = new CameraWithDOF.Builder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(2300, 2300)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(35)
                .setFocalDistance(1200)
                .setNumOfRays(250)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("3_DOF_Flowers");
    }

    private void addPetalsAround_Flowers(Point center, double z) {
        double radius = 65; //lower= more closer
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
                    new Sphere(30, new Point(center.getd1() + dx, center.getd2() + dy, z))
                            .setEmission(pinks[i % pinks.length])
                            .setMaterial(new Material().setKd(0.4).setKs(0.4).setNsh(50))
            );
        }
    }


    /**
     * Test rendering a scene with Depth of Field effect.
     * Three green spheres are placed at different depths to represent virus-like shapes,
     * each surrounded by green petals to enhance the visual style.
     * The middle one is in focus, others appear blurred.
     */
    @Test
    void depthOfField_covid() {
        // Create a scene with soft background and ambient light
        scene = new Scene("DOF - Covid")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));
        scene.geometries.add(
                // Three green spheres at different depths
                new Sphere(60, new Point(-120, 0, -400))  // Left – close to camera
                        .setEmission(new Color(0, 200, 80))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(60, new Point(0, 0, -800))     // Center – at focus
                        .setEmission(new Color(0, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(60, new Point(120, 0, -1200))  // Right – far from camera
                        .setEmission(new Color(20, 150, 70))  // Darker green
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // Add green petals around each sphere – virus-like flower design
        addPetalsAround2(new Point(0, 0, -800), -800);
        addPetalsAround2(new Point(-120, 0, -400), -400);
        addPetalsAround2(new Point(120, 0, -1200), -1200);

        // Add soft spotlight from above
        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 500, 500)
                ).setKl(0.00001).setKq(0.000005)
        );

        // Create a camera with Depth of Field and render the image
        CameraWithDOF camera = new CameraWithDOF.Builder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(2500, 2500)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .setApertureSize(35)
                .setFocalDistance(800)
                .setNumOfRays(250)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("4_DOF_covid");
    }

    private void addPetalsAround2(Point center, double z) {
        double radius = 84;
        Color[] greens = {
                new Color(0, 255, 0),
                new Color(50, 205, 50),
                new Color(34, 139, 34),
                new Color(144, 238, 144)
        };
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            double dx = Math.cos(angle) * radius;
            double dy = Math.sin(angle) * radius;
            scene.geometries.add(
                    new Sphere(21, new Point(center.getd1() + dx, center.getd2() + dy, z))
                            .setEmission(greens[i % greens.length])
                            .setMaterial(new Material().setKd(0.4).setKs(0.4).setNsh(50))
            );
        }
    }
}


