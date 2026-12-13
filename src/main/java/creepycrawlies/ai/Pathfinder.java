package creepycrawlies.ai;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * A* search over a WalkableGrid, used by enemies to chase the knight.
 * Straight steps cost 10 and diagonal steps cost 14 (about 10 * sqrt 2) so everything stays in ints.
 */
public class Pathfinder {
    private static final int STRAIGHT_COST = 10;
    private static final int DIAGONAL_COST = 14;

    private static final int[] DIR_COLS = {1, -1, 0, 0, 1, 1, -1, -1};
    private static final int[] DIR_ROWS = {0, 0, 1, -1, 1, -1, 1, -1};

    // tiles to step on from start to goal, not including the start tile - empty if theres no way through
    public static List<Point> findPath(Point start, Point goal, WalkableGrid grid) {
        List<Point> path = new ArrayList<>();

        // the closed array is indexed by the start tile, so a start outside the grid would crash
        boolean startInside = start.x >= 0 && start.y >= 0 && start.x < grid.getCols() && start.y < grid.getRows();
        if (!startInside) {
            return path;
        }

        List<Node> open = new ArrayList<>();
        boolean[][] closed = new boolean[grid.getCols()][grid.getRows()];

        open.add(new Node(start.x, start.y, 0, heuristic(start.x, start.y, goal), null));

        while (!open.isEmpty()) {
            Node node = open.get(0);
            for (Node n : open) {
                if (n.f() < node.f()) node = n;
            }
            open.remove(node);

            if (node.getCol() == goal.x && node.getRow() == goal.y) {
                // walk back thru parents  skip the start tile
                while (node.getParent() != null) {
                    path.add(0, new Point(node.getCol(), node.getRow()));
                    node = node.getParent();
                }
                return path;
            }

            if (closed[node.getCol()][node.getRow()]) continue;
            closed[node.getCol()][node.getRow()] = true;

            for (int i = 0; i < DIR_COLS.length; i++) {
                int c = node.getCol() + DIR_COLS[i];
                int r = node.getRow() + DIR_ROWS[i];
                if (!grid.isWalkable(c, r) || closed[c][r]) continue;

                // diagonal movement: costs 14 vs 10 straight, n cant cut past a wall corner
                boolean diagonal = DIR_COLS[i] != 0 && DIR_ROWS[i] != 0;
                if (diagonal && (!grid.isWalkable(node.getCol() + DIR_COLS[i], node.getRow()) || !grid.isWalkable(node.getCol(), node.getRow() + DIR_ROWS[i]))) continue;

                int h = heuristic(c, r, goal);
                open.add(new Node(c, r, node.getG() + (diagonal ? DIAGONAL_COST : STRAIGHT_COST), h, node));
            }
        }
        return path;
    }

    // octile distance: diagonal steps for the shorter axis, straight steps for the rest
    public static int heuristic(int col, int row, Point goal) {
        int dx = Math.abs(col - goal.x);
        int dy = Math.abs(row - goal.y);
        return STRAIGHT_COST * Math.max(dx, dy) + (DIAGONAL_COST - STRAIGHT_COST) * Math.min(dx, dy);
    }
}
