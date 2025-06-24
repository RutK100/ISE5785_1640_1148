package renderer;

import geometries.Sphere;
import geometries.Plane;
import geometries.Cylinder;
import geometries.Triangle;
import lighting.AmbientLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

class mp2 {
    private static Scene scene = new Scene("Flowers in Vase");

    @Test
    void flowersInVase() {
        scene = new Scene("Beautiful Flowers in Vase")
                //.setBackground(new Color(220, 215, 205)) // רקע בז' חם וביתי
                .setAmbientLight(new AmbientLight(new Color(60, 55, 50))); // אור סביבה חם יותר

        // שולחן ואגרטל
        createWallBackgroundWithLilacTriangles();
        createTable();
        createNarrowTurquoiseVase();

        // פרחים בגבהים שונים ומיקומים טובים יותר
        //createRealisticFlower(new Point(-30, 85, -180), 0);   // פרח שמאלי גבוה
        createRealisticFlower(new Point(50, 75, -170), 1);    // פרח ימני
        createRealisticFlower(new Point(0, 95, -160), 2);     // פרח מרכזי הכי גבוה
        createRealisticFlower(new Point(-15, 70, -190), 3);   // פרח שמאלי נמוך
        createRealisticFlower(new Point(20, 80, -185), 4);    // פרח ימני-מרכז
        createRealisticFlower(new Point(-50, 70, -175), 5);   // פרח נוסף שמאלי קיצוני
        //createRealisticFlower(new Point(50, 90, -165), 6);    // פרח נוסף ימני גבוה


        // תאורה מעודנת יותר - פחות חזקה
        scene.lights.add(
                new SpotLight(
                        new Vector(-0.5, -1, -1),
                        new Point(100, 150, 200),
                        new Color(200, 180, 150)  // אור חם אבל פחות חזק
                ).setKl(0.0001).setKq(0.00001) // פחות אינטנסיבי
        );

        scene.lights.add(
                new SpotLight(
                        new Vector(0.8, -0.8, -1),
                        new Point(-80, 100, 150),
                        new Color(150, 160, 180)  // אור קריר עדין ופחות חזק
                ).setKl(0.00015).setKq(0.000015) // פחות אינטנסיבי
        );

        Camera camera = Camera.getBuilder()
                .setLocation(new Point(0, 30, 400))  // זווית קצת מלמעלה
                .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))  // וקטורים אורתוגונליים
                .setVpDistance(500)
                .setVpSize(250, 250)
                .setResolution(200, 200)  // רזולוציה גבוהה יותר
                .setRayTracer(scene, RayTracerType.SIMPLE)
                .build();

        camera.renderImage();
        camera.writeToImage("flowers_in_vase");
    }

    private void createTable() {
        scene.geometries.add(
                new Plane(
                        new Point(0, -60, -200),
                        new Vector(0, 1, 0)
                ).setEmission(new Color(139, 90, 43))
                        .setMaterial(new Material().setKd(0.9).setKs(0.2).setNsh(30))
        );
    }

    private void createNarrowTurquoiseVase() {
        scene.geometries.add(
                new Sphere(25, new Point(0, -45, -200))
                        .setEmission(new Color(64, 224, 208))
                        .setMaterial(new Material().setKd(0.7).setKs(0.4).setNsh(80))
        );
        scene.geometries.add(
                new Sphere(20, new Point(0, -10, -200))
                        .setEmission(new Color(72, 209, 204))
                        .setMaterial(new Material().setKd(0.6).setKs(0.5).setNsh(90))
        );
        scene.geometries.add(
                new Sphere(16, new Point(0, 20, -200))
                        .setEmission(new Color(95, 158, 160))
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setNsh(100))
        );
        scene.geometries.add(
                new Sphere(12, new Point(0, 40, -200))
                        .setEmission(new Color(175, 238, 238))
                        .setMaterial(new Material().setKd(0.4).setKs(0.7).setNsh(110))
        );
    }

    private void createRealisticFlower(Point center, int index) {
        Point stemStart = new Point(center.getd1() * 0.15, 40, center.getd3() + 3);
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

        Color[] flowerColors = {
                new Color(255, 220, 50),
                new Color(255, 255, 100),
                new Color(255, 200, 80),
                new Color(255, 240, 150),
                new Color(255, 180, 60)
        };

        scene.geometries.add(
                new Sphere(6, center)
                        .setEmission(flowerColors[index % flowerColors.length])
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setNsh(100))
        );

        Color[][] petalColors = {
                {new Color(255, 192, 203), new Color(255, 182, 193), new Color(255, 160, 180)},
                {new Color(255, 20, 147), new Color(255, 105, 180), new Color(255, 69, 142)},  // פוקסיה ורוד במקום סגול
                {new Color(220, 20, 60), new Color(255, 69, 80), new Color(200, 50, 70)},      // גווני אדום במקום לבן
                {new Color(255, 180, 120), new Color(255, 200, 140), new Color(255, 160, 100)},
                {new Color(255, 130, 170), new Color(255, 150, 190), new Color(255, 110, 150)}

        };

        Color[] colors = petalColors[index % petalColors.length];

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

    private void createLeavesOnStem(Point stemStart, Point flowerCenter, int index) {
        Vector stemVector = flowerCenter.subtract(stemStart);
        double stemLength = stemVector.length();

        if (stemLength < 0.1) {
            stemVector = new Vector(0, 1, 0);
            stemLength = 10;
        }

        Vector stemDirection = stemVector.normalize();
        int numLeaves = 2 + (index % 2);

        for (int i = 0; i < numLeaves; i++) {
            double t = 0.3 + (i * 0.3);
            Point leafBase = stemStart.add(stemDirection.scale(stemLength * t));

            Vector leafDirection;
            switch (i % 3) {
                case 0: leafDirection = new Vector(0.3, 0, 0); break;  // פחות קיצוני
                case 1: leafDirection = new Vector(-0.3, 0, 0); break; // פחות קיצוני
                default: leafDirection = new Vector(0, 0, 0.3); break; // פחות קיצוני
            }

            for (int j = 0; j < 4; j++) {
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

    private void createWallBackgroundWithLilacTriangles() {
        Material wallMat = new Material().setKd(0.9).setKs(0.1).setNsh(10);

        // מערך של 5 צבעים בלבד בגווני סגול-לילך כהים יותר
        Color[] lilacColors = {
                new Color(180, 150, 200), // סגול-לילך כהה
                new Color(160, 130, 180), // סגול כהה יותר
                new Color(200, 170, 220), // לילך בינוני
                new Color(170, 140, 190), // סגול-לילך עמוק
                new Color(190, 160, 210)  // לילך כהה
        };

        // יצירת קיר מורכב עם משולשים רבים יותר בסגנון הגיאומטרי
        double wallZ = -300;  // הזזת הקיר יותר רחוק
        int wallWidth = 600;  // הרחבת הקיר
        int wallHeight = 300; // הגבהת הקיר
        int baseY = -60;      // התחלה מהשולחן

        // נקודות הקיר הראשיות
        Point topLeft = new Point(-wallWidth/2, baseY + wallHeight, wallZ);
        Point topRight = new Point(wallWidth/2, baseY + wallHeight, wallZ);
        Point bottomLeft = new Point(-wallWidth/2, baseY, wallZ);
        Point bottomRight = new Point(wallWidth/2, baseY, wallZ);

        // נקודות אמצע לחלוקה למשולשים
        Point topMiddle = new Point(0, baseY + wallHeight, wallZ);
        Point middleMiddle = new Point(0, baseY + wallHeight/2, wallZ);
        Point bottomMiddle = new Point(0, baseY, wallZ);
        Point leftMiddle = new Point(-wallWidth/2, baseY + wallHeight/2, wallZ);
        Point rightMiddle = new Point(wallWidth/2, baseY + wallHeight/2, wallZ);

        // נקודות נוספות לעיצוב מורכב - כמו במקור
        Point quarterLeft = new Point(-wallWidth/4, baseY + wallHeight*0.75, wallZ);
        Point quarterRight = new Point(wallWidth/4, baseY + wallHeight*0.75, wallZ);
        Point quarterLeftLow = new Point(-wallWidth/4, baseY + wallHeight*0.25, wallZ);
        Point quarterRightLow = new Point(wallWidth/4, baseY + wallHeight*0.25, wallZ);

        // נקודות נוספות חדשות - לא יותר מידי!
        Point leftTop = new Point(-wallWidth/6, baseY + wallHeight*0.85, wallZ);
        Point rightTop = new Point(wallWidth/6, baseY + wallHeight*0.85, wallZ);
        Point leftBottom = new Point(-wallWidth/6, baseY + wallHeight*0.15, wallZ);
        Point rightBottom = new Point(wallWidth/6, baseY + wallHeight*0.15, wallZ);

        int colorIndex = 0;

        // המשולשים המקוריים - בדיוק כמו שהיה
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

        // רק כמה משולשים נוספים - לא יותר מידי!
        // משולשים בחלק העליון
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

        // משולשים בחלק התחתון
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

        // משולשים קטנים נוספים באמצע לפרטים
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
