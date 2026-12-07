package creepycrawlies.world;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

import creepycrawlies.ai.WalkableGrid;
import creepycrawlies.graphics.ImageLoader;

public class Dungeon implements WalkableGrid {
    private static final String TILESET = "GB Paper Dungeon/Tileset/2023-10-08-203745-GB Dungeon Tileset.png";
    private static final String DECO_SHEET = "GB Paper Dungeon/Tileset/2023-10-08-203751-Decorations .png";
    private static final int FLOOR_VARIANTS = 2;

    public static final int COLS = 13;
    public static final int ROWS = 9;
    public static final int DOOR_COL = COLS / 2;

    // 3x3 block of tiles round where the knight spawns, kept clear so he never starts stuck
    public static final int SPAWN_MIN_COL = 5;
    public static final int SPAWN_MAX_COL = 7;
    public static final int SPAWN_MIN_ROW = 4;
    public static final int SPAWN_MAX_ROW = 6;

    public static final int SLIME_SPAWN_COL = 3;
    public static final int SLIME_SPAWN_ROW = 4;

    private final int scale;
    private final int tileSize;
    private final Random random;

    private Tile[] floors;
    private Tile wall;
    private Tile pot;
    private Tile barrel;
    private Tile door;
    private int floorVariant;

    // # = wall  . = floor  p = pot  b = barrel  D = door  + = covered by a big tile
    private char[][] map;

    // chops the tiles outta the sheets n makes the 1st room
    public Dungeon(int scale) {
        this(scale, new Random());
        loadTiles();
    }

    // no sprites loaded - lets the tests build rooms from a seeded Random without any image files
    Dungeon(int scale, Random random) {
        this.scale = scale;
        this.tileSize = 16 * scale;
        this.random = random;
        newRoom();
    }

    private void loadTiles() {
        BufferedImage sheet = ImageLoader.loadImage(TILESET);
        floors = new Tile[] {
            new Tile(ImageLoader.cutTile(sheet, 0, 1), false),
            new Tile(ImageLoader.cutTile(sheet, 4, 1), false),
        };
        wall = new Tile(ImageLoader.cutTile(sheet, 8, 10), true);
        door = new Tile(ImageLoader.cutBigTile(sheet, 12, 0, 2, 2), true);

        BufferedImage decos = ImageLoader.loadImage(DECO_SHEET);
        pot = new Tile(ImageLoader.cutTile(decos, 0, 1), true);
        barrel = new Tile(ImageLoader.cutTile(decos, 0, 3), true);
    }

    // makes a fresh random room that fills the screen
    public void newRoom() {
        floorVariant = random.nextInt(FLOOR_VARIANTS);
        map = new char[ROWS][COLS];

        // walls round the edge (top wall is 2 thick so the door fits) n floor in the middle
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                boolean edge = row <= 1 || row == ROWS - 1 || col == 0 || col == COLS - 1;
                if (edge) {
                    map[row][col] = '#';
                } else {
                    map[row][col] = '.';
                }
            }
        }

        // door in the top wall - its 2x2 so the other 3 cells r covered
        map[0][DOOR_COL] = 'D';
        map[0][DOOR_COL + 1] = '+';
        map[1][DOOR_COL] = '+';
        map[1][DOOR_COL + 1] = '+';

        int decoCount = 3 + random.nextInt(6);
        int placed = 0;
        while (placed < decoCount) {
            int row = 2 + random.nextInt(ROWS - 3);
            int col = 1 + random.nextInt(COLS - 2);
            boolean inFrontOfDoor = row == 2 && (col == DOOR_COL || col == DOOR_COL + 1);
            boolean playerSpawn = col >= SPAWN_MIN_COL && col <= SPAWN_MAX_COL && row >= SPAWN_MIN_ROW && row <= SPAWN_MAX_ROW;
            boolean slimeSpawn = col == SLIME_SPAWN_COL && row == SLIME_SPAWN_ROW;

            if (map[row][col] == '.' && !inFrontOfDoor && !playerSpawn && !slimeSpawn) {
                if (random.nextBoolean()) {
                    map[row][col] = 'p';
                } else {
                    map[row][col] = 'b';
                }
                placed++;
            }
        }
    }

    // turns a map char into its tile - null means another tile covers this cell
    private Tile getTile(char c) {
        return switch (c) {
            case '#' -> wall;
            case 'p' -> pot;
            case 'b' -> barrel;
            case 'D' -> door;
            case '+' -> null;
            default -> floors[floorVariant];
        };
    }

    // draws every tile on the map with floor underneath so decos have a bg
    public void draw(Graphics g) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Tile tile = getTile(map[row][col]);
                if (tile != null) {
                    int x = col * tileSize;
                    int y = row * tileSize;
                    g.drawImage(floors[floorVariant].getImage(), x, y, tileSize, tileSize, null);
                    g.drawImage(tile.getImage(), x, y, tile.getImage().getWidth() * scale, tile.getImage().getHeight() * scale, null);
                }
            }
        }
    }

    // true if the cell is inside the room n not solid
    @Override
    public boolean isWalkable(int col, int row) {
        if (col < 0 || row < 0 || col >= COLS || row >= ROWS) {
            return false;
        }
        return map[row][col] == '.';
    }

    // true if the box hits any solid tile - every non floor cell is solid, including the + cells under the door
    public boolean hitsWall(Rectangle box) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (map[row][col] != '.') {
                    Rectangle cellBox = new Rectangle(col * tileSize, row * tileSize, tileSize, tileSize);
                    if (box.intersects(cellBox)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    // the map character at a cell, see the key above the map field
    public char getCell(int col, int row) {
        return map[row][col];
    }

    @Override
    public int getCols() {
        return COLS;
    }

    @Override
    public int getRows() {
        return ROWS;
    }
}
