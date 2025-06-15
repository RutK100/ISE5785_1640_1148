package renderer;

import static java.awt.Color.*;

import org.junit.jupiter.api.Test;

import geometries.*;
import lighting.*;
import primitives.*;
import scene.Scene;

public class ourTests {


    /**
     * Scene for the tests
     */
    private final Scene scene = new Scene("Test scene");
    /**
     * Camera builder for the tests with triangles
     */
    private final Camera.Builder cameraBuilder = Camera.getBuilder()     //
            .setRayTracer(scene, RayTracerType.SIMPLE);

    @Test
    void jewelryOnPlate() {
        scene.setBackground(new Color(25, 35, 45))
                .setAmbientLight(new AmbientLight(new Color(15, 15, 15)));

        scene.geometries.add(
                // שולחן
                new Plane(new Point(0, -150, 0), new Vector(0, 1, 0))
                        .setEmission(new Color(80, 60, 50))
                        .setMaterial(new Material().setKd(0.6).setKs(0.2).setNsh(30)),

                // צלחת - שני משטחים יוצרים צורה עגולה
                new Sphere(50d, new Point(0, -100, -50))
                        .setEmission(new Color(150, 120, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.3).setNsh(50).setKr(0.2)),

                new Sphere(48d, new Point(0, -98, -50))
                        .setEmission(new Color(100, 80, 60))
                        .setMaterial(new Material().setKd(0.6).setKs(0.2).setNsh(40)),

                // שרשרת - כדורים קטנים
                new Sphere(8d, new Point(-30, -45, -50))
                        .setEmission(new Color(200, 180, 160))
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setNsh(80).setKt(0.3)),

                new Sphere(8d, new Point(-15, -43, -48))
                        .setEmission(new Color(200, 180, 160))
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setNsh(80).setKt(0.3)),

