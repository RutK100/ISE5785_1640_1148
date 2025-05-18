package lighting;
import primitives.Color;

/**
 * Represents ambient light in a scene.
 */
public class AmbientLight extends Light{


    /**
     * Constant representing no ambient light (black).
     */
    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    /**
     * Constructor that sets the ambient light intensity.
     * @param intensityAmbientLight the color intensity of the ambient light
     */
    public AmbientLight(Color intensityAmbientLight) {
        super(intensityAmbientLight);
    }


}

