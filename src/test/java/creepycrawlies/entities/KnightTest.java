package creepycrawlies.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * At scale 1 a knight at (0,0) has his feet hitbox at (10,24) size 12x8,
 * so the centre of his feet is (16,28). Hits are aimed relative to that point.
 */
class KnightTest {
    private static final int FEET_X = 16;
    private static final int FEET_Y = 28;

    private Knight knight;

    @BeforeEach
    void setUp() {
        knight = new Knight(0, 0, 1);
    }

    @Test
    void startingStateAndDirectionChecks() {
        assertEquals(100, knight.getHp());
        assertEquals("down", knight.getFacing());
        assertFalse(knight.isDead());

        assertEquals("right", knight.directionTo(FEET_X + 50, FEET_Y));
        assertEquals("left", knight.directionTo(FEET_X - 50, FEET_Y));
        assertEquals("up", knight.directionTo(FEET_X, FEET_Y - 50));
        assertEquals("down", knight.directionTo(FEET_X, FEET_Y + 50));

        // exactly on the diagonal counts as vertical
        assertEquals("down", knight.directionTo(FEET_X + 10, FEET_Y + 10));
        assertEquals("up", knight.directionTo(FEET_X - 10, FEET_Y - 10));
    }

    @Test
    void damageHealthStopsAtZeroAndDeath() {
        assertFalse(knight.takeHit(10, FEET_X, FEET_Y + 50));
        assertEquals(90, knight.getHp());

        knight.takeHit(1000, FEET_X, FEET_Y + 50);
        assertEquals(0, knight.getHp());
        assertTrue(knight.isDead());

        assertFalse(knight.takeHit(10, FEET_X, FEET_Y + 50), "a dead knight ignores further hits");
        assertEquals(0, knight.getHp());
    }

    @Test
    void blocking() {
        knight.block();
        assertTrue(knight.takeHit(10, FEET_X, FEET_Y + 50), "facing the hit blocks it");
        assertEquals(100, knight.getHp());

        assertFalse(knight.takeHit(10, FEET_X, FEET_Y - 50), "a hit from behind gets through");
        assertEquals(90, knight.getHp());

        Knight released = new Knight(0, 0, 1);
        released.block();
        released.stopBlock();
        assertFalse(released.takeHit(10, FEET_X, FEET_Y + 50), "releasing block lets hits through");
        assertEquals(90, released.getHp());
    }

    @Test
    void attackOnlyHitsOnItsHitFrameAndOnlyOnce() {
        knight.attack();
        assertNull(knight.attackBox(), "frame 0 is the wind-up, it shouldn't hit yet");
        for (int i = 0; i < 5; i++) {
            knight.update();
        }
        assertNotNull(knight.attackBox(), "frame 1 is the hit frame");
        knight.markHitLanded();
        assertNull(knight.attackBox(), "the same swing shouldn't hit twice");
    }

    @Test
    void attackReturnsToIdleWhenFinished() {
        knight.attack();
        for (int i = 0; i < 100; i++) {
            knight.update();
        }
        assertEquals("idle_down", knight.getCurrentAnimationName());
    }
}