                new Sphere(8d, new Point(0, -42, -46))
                        .setEmission(new Color(200, 180, 160))
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setNsh(80).setKt(0.3)),

                new Sphere(8d, new Point(15, -43, -48))
                        .setEmission(new Color(200, 180, 160))
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setNsh(80).setKt(0.3)),

                new Sphere(8d, new Point(30, -45, -50))
                        .setEmission(new Color(200, 180, 160))
                        .setMaterial(new Material().setKd(0.4).setKs(0.3).setNsh(80).setKt(0.3))
        );

        scene.lights.add(
                new SpotLight(new Vector(-0.5, -0.7, -1), new Point(-60, 120, 200),
                        new Color(50, 50, 40))
                        .setKl(0.003).setKq(0.0001)
        );

        scene.lights.add(
                new DirectionalLight(new Color(30, 30, 40), new Vector(0.7, -1, -0.6))
        );

        cameraBuilder
                .setLocation(new Point(0, 0, 800))
                .setDirection(Point.ZERO, Vector.AXIS_Y)
                .setVpDistance(800).setVpSize(250, 250)
                .setResolution(600, 600)
                .build()
                .renderImage()
                .writeToImage("jewelryOnPlate");
    }


    /**
     * Integration test for a colorful reflective and transparent scene.
     * Contains multiple spheres and triangles with different materials.
     * Camera slightly adjusted to the left to fully show the orange sphere.
     */
    @Test
    void ourPicture() {
        scene.setBackground(new Color(35, 55, 95))
                .setAmbientLight(new AmbientLight(new Color(18, 23, 32)));

        scene.geometries.add(
                /**
                 * Reflective floor (gray-blue tone)
                 */
                new Plane(new Point(0, -60, 0), new Vector(0, 1, 0))
                        .setEmission(new Color(55, 65, 80))
                        .setMaterial(new Material().setKd(0.6).setKs(0.3).setKr(0.12).setNsh(50)),

                /**
                 * Red sphere with soft shininess
                 */
                new Sphere(30, new Point(-70, -30, -140))
                        .setEmission(new Color(180, 50, 50))
                        .setMaterial(new Material().setKd(0.7).setKs(0.3).setNsh(80)),


                //  Transparent pink sphere (glass effect)

                new Sphere(18, new Point(-70, -42, -110))
                        .setEmission(new Color(200, 120, 180))
                        .setMaterial(new Material().setKd(0.3).setKs(0.7).setKt(0.15).setKr(0.05).setNsh(150)),


                // Purple sphere with partial reflection

                new Sphere(22, new Point(50, -38, -130))
                        .setEmission(new Color(130, 80, 180))
                        .setMaterial(new Material().setKd(0.5).setKs(0.4).setKt(0.1).setKr(0.2).setNsh(120)),


                // Blue triangle behind center

                new Triangle(new Point(-10, -60, -115), new Point(25, -60, -145), new Point(8, 5, -130))
                        .setEmission(new Color(70, 120, 220))
                        .setMaterial(new Material().setKd(0.6).setKs(0.4).setKr(0.15).setNsh(100)),


                // Matte green sphere (set farther back)

                new Sphere(25, new Point(-20, -35, -120))
                        .setEmission(new Color(80, 180, 100))
                        .setMaterial(new Material().setKd(0.8).setKs(0.2).setKr(0.1).setNsh(40)),


                // Pink triangle in the front

                new Triangle(new Point(-40, -60, -70), new Point(-15, -60, -80), new Point(-27, 0, -75))
                        .setEmission(new Color(255, 150, 200))
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setKr(0.25).setNsh(110)),


                // Yellow triangle on the right

                new Triangle(new Point(80, -60, -120), new Point(110, -60, -140), new Point(95, -10, -130))
                        .setEmission(new Color(255, 200, 60))
                        .setMaterial(new Material().setKd(0.6).setKs(0.5).setKr(0.2).setNsh(90)),


                // Transparent blue sphere

                new Sphere(20, new Point(25, -40, -95))
                        .setEmission(new Color(60, 150, 255))
                        .setMaterial(new Material().setKd(0.4).setKs(0.6).setKt(0.2).setKr(0.1).setNsh(140)),


                // Orange reflective sphere (moved left to avoid collision)

                new Sphere(19, new Point(-110, -41, -105))
                        .setEmission(new Color(255, 140, 50))
                        .setMaterial(new Material().setKd(0.6).setKs(0.5).setKr(0.3).setNsh(130)),


                // Turquoise transparent triangle

                new Triangle(new Point(60, -60, -85), new Point(85, -60, -95), new Point(72, -5, -90))
                        .setEmission(new Color(64, 224, 208))
                        .setMaterial(new Material().setKd(0.4).setKs(0.6).setKt(0.15).setKr(0.2).setNsh(100))
        );

        // Main white light from the top-left
        scene.lights.add(new PointLight(new Point(-50, 100, -20), new Color(450, 420, 380))
                .setKl(0.0015).setKq(0.0005));

        // Cool light from right for depth
        scene.lights.add(new PointLight(new Point(80, 60, -60), new Color(200, 220, 250))
                .setKl(0.003).setKq(0.001));

        // Soft light for shadows and glow
        scene.lights.add(new PointLight(new Point(0, 40, -40), new Color(150, 180, 200))
                .setKl(0.005).setKq(0.002));

        cameraBuilder
                .setLocation(new Point(0, 20, 180))
                .setDirection(new Vector(-0.25, -0.15, -1)) // ←← slight left tilt to show orange sphere
                .setVpDistance(180)
                .setVpSize(140, 140)
                .setResolution(800, 800)
                .build()
                .renderImage()
                .writeToImage("ourPicture");
    }

    /**
     * Bowling scene with glass-like colored cones as pins and a transparent central ball.
     * All objects have partial transparency and reflection to create a glassy effect.
     * Uses lighting, colors, and camera setup from ourSimpleScene1000_fixed.
     */
    @Test
    void bowlingSceneWithGlassBall() {
        scene.setBackground(new Color(35, 55, 95))
                .setAmbientLight(new AmbientLight(new Color(18, 23, 32)));

        scene.geometries.add(
                // Reflective floor with soft color
                new Plane(new Point(0, -60, 0), new Vector(0, 1, 0))
                        .setEmission(new Color(55, 65, 80))
                        .setMaterial(new Material().setKd(0.6).setKs(0.3).setKr(0.12).setNsh(50)),

                // Glassy colored cones (bowling pins)
                createGlassCone(-60, -60, -140, new Color(255, 200, 60)),   // Yellow
                createGlassCone(-40, -60, -145, new Color(255, 150, 200)),  // Pink
                createGlassCone(-20, -60, -150, new Color(64, 224, 208)),   // Turquoise
                createGlassCone(0, -60, -155, new Color(70, 120, 220)),     // Blue
                createGlassCone(20, -60, -150, new Color(130, 80, 180)),    // Purple
                createGlassCone(40, -60, -145, new Color(200, 120, 180)),   // Violet
                createGlassCone(60, -60, -140, new Color(255, 140, 50)),    // Orange

                // Transparent, glassy central ball
                new Sphere(25, new Point(0, -35, -80))
                        .setEmission(new Color(60, 150, 255))
                        .setMaterial(new Material()
                                .setKd(0.3).setKs(0.7)
                                .setKt(0.3)  // transparency
                                .setKr(0.2)  // reflection
                                .setNsh(140))
        );

        // Three-point lighting (same as original)
        scene.lights.add(new PointLight(new Point(-50, 100, -20), new Color(450, 420, 380))
                .setKl(0.0015).setKq(0.0005));

        scene.lights.add(new PointLight(new Point(80, 60, -60), new Color(200, 220, 250))
                .setKl(0.003).setKq(0.001));

        scene.lights.add(new PointLight(new Point(0, 40, -40), new Color(150, 180, 200))
                .setKl(0.005).setKq(0.002));

        cameraBuilder
                .setLocation(new Point(0, 20, 180))
                .setDirection(new Vector(0, -0.15, -1))
                .setVpDistance(180)
                .setVpSize(140, 140)
                .setResolution(800, 800)
                .build()
                .renderImage()
                .writeToImage("bowlingSceneWithGlassBall_Glassy");
    }

    /**
     * Creates a cone-like triangle that simulates a colored glass bowling pin.
     *
     * @param x     x-location of the cone base
     * @param y     y-location of the base (usually -60)
     * @param z     z-location (depth)
     * @param color emission color of the cone
     * @return a Triangle with glass-like material and soft reflection
     */
    private Triangle createGlassCone(double x, double y, double z, Color color) {
        Triangle cone = new Triangle(
                new Point(x - 5, y, z),
                new Point(x + 5, y, z),
                new Point(x, y + 40, z + 2));
        cone.setEmission(color);
        cone.setMaterial(new Material()
                .setKd(0.3)
                .setKs(0.6)
                .setKt(0.25)  // transparency
                .setKr(0.15)  // reflection
                .setNsh(110));
        return cone;
    }



}

