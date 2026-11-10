import java.awt.image.BufferedImage;

public class Animation {
    BufferedImage[] frames;
    int frameDelay;
    boolean loop;
    int counter = 0;
    int currentFrame = 0;
    int[] offsetX;
    int[] offsetY;

    // frameDelay how many ticks each frame stays up
    Animation(BufferedImage[] frames, int frameDelay, boolean loop) {
        this.frames = frames;
        this.frameDelay = frameDelay;
        this.loop = loop;
        offsetX = new int[frames.length];
        offsetY = new int[frames.length];
    }

    // bumps the anim on by 1 tick
    void update() {
        counter++;
        if (counter >= frameDelay) {
            counter = 0;
            if (currentFrame < frames.length - 1) {
                currentFrame++;
            } else if (loop) {
                currentFrame = 0;
            }
        }
    }

    // restarts the anim from frame 0
    void reset() {
        counter = 0;
        currentFrame = 0;
    }

    // true once a non looping anim hits its last frame
    boolean isFinished() {
        return !loop && currentFrame == frames.length - 1 && counter == frameDelay - 1;
    }

    // gives back the frame to draw rn
    BufferedImage getFrame() {
        return frames[currentFrame];
    }
}
