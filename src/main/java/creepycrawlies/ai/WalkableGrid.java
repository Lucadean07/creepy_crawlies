package creepycrawlies.ai;

/**
 * Anything the pathfinder can search across. The dungeon implements it for the real game,
 * and the tests pass in small hand-drawn grids, so the pathfinder never needs to know
 * about tiles, images or the Dungeon class.
 */
public interface WalkableGrid {
    int getCols();

    int getRows();

    boolean isWalkable(int col, int row);
}
