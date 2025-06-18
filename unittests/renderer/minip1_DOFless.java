package renderer;

import geometries.Sphere;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

public class minip1_DOFless {

    private static Scene scene;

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

    @Test
    void depthOfField_YellowFlowers() {
        scene = new Scene("Flowers No DOF")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(20, 95, 65)));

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
        camera.writeToImage("3_NO_DOF_Flowers");
    }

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
                .setResolution(600, 600)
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
}
