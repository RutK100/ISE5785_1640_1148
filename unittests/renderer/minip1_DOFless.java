/**
 * Test class for rendering scenes without Depth of Field (DOF).
 * Each test creates a new scene with different colored spheres and lights,
 * rendered using a basic Camera without blur.
 */
package renderer;

import geometries.Cylinder;
import geometries.Sphere;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

public class minip1_DOFless {

    private static Scene scene;

    /**
     * Render a scene with three colored balloons (red, green, blue)
     * placed at different depths. No Depth of Field effect applied.
     */
    @Test
    void depthOfField_ThreeBalloons() {
        scene = new Scene("Three Balloons No DOF")
                .setBackground(new Color(30, 30, 30))
                .setAmbientLight(new AmbientLight(new Color(50, 50, 50)));

        scene.geometries.add(
                new Sphere(80, new Point(-120, 0, -500))
                        .setEmission(new Color(255, 0, 0))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(80, new Point(0, 0, -800))
                        .setEmission(new Color(0, 255, 0))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(80, new Point(120, 0, -1100))
                        .setEmission(new Color(0, 0, 255))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 600, 600)
                ).setKl(0.00001).setKq(0.000005)
        );

        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("1_NO_DOF_ThreeBalloons");
    }

    /**
     * Render a scene with three pink spheres placed at different depths.
     * No Depth of Field effect is used.
     */
    @Test
    void depthOfField_Pink() {
        scene = new Scene("Pink No DOF")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));

        scene.geometries.add(
                new Sphere(80, new Point(-120, 0, -400))
                        .setEmission(new Color(255, 105, 180))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(80, new Point(0, 0, -800))
                        .setEmission(new Color(255, 182, 193))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(80, new Point(120, 0, -1200))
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

        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(600, 600)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("2_NO_DOF_Pink");
    }

    /**
     * Render a scene with three yellow flower-like spheres at different depths.
     * Each flower is made of a center sphere with surrounding pink petals.
     * No Depth of Field is applied.
     */
    @Test
    void no_DOF_Flowers() {
        scene = new Scene("Flowers No DOF")
               // .setBackground(new Color(34, 139, 34)) // forest green - like grass
                .setBackground (new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));

        scene.geometries.add(
                new Sphere(45, new Point(-120, 0, -400))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(45, new Point(0, 0, -600))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(45, new Point(180, 0, -1200))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        addPetalsAround_Flowers(new Point(-120, 0, -400), -400);
        addPetalsAround_Flowers(new Point(0, 0, -600), -600);
        addPetalsAround_Flowers(new Point(180, 0, -1200), -1200);
        addGrassBlades(-300, 300, 20, -100, 100, 20, -1400); // נקודת רקע רחוקה
        scene.geometries.add(
                new Cylinder(
                        100,                              // height
                        20,                               // radius
                        new Ray(
                                      // base point of the cylinder
                                new Vector(0, 1, 0)       ,new Point(0, -50, -800)    // direction: upward
                        )
                )
                        .setEmission(new Color(0, 255, 0))    // bright green emission
                        .setMaterial(new Material().setKd(0.4).setKs(0.2).setNsh(30)) // shiny green
        );


        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 500, 500)).setKl(0.00001).setKq(0.000005));
        scene.lights.add(
                new SpotLight(
                        new Vector(0, 0, 1),
                        new Point(0, -50, -1600), // אור נמוך שנמצא \"על הדשא\"
                        new Color(255, 255, 230)  // אור רך ובהיר
                ).setKl(0.0001).setKq(0.00002)
        );

        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(1500, 1500)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("3_NO_DOF_Flowers");
    }


    /**
     * Render a scene with green virus-like spheres and petals,
     * placed at various depths. Depth of Field is not applied.
     */
    @Test
    void depthOfField_covid() {
        scene = new Scene("Covid No DOF")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));

        scene.geometries.add(
                new Sphere(60, new Point(-120, 0, -400))
                        .setEmission(new Color(0, 200, 80))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(60, new Point(0, 0, -800))
                        .setEmission(new Color(0, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),
                new Sphere(60, new Point(120, 0, -1200))
                        .setEmission(new Color(20, 150, 70))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        addPetalsAround2(new Point(0, 0, -800), -800);
        addPetalsAround2(new Point(-120, 0, -400), -400);
        addPetalsAround2(new Point(120, 0, -1200), -1200);

        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(1000, 500, 500)
                ).setKl(0.00001).setKq(0.000005)
        );

        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 0, 500))
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
                .setVpDistance(500)
                .setVpSize(300, 300)
                .setResolution(2500, 2500)
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("4_NO_DOF_Covid");
    }

    private void addPetalsAround_Flowers(Point center, double z) {
        double radius = 65;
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
    private void addGrassBlades(double startX, double endX, double stepX, double startY, double endY, double stepY, double z) {
        for (double x = startX; x <= endX; x += stepX) {
            for (double y = startY; y <= endY; y += stepY) {
                double height = 8 + Math.random() * 4; // להבים באורכים משתנים
                Point base = new Point(x + Math.random() * 2, y + Math.random() * 2, z);
                scene.geometries.add(
                        new Cylinder(height,1, new Ray(new Vector(0, 1, 0),base))
                                .setEmission(new Color(30 + (int)(Math.random() * 40),
                                        100 + (int)(Math.random() * 100),
                                        30 + (int)(Math.random() * 40)))
                                .setMaterial(new Material().setKd(0.3).setKs(0.1).setNsh(20))
                );
            }
        }
    }
}
