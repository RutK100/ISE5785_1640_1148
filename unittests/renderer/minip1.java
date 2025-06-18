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

    private static final Camera camera = Camera.getBuilder()
            .setLocation(new Point(0, 0, 1000))
            .setDirection(new Vector(0, 0, -1), new Vector(0, -1, 0))
            .setVpDistance(1000)
            .setVpSize(200, 200)
            .setResolution(600, 600) // REQUIRED to initialize ImageWriter
            .setRayTracer(scene, RayTracerType.SIMPLE)
            .build();


    @Test
    void depthOfField_ThreeBalloons() {
        scene = new Scene("DOF - Three Balloons")
                .setBackground(new Color(30, 30, 30))
                .setAmbientLight(new AmbientLight(new Color(50, 50, 50)));

        // שלושה בלונים בעומקים שונים
        scene.geometries.add(
                new Sphere(80, new Point(-120, 0, -500))  // שמאלי – קרוב
                        .setEmission(new Color(255, 0, 0)) // אדום
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(0, 0, -800))     // אמצעי – בפוקוס
                        .setEmission(new Color(0, 255, 0)) // ירוק
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(120, 0, -1100))  // ימני – רחוק
                        .setEmission(new Color(0, 0, 255)) // כחול
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // אור רך מלמעלה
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
                .setApertureSize(10)      // עומק שדה מודגש
                .setFocalDistance(1300)   // פוקוס על הבלון הירוק
                .setNumOfRays(150)
                .build()
                .renderImage()
                .writeToImage("1_DOF_ThreeBalloons");
    }

    @Test
    void depthOfField_Pink() {
        // יצירת סצנה עם רקע ותאורה סביבתית עדינה
        scene = new Scene("DOF - Pink ")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));

        // שלושה כדורים בגוונים ורודים בעומקים שונים
        scene.geometries.add(
                new Sphere(80, new Point(-120, 0, -400))  // קרוב – שמאלי
                        .setEmission(new Color(255, 105, 180))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(0, 0, -800))     // במוקד – אמצעי
                        .setEmission(new Color(255, 182, 193))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(80, new Point(120, 0, -1200))  // רחוק – ימני
                        .setEmission(new Color(219, 112, 147))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // מקור אור רך מכיוון עליון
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
                .setApertureSize(35)
                .setFocalDistance(1200)
                .setNumOfRays(350)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("2_DOF_Pink");


    }


    @Test
    void depthOfField_YellowFlowers() {
        // יצירת סצנה עם רקע ותאורה סביבתית עדינה
        scene = new Scene("DOF - Flowers")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(20, 95, 65)));
        scene.geometries.add(
                // שלושה כדורים בגווני צהוב בעומקים שונים
                new Sphere(45, new Point(-120, 0, -400))  // קרוב – שמאלי
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(45, new Point(0, 0, -600))     // במוקד – אמצעי
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(45, new Point(180, 0, -1200))  // רחוק – ימני
                        .setEmission(new Color(255, 255, 100))  // גוון צהוב אחר (בהיר לימוני)
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );


        // הוספת עלי כותרת ורודים מסביב לכל כדור – סגנון פרח
        addPetalsAround_Flowers(new Point(-120, 0, -400), -400);
        addPetalsAround_Flowers(new Point(0, 0, -600), -600);
        addPetalsAround_Flowers(new Point(180, 0, -1200), -1200);

        // מקור אור רך מכיוון עליון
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
                .setApertureSize(35)
                .setFocalDistance(1200)
                .setNumOfRays(250)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("3_DOF_Flowers");
    }

    private void addPetalsAround_Flowers(Point center, double z) {
        double radius = 65; // יותר צמוד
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


    @Test
    void depthOfField_covid() {
        // יצירת סצנה עם רקע ותאורה סביבתית עדינה
        scene = new Scene("DOF - Covid")
                .setBackground(new Color(60, 60, 60))
                .setAmbientLight(new AmbientLight(new Color(10, 10, 10)));
        scene.geometries.add(
                // שלושה כדורים בגווני ירוק בעומקים שונים
                new Sphere(60, new Point(-120, 0, -400))  // קרוב – שמאלי
                        .setEmission(new Color(0, 200, 80))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(60, new Point(0, 0, -800))     // במוקד – אמצעי
                        .setEmission(new Color(0, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                new Sphere(60, new Point(120, 0, -1200))  // רחוק – ימני
                        .setEmission(new Color(20, 150, 70))  // ירוק כהה יותר
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );


        // הוספת עלי כותרת ירוקים מסביב לכל כדור – סגנון פרח נגיפי
        addPetalsAround2(new Point(0, 0, -800), -800);
        addPetalsAround2(new Point(-120, 0, -400), -400);
        addPetalsAround2(new Point(120, 0, -1200), -1200);

        // מקור אור רך מכיוון עליון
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
                .setApertureSize(35)
                .setFocalDistance(1200)
                .setNumOfRays(250)
                .build();

        camera.renderImageDOF();
        camera.writeToImage("4_DOF_covid");
    }

    private void addPetalsAround2(Point center, double z) {
        double radius = 78;
        Color[] greens = {
                new Color(0, 255, 0),
                new Color(50, 205, 50),
                new Color(34, 139, 34),
                new Color(144, 238, 144)
        };
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(i * 60);
            double dx = Math.cos(angle) * radius;
            double dy = Math.sin(angle) * radius;
            scene.geometries.add(
                    new Sphere(22, new Point(center.getd1() + dx, center.getd2() + dy, z))
                            .setEmission(greens[i % greens.length])
                            .setMaterial(new Material().setKd(0.4).setKs(0.4).setNsh(50))
            );
        }
    }





}