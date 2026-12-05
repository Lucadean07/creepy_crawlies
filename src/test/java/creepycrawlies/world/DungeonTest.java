package creepycrawlies.world;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import creepycrawlies.ai.Pathfinder;

/**
   Rooms are random, so each property is checked over many seeded rooms.
   Seeding keeps a failure reproducible: the message names the seed that broke it.
 */
class DungeonTest {
    private static final int ROOMS_TO_CHECK = 2000;

    private static Dungeon room(long seed) {
        return new Dungeon(1, new Random(seed));
    }

    @Test
    void mapEdgesWallsDoorAndWallCollision() {
        Dungeon dungeon = room(1);

        // off the edge of the map is never walkable
        assertFalse(dungeon.isWalkable(-1, 3));
        assertFalse(dungeon.isWalkable(3, -1));
        assertFalse(dungeon.isWalkable(Dungeon.COLS, 3));
        assertFalse(dungeon.isWalkable(3, Dungeon.ROWS));

        // the border is all wall
        for (int col = 0; col < Dungeon.COLS; col++) {
            assertFalse(dungeon.isWalkable(col, 0));
            assertFalse(dungeon.isWalkable(col, 1));
            assertFalse(dungeon.isWalkable(col, Dungeon.ROWS - 1));
        }
        for (int row = 0; row < Dungeon.ROWS; row++) {
            assertFalse(dungeon.isWalkable(0, row));
            assertFalse(dungeon.isWalkable(Dungeon.COLS - 1, row));
        }

        // the door takes up 2x2 cells
        assertEquals('D', dungeon.getCell(Dungeon.DOOR_COL, 0));
        assertEquals('+', dungeon.getCell(Dungeon.DOOR_COL + 1, 0));
        assertEquals('+', dungeon.getCell(Dungeon.DOOR_COL, 1));
        assertEquals('+', dungeon.getCell(Dungeon.DOOR_COL + 1, 1));

        // wall collision
        int tile = 16;
        Rectangle inSpawn = new Rectangle(Dungeon.SPAWN_MIN_COL * tile + 2, Dungeon.SPAWN_MIN_ROW * tile + 2, 8, 8);
        Rectangle overlappingLeftWall = new Rectangle(tile - 4, 4 * tile, 8, 8);
        assertFalse(dungeon.hitsWall(inSpawn));
        assertTrue(dungeon.hitsWall(overlappingLeftWall));
    }

    @Test
    void decorationCountIsBetweenThreeAndEight() {
        for (long seed = 0; seed < ROOMS_TO_CHECK; seed++) {
            Dungeon dungeon = room(seed);
            int decorations = 0;
            for (int row = 0; row < Dungeon.ROWS; row++) {
                for (int col = 0; col < Dungeon.COLS; col++) {
                    char cell = dungeon.getCell(col, row);
                    if (cell == 'p' || cell == 'b') {
                        decorations++;
                    }
                }
            }
            assertTrue(decorations >= 3 && decorations <= 8, "seed " + seed + " placed " + decorations);
        }
    }

    @Test
    void playerSpawnAndDoorwayAreAlwaysClear() {
        for (long seed = 0; seed < ROOMS_TO_CHECK; seed++) {
            Dungeon dungeon = room(seed);
            for (int row = Dungeon.SPAWN_MIN_ROW; row <= Dungeon.SPAWN_MAX_ROW; row++) {
                for (int col = Dungeon.SPAWN_MIN_COL; col <= Dungeon.SPAWN_MAX_COL; col++) {
                    assertTrue(dungeon.isWalkable(col, row), "seed " + seed + " blocked spawn cell " + col + "," + row);
                }
            }
            assertTrue(dungeon.isWalkable(Dungeon.DOOR_COL, 2), "seed " + seed + " blocked the doorway");
            assertTrue(dungeon.isWalkable(Dungeon.DOOR_COL + 1, 2), "seed " + seed + " blocked the doorway");
        }
    }

    @Test
    void slimeSpawnIsAlwaysClear() {
        for (long seed = 0; seed < ROOMS_TO_CHECK; seed++) {
            Dungeon dungeon = room(seed);
            assertTrue(dungeon.isWalkable(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW),
                    "seed " + seed + " put a decoration on the slime's spawn tile");
        }
    }

    @Test
    void slimeCanAlwaysReachThePlayerSpawn() {
        Point slimeSpawn = new Point(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW);
        Point playerSpawn = new Point(Dungeon.SPAWN_MIN_COL + 1, Dungeon.SPAWN_MIN_ROW + 1);
        for (long seed = 0; seed < ROOMS_TO_CHECK; seed++) {
            Dungeon dungeon = room(seed);
            if (!dungeon.isWalkable(slimeSpawn.x, slimeSpawn.y)) {
                continue; // covered by slimeSpawnIsAlwaysClear
            }
            assertFalse(Pathfinder.findPath(slimeSpawn, playerSpawn, dungeon).isEmpty(), "seed " + seed + " walled the slime in");
        }
    }
}
