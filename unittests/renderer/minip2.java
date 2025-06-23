package renderer;

import geometries.Sphere;
import geometries.Cylinder;
import primitives.Ray;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import scene.Scene;

public class minip2 {

    private static Scene scene = new Scene("Minip2");
    @Test
    void depthOfField_FlowersInPitcher() {
        // יצירת הסצנה עם רקע כהה יותר
        scene = new Scene("DOF - Flowers in Pitcher")
                .setBackground(new Color(60, 60, 60))  // רקע כהה
                .setAmbientLight(new AmbientLight(new Color(5, 5, 5))); // אור סביבתי נמוך

        // הוספת הקנקן החדש (לא הכד הזכוכית!)
        addFlowerPitcher();

        // מרכזי הפרחים - כדורים צהובים בעומקים שונים
        scene.geometries.add(
                // פרח שמאלי
                new Sphere(30, new Point(-80, 20, -400))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                // פרח מרכזי
                new Sphere(30, new Point(0, 40, -600))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100)),

                // פרח ימני
                new Sphere(30, new Point(120, 30, -1200))
                        .setEmission(new Color(255, 255, 100))
                        .setMaterial(new Material().setKd(0.5).setKs(0.5).setNsh(100))
        );

        // הוספת הגבעולים מהפרחים לקנקן
        addFlowerStemsToVase(new Point(-80, 20, -400), -400);
        addFlowerStemsToVase(new Point(0, 40, -600), -600);
        addFlowerStemsToVase(new Point(120, 30, -1200), -1200);

        // הוספת עלי הכותרת הוורודים סביב כל פרח
        addSmallerPetalsAround_Flowers(new Point(-80, 20, -400), -400);
        addSmallerPetalsAround_Flowers(new Point(0, 40, -600), -600);
        addSmallerPetalsAround_Flowers(new Point(120, 30, -1200), -1200);

        // תאורה מתונה יותר
        scene.lights.add(
                new SpotLight(
                        new Vector(-1, -1, -2),
                        new Point(200, 200, 0),
                        new Color(300, 250, 200)  // אור חם מתון
                ).setKl(0.0001).setKq(0.00005)
        );

        scene.lights.add(
                new SpotLight(
                        new Vector(1, -1, -1),
                        new Point(-150, 150, 0),
                        new Color(200, 250, 300)  // אור קריר מתון
                ).setKl(0.0001).setKq(0.00005)
        );

        // מצלמה עם עומק שדה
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
        camera.writeToImage("flowers_in_pitcher");
    }

    /**
     * מוסיף קנקן יפה ובולט מתחת לפרחים
     */
    private void addFlowerPitcher() {
        // חומר לקנקן - מט עם ניגודיות טובה
        Material pitcherMaterial = new Material()
                .setKd(0.8)    // דיפוזיה גבוהה למראה מט
                .setKs(0.3)    // השתקפות נמוכה
                .setNsh(30)    // ברק עדין
                .setKt(0.0)    // לא שקוף כלל
                .setKr(0.0);   // ללא השתקפות

        Color pitcherColor = new Color(80, 50, 30); // חום כהה יותר

        // בסיס הקנקן - רחב ונראה
        scene.geometries.add(
                new Cylinder(
                        30,  // גובה הבסיס - יותר גבוה
                        90,  // רדיוס רחב יותר
                        new Ray(new Vector(0, 1, 0), new Point(0, -150, -600))
                ).setEmission(pitcherColor)
                        .setMaterial(pitcherMaterial)
        );

        // גוף הקנקן הראשי - גדול ובולט
        scene.geometries.add(
                new Cylinder(
                        80,  // גובה הגוף
                        70,  // רדיוס גדול
                        new Ray(new Vector(0, 1, 0), new Point(0, -120, -600))
                ).setEmission(pitcherColor.add(new Color(20, 15, 10))) // קצת יותר בהיר
                        .setMaterial(pitcherMaterial)
        );

        // צוואר הקנקן
        scene.geometries.add(
                new Cylinder(
                        30,  // גובה הצוואר
                        40,  // רדיוס בינוני
                        new Ray(new Vector(0, 1, 0), new Point(0, -40, -600))
                ).setEmission(pitcherColor)
                        .setMaterial(pitcherMaterial)
        );

        // שפת הקנקן - בולטת
        scene.geometries.add(
                new Cylinder(
                        10,  // גובה השפה
                        45,  // רדיוס קצת יותר רחב
                        new Ray(new Vector(0, 1, 0), new Point(0, -10, -600))
                ).setEmission(pitcherColor.add(new Color(30, 20, 15))) // בהיר יותר
                        .setMaterial(pitcherMaterial)
        );

        // ידית בולטת יותר
        scene.geometries.add(
                new Cylinder(
                        70,  // גובה הידית
                        6,   // רדיוס עבה יותר
                        new Ray(new Vector(0, 1, 0), new Point(85, -110, -600))
                ).setEmission(pitcherColor)
                        .setMaterial(pitcherMaterial)
        );

        // חיבורי הידית
        scene.geometries.add(
                new Cylinder(
                        25,  // אורך החיבור העליון
                        6,   // רדיוס עבה
                        new Ray(new Vector(1, 0, 0), new Point(60, -45, -600))
                ).setEmission(pitcherColor)
                        .setMaterial(pitcherMaterial)
        );

        scene.geometries.add(
                new Cylinder(
                        20,  // אורך החיבור התחתון
                        6,   // רדיוס עבה
                        new Ray(new Vector(1, 0, 0), new Point(65, -110, -600))
                ).setEmission(pitcherColor)
                        .setMaterial(pitcherMaterial)
        );
    }

    /**
     * מוסיף גבעולים מהפרחים לקנקן
     */
    private void addFlowerStemsToVase(Point flowerCenter, double z) {
        double stemHeight = 80;   // גובה קצר יותר
        double stemRadius = 4;    // עבה יותר כדי שיראו

        // נקודת התחלה של הגבעול - מהקנקן
        Point stemStart = new Point(flowerCenter.getd1(), -10, z);

        // גבעול ירוק בולט
        scene.geometries.add(
                new Cylinder(
                        stemHeight,
                        stemRadius,
                        new Ray(new Vector(0, 1, 0), stemStart)
                ).setEmission(new Color(50, 150, 50)) // ירוק בולט יותר
                        .setMaterial(new Material().setKd(0.8).setKs(0.1).setNsh(20))
        );

        // עלים בולטים יותר


        addLeavesOnStem(flowerCenter, z);
    }

    /**
     * מוסיף עלים קטנים על הגבעול
     */
    private void addLeavesOnStem(Point flowerCenter, double z) {
        // עלה ראשון - בגובה בינוני
        scene.geometries.add(
                new Sphere(8, new Point(flowerCenter.getd1() + 15, 50, z))
                        .setEmission(new Color(0, 100, 0)) // ירוק כהה לעלים
                        .setMaterial(new Material().setKd(0.8).setKs(0.1).setNsh(20))
        );

        // עלה שני - בגובה אחר
        scene.geometries.add(
                new Sphere(6, new Point(flowerCenter.getd1() - 12, 80, z))
                        .setEmission(new Color(0, 120, 0)) // ירוק בהיר יותר
                        .setMaterial(new Material().setKd(0.8).setKs(0.1).setNsh(20))
        );
    }

    /**
     * עלי הכותרת הוורודים סביב הפרחים
     */
    private void addSmallerPetalsAround_Flowers(Point center, double z) {
        double radius = 45; // קטן יותר מהמקורי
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
                    new Sphere(20, new Point(center.getd1() + dx, center.getd2() + dy, z)) // קטן יותר
                            .setEmission(pinks[i % pinks.length])
                            .setMaterial(new Material().setKd(0.4).setKs(0.4).setNsh(50))
            );
        }
    }


}