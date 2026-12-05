package creepycrawlies.ai;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Point;
import java.util.List;

import org.junit.jupiter.api.Test;

class PathfinderTest {

    /** A grid drawn as text: '#' is a wall, anything else is walkable. */
    private static WalkableGrid grid(String... rows) {
        return new WalkableGrid() {
            @Override
            public int getCols() {
                return rows[0].length();
            }

            @Override
            public int getRows() {
                return rows.length;
            }

            @Override
            public boolean isWalkable(int col, int row) {
                return col >= 0 && row >= 0 && col < getCols() && row < getRows() && rows[row].charAt(col) != '#';
            }
        };
    }

    private static int pathCost(Point start, List<Point> path) {
        int cost = 0;
        Point previous = start;
        for (Point step : path) {
            boolean diagonal = step.x != previous.x && step.y != previous.y;
            cost += diagonal ? 14 : 10;
            previous = step;
        }
        return cost;
    }

    @Test
    void straightAndDiagonalPathsOnOpenGrid() {
        List<Point> straight = Pathfinder.findPath(new Point(0, 0), new Point(4, 0), grid("....."));
        assertEquals(4, straight.size());
        assertEquals(new Point(4, 0), straight.get(straight.size() - 1));

        WalkableGrid open = grid("....", "....", "....", "....");
        List<Point> diagonal = Pathfinder.findPath(new Point(0, 0), new Point(3, 3), open);
        assertEquals(3, diagonal.size(), "should go straight down the diagonal, not 6 straight steps");
    }

    @Test
    void avoidsWallsAndNeverCutsWallCorners() {
        WalkableGrid walled = grid(
                ".#...",
                ".#.#.",
                "...#.");
        List<Point> path = Pathfinder.findPath(new Point(0, 0), new Point(4, 0), walled);
        assertFalse(path.isEmpty());
        for (Point step : path) {
            assertTrue(walled.isWalkable(step.x, step.y), "path stepped on a wall at " + step);
        }

        // the diagonal step from (0,0) to (1,1) would clip the wall at (1,0), so it has to go round
        WalkableGrid corner = grid(
                ".#",
                "..");
        assertEquals(List.of(new Point(0, 1), new Point(1, 1)), Pathfinder.findPath(new Point(0, 0), new Point(1, 1), corner));
    }

    @Test
    void startEqualsGoalOrUnreachableGoalGivesEmptyPath() {
        WalkableGrid open = grid(".....", ".....", ".....");
        assertTrue(Pathfinder.findPath(new Point(2, 1), new Point(2, 1), open).isEmpty());

        WalkableGrid boxedIn = grid(
                ".....",
                "..###",
                "..#..",
                "..###");
        assertTrue(Pathfinder.findPath(new Point(0, 0), new Point(3, 2), boxedIn).isEmpty());
    }

    @Test
    void goalOnAWallOrStartOutsideGridGivesEmptyPath() {
        assertTrue(Pathfinder.findPath(new Point(0, 0), new Point(2, 0), grid("..#..")).isEmpty());

        WalkableGrid open = grid("...", "...");
        assertTrue(Pathfinder.findPath(new Point(-1, 0), new Point(2, 1), open).isEmpty());
        assertTrue(Pathfinder.findPath(new Point(5, 5), new Point(2, 1), open).isEmpty());
    }

    @Test
    void heuristicValues() {
        assertEquals(0, Pathfinder.heuristic(3, 4, new Point(3, 4)));
        assertEquals(30, Pathfinder.heuristic(0, 0, new Point(3, 0)));
        assertEquals(42, Pathfinder.heuristic(0, 0, new Point(3, 3)));
        assertEquals(34, Pathfinder.heuristic(0, 0, new Point(3, 1)));

        // on an open grid the octile estimate is exactly the real cost, so A* finds the shortest path
        Point start = new Point(0, 0);
        Point goal = new Point(5, 2);
        List<Point> path = Pathfinder.findPath(start, goal, grid("......", "......", "......", "......"));
        assertEquals(Pathfinder.heuristic(start.x, start.y, goal), pathCost(start, path));
    }
}
