import java.awt.image.BufferedImage;

public class Tile {
    BufferedImage image;
    boolean solid;

    // solid = wall so u cant walk thru it
    Tile(BufferedImage image, boolean solid) {
        this.image = image;
        this.solid = solid;
    }
}
