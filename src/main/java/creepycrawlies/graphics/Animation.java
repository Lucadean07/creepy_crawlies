package creepycrawlies.graphics;

import java.awt.image.BufferedImage;

public class Animation {
    private final BufferedImage[] frames;
    private final int frameDelay;
    private final boolean loop;
    private int counter = 0;
    private int currentFrame = 0;
    private int[] offsetX;
    private int[] offsetY;

    // frameDelay how many ticks each frame stays up
    public Animation(BufferedImage[] frames, int frameDelay, boolean loop) {
        // fail straight away with a clear message instead of crashing later in getFrame or update
        if (frames == null || frames.length == 0) {
            throw new IllegalArgumentException("An animation needs at least one frame");
        }
        if (frameDelay < 1) {
            throw new IllegalArgumentException("frameDelay must be at least 1 tick, was " + frameDelay);
        }
        this.frames = frames;
        this.frameDelay = frameDelay;
        this.loop = loop;
        offsetX = new int[frames.length];
        offsetY = new int[frames.length];
    }

    // bumps the anim on by 1 tick
    public void update() {
        // freeze once finished, otherwise the counter wraps n isFinished flips back to false next tick
        if (isFinished()) {
            return;
        }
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
    public void reset() {
        counter = 0;
        currentFrame = 0;
    }

    // true once a non looping anim hits its last frame
    public boolean isFinished() {
        return !loop && currentFrame == frames.length - 1 && counter == frameDelay - 1;
    }

    // gives back the frame to draw rn
    public BufferedImage getFrame() {
        return frames[currentFrame];
    }

    public int getCurrentFrame() {
        return currentFrame;
    }

    // pixel nudge for the current frame, for sprites that sit off-centre in their png
    public int getOffsetX() {
        return offsetX[currentFrame];
    }

    public int getOffsetY() {
        return offsetY[currentFrame];
    }

    public void setOffsetX(int[] offsetX) {
        this.offsetX = offsetX;
    }

    public void setOffsetY(int[] offsetY) {
        this.offsetY = offsetY;
    }

    // carries on from the same point as another anim, used when the knight turns mid-action
    public void copyProgressFrom(Animation other) {
        currentFrame = other.currentFrame;
        counter = other.counter;
    }
}
