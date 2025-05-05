package renderer;

import org.junit.jupiter.api.Test;
import renderer.ImageWriter;
import primitives.Color;

public class ImageWriterTest {

    /**
     * This test creates an image with a pink background and a yellow grid.
     * The image size is 800x500 pixels.
     * The grid has 16 columns and 10 rows (50x50 pixel cells).
     * The result is saved to images/grid_test.png.
     */
    @Test
    public void testWriteGridImage() {
        int width = 800;
        int height = 500;
        int columns = 16;
        int rows = 10;

        // Calculate cell size
        int cellWidth = width / columns;   // 800 / 16 = 50
        int cellHeight = height / rows;    // 500 / 10 = 50

        // Create image writer
        ImageWriter imageWriter = new ImageWriter(width, height);

        // Background: pink, Grid: yellow
        Color backgroundColor = new Color(255, 192, 203);  // pink
        Color gridColor = new Color(255, 255, 0);          // yellow

        // Fill all pixels with background color
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                imageWriter.writePixel(x, y, backgroundColor);
            }
        }

        // Draw vertical grid lines
        for (int x = 0; x < width; x += cellWidth) {
            for (int y = 0; y < height; y++) {
                imageWriter.writePixel(x, y, gridColor);
            }
        }

        // Draw horizontal grid lines
        for (int y = 0; y < height; y += cellHeight) {
            for (int x = 0; x < width; x++) {
                imageWriter.writePixel(x, y, gridColor);
            }
        }

        // Save the image to file
        imageWriter.writeToImage("grid_test");
    }
}
