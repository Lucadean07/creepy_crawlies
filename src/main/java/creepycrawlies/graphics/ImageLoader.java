package creepycrawlies.graphics;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageLoader {

    // loads 1 img from a file path
    public static BufferedImage loadImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            System.out.println("Could not load image: " + path);
            return null;
        }
    }

    // chops 1 16x16 tile outta a tileset - col n row are in tiles not px
    public static BufferedImage cutTile(BufferedImage sheet, int col, int row) {
        return sheet.getSubimage(col * 16, row * 16, 16, 16);
    }

    // chops a tile thats bigger than 16x16 - wide n tall are in tiles too
    public static BufferedImage cutBigTile(BufferedImage sheet, int col, int row, int wide, int tall) {
        return sheet.getSubimage(col * 16, row * 16, wide * 16, tall * 16);
    }

    // chops a horizontal strip into square frames - frame size = img height
    public static BufferedImage[] loadStrip(String path) {
        BufferedImage sheet = loadImage(path);
        int frameSize = sheet.getHeight();
        int frameCount = sheet.getWidth() / frameSize;
        BufferedImage[] frames = new BufferedImage[frameCount];

        for (int i = 0; i < frameCount; i++) {
            frames[i] = sheet.getSubimage(i * frameSize, 0, frameSize, frameSize);
        }
        return frames;
    }
}
