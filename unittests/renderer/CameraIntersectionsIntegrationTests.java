
package renderer;

import geometries.*;
import org.junit.jupiter.api.Test;
import primitives.*;
import renderer.Camera;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

    /**
     * Integration tests between Camera and geometries intersections.
     */
    public class CameraIntersectionsIntegrationTests {

        /**
         * Helper method to count the total number of intersection points between
         * rays from a 3x3 view plane and the given geometry.
         *
         * @param camera   the camera object
         * @param geometry the geometry to test against
         * @return number of intersection points
         */
        private int countIntersections(Camera camera, Intersectable geometry) {
            int nX = 3, nY = 3;
            int total = 0;
            for (int i = 0; i < nY; i++) {
                for (int j = 0; j < nX; j++) {
                    Ray ray = camera.constructRay(nX, nY, j, i);
                    List<Point> intersections = geometry.findIntersections(ray);
                    if (intersections != null) {
                        total += intersections.size();
                    }
                }
            }
            return total;
        }

        /**
         * Integration test of Camera rays with a Sphere. (TC0-)----------------------------------------------------
         */

        /**
         * TC01: Sphere in front of center, small radius – 2 points expected.
         */
        @Test
        public void testSphereSmallCenter() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Sphere sphere = new Sphere(1, new Point(0, 0, -3));
            assertEquals(2, countIntersections(camera, sphere), "Wrong number of intersections for TC01");
        }

        /**
         * TC02: Sphere larger, all rays intersect – 18 points expected.
         */
        @Test
        public void testSphereCoversAllRays() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0.5))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Sphere sphere = new Sphere(2.5, new Point(0, 0, -2.5));
            assertEquals(18, countIntersections(camera, sphere), "Wrong number of intersections for TC02");
        }

        /**
         * TC03: Sphere includes camera (camera inside the sphere) – 9 points expected.
         */
        @Test
        public void testSphereIncludesCamera() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Sphere sphere = new Sphere(4, new Point(0, 0, -1));
            assertEquals(9, countIntersections(camera, sphere), "Wrong number of intersections for TC03");
        }

        /**
         * TC04: Sphere behind camera – 0 intersections expected.
         */
        @Test
        public void testSphereBehindCamera() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Sphere sphere = new Sphere(1, new Point(0, 0, 1));
            assertEquals(0, countIntersections(camera, sphere), "Wrong number of intersections for TC04");
        }

        /**
         * TC05: Sphere off-center, some rays intersect – 10 points expected.
         */
        @Test
        public void testSpherePartialHits() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Sphere sphere = new Sphere(1, new Point(0.5, 0, -2));
            assertEquals(10, countIntersections(camera, sphere), "Wrong number of intersections for TC05");
        }


        /**
         * Integration test of Camera rays with a Plane. (TC1-)----------------------------------------------------
         */
        /**
         * TC11: Plane orthogonal to view direction – all rays intersect.
         */
        @Test
        public void testPlaneOrthogonal() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Plane plane = new Plane(new Point(0, 0, -5), new Vector(0, 0, 1));
            assertEquals(9, countIntersections(camera, plane), "Wrong number of intersections for orthogonal plane");
        }

        /**
         * TC12: Plane slightly tilted (still all rays intersect).
         */
        @Test
        public void testPlaneSlightlyTilted() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Plane plane = new Plane(new Point(0, 0, -5), new Vector(0, -0.5, 1));
            assertEquals(9, countIntersections(camera, plane), "Wrong number of intersections for tilted plane");
        }

        /**
         * TC13: Plane sharply tilted – only center and lower rays intersect.
         */
        @Test
        public void testPlaneSharpTilt() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3) // View Plane בגודל 3x3 יחידות
                    .setVpDistance(1) // מרחק מהמצלמה
                    .build();

            // שינוי נקודת הבסיס של המישור והנורמל כך שיפגעו בדיוק 6 קרניים
            Plane plane = new Plane(
                    new Point(0, -0.5, -5),    // הנקודה הוזזה טיפה כלפי מטה
                    new Vector(0, -1, 2)       // אותו נורמל, נוטה למעלה בזווית
            );

            assertEquals(6, countIntersections(camera, plane),
                    "Wrong number of intersections for sharply tilted plane");
        }



        /**
         * Integration test of Camera rays with a Triangle. (TC2-)----------------------------------------------------
         */
        /**
         * TC21: Small triangle in center – only the center ray hits.
         */
        @Test
        public void testTriangleCenterOnly() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Triangle triangle = new Triangle(
                    new Point(0, 1, -2),
                    new Point(-1, -1, -2),
                    new Point(1, -1, -2)
            );

            assertEquals(1, countIntersections(camera, triangle), "Wrong number of intersections for center triangle");
        }

        /**
         * TC22: Triangle wide enough to intersect with two rays.
         */
        @Test
        public void testTriangleTwoIntersections() {
            Camera camera = Camera.getBuilder()
                    .setLocation(new Point(0, 0, 0))
                    .setDirection(new Vector(0, 0, -1))
                    .setVpSize(3, 3)
                    .setVpDistance(1)
                    .build();

            Triangle triangle = new Triangle(
                    new Point(0, 1.5, -2),
                    new Point(-1.2, -1.5, -2),
                    new Point(1.2, -1.5, -2)
            );

            assertEquals(2, countIntersections(camera, triangle), "Wrong number of intersections for triangle intersected by 2 rays");
        }



    }
