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
        final int width = 800;
        final int height = 500;
        final int columns = 16;
        final int rows = 10;
        // Calculate cell size
        final int cellWidth = width / columns;   // 800 / 16 = 50
        final int cellHeight = height / rows;    // 500 / 10 = 50
        // Create image writer
        ImageWriter imageWriter = new ImageWriter(width, height);
        // Background: pink, Grid: yellow
        Color backgroundColor = new Color(255, 192, 203);  // pink
        Color gridColor = new Color(0, 0, 0);          // black

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                imageWriter.writePixel(x, y, backgroundColor); // Fill all pixels with background color
                if (x % cellWidth == 0) imageWriter.writePixel(x, y, gridColor); //the lines inside (colmuns)
                if (y % cellHeight == 0) imageWriter.writePixel(x, y, gridColor); //the lines inside (rows)
                if (x == width - 1) imageWriter.writePixel(x, y, gridColor); //for frame
                if (y == height - 1) imageWriter.writePixel(x, y, gridColor); //for frame
            }
        }
        // Save the image to file
        imageWriter.writeToImage("grid_test");
    }
}
