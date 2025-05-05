package lighting;
import primitives.Color;

/**
 * Represents ambient light in a scene.
 */
public class AmbientLight {
    private final Color intensity;

    /**
     * Constant representing no ambient light (black).
     */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Constructor that sets the ambient light intensity.
     * @param intensity the color intensity of the ambient light
     */
    public AmbientLight(Color intensity) {
        this.intensity = intensity;
    }

    /**
     * Returns the intensity of the ambient light.
     * @return the color intensity
     */
    public Color getIntensity() {
        return intensity;
    }
}

