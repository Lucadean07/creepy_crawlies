package creepycrawlies.graphics;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class AnimationTest {

    private static BufferedImage[] blankFrames(int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        }
        return frames;
    }

    private static void tick(Animation animation, int times) {
        for (int i = 0; i < times; i++) {
            animation.update();
        }
    }

    @Test
    void frameTimingAndLooping() {
        Animation timed = new Animation(blankFrames(3), 4, true);
        tick(timed, 3);
        assertEquals(0, timed.getCurrentFrame(), "should stay on a frame until the delay has passed");
        tick(timed, 1);
        assertEquals(1, timed.getCurrentFrame());

        Animation looping = new Animation(blankFrames(3), 2, true);
        tick(looping, 6);
        assertEquals(0, looping.getCurrentFrame(), "should wrap back to the first frame");
        assertFalse(looping.isFinished(), "a looping animation never finishes");
    }

    @Test
    void nonLoopingAnimationStopsAndReportsFinished() {
        Animation animation = new Animation(blankFrames(3), 2, false);
        assertFalse(animation.isFinished());
        tick(animation, 5);
        assertTrue(animation.isFinished());

        Animation longRun = new Animation(blankFrames(3), 2, false);
        tick(longRun, 50);
        assertEquals(2, longRun.getCurrentFrame(), "should hold the last frame");
    }

    @Test
    void finishedAnimationStaysFinished() {
        Animation animation = new Animation(blankFrames(3), 2, false);
        tick(animation, 5);
        assertTrue(animation.isFinished());
        tick(animation, 1);
        assertTrue(animation.isFinished(), "checking one tick late should not un-finish the animation");
    }

    @Test
    void resetSingleFrameAndCopyProgress() {
        Animation reset = new Animation(blankFrames(3), 1, false);
        tick(reset, 2);
        reset.reset();
        assertEquals(0, reset.getCurrentFrame());
        assertFalse(reset.isFinished());

        Animation single = new Animation(blankFrames(1), 1, true);
        tick(single, 10);
        assertEquals(0, single.getCurrentFrame());
        assertNotNull(single.getFrame());

        Animation source = new Animation(blankFrames(3), 3, false);
        tick(source, 4);
        Animation target = new Animation(blankFrames(3), 3, false);
        target.copyProgressFrom(source);
        assertEquals(1, target.getCurrentFrame());
        tick(target, 2);
        assertEquals(2, target.getCurrentFrame(), "the counter should carry over too, not just the frame");
    }

    @Test
    void rejectsEmptyFramesAndZeroDelay() {
        assertThrows(IllegalArgumentException.class, () -> new Animation(new BufferedImage[0], 1, true));
        assertThrows(IllegalArgumentException.class, () -> new Animation(blankFrames(2), 0, true));
    }
}
