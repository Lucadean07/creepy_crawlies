package creepycrawlies.world;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

import creepycrawlies.ai.WalkableGrid;
import creepycrawlies.graphics.ImageLoader;

public class Dungeon implements WalkableGrid {
    private String tileset = "GB Paper Dungeon/Tileset/2023-10-08-203745-GB Dungeon Tileset.png";
    private String decoSheet = "GB Paper Dungeon/Tileset/2023-10-08-203751-Decorations .png";
    private int scale;
    private int tileSize;
    private int cols = 13;
    private int rows = 9;
    private Random random = new Random();

    private Tile[] floors;
    private Tile[] walls;
    private Tile floor;
    private Tile wall;
    private Tile pot;
    private Tile barrel;
    private Tile door;

    // # = wall  . = floor  p = pot  b = barrel  D = door  + = covered by a big tile
    private char[][] map;

    // chops the tiles outta the sheets n makes the 1st room
    public Dungeon(int scale) {
        this.scale = scale;
        tileSize = 16 * scale;

        BufferedImage sheet = ImageLoader.loadImage(tileset);
        floors = new Tile[] {
            new Tile(ImageLoader.cutTile(sheet, 0, 1), false),
            new Tile(ImageLoader.cutTile(sheet, 4, 1), false),
        };
        walls = new Tile[] {
            new Tile(ImageLoader.cutTile(sheet, 8, 10), true),
        };
        door = new Tile(ImageLoader.cutBigTile(sheet, 12, 0, 2, 2), true);

        BufferedImage decos = ImageLoader.loadImage(decoSheet);
        pot = new Tile(ImageLoader.cutTile(decos, 0, 1), true);
        barrel = new Tile(ImageLoader.cutTile(decos, 0, 3), true);

        newRoom();
    }

    // makes a fresh random room that fills the screen
    public void newRoom() {
        floor = floors[random.nextInt(floors.length)];
        wall = walls[random.nextInt(walls.length)];
        map = new char[rows][cols];

        // walls round the edge (top wall is 2 thick so the door fits) n floor in the middle
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                boolean edge = row <= 1 || row == rows - 1 || col == 0 || col == cols - 1;
                if (edge) {
                    map[row][col] = '#';
                } else {
                    map[row][col] = '.';
                }
            }
        }

        // door in the top wall - its 2x2 so the other 3 cells r covered
        int doorCol = cols / 2;
        map[0][doorCol] = 'D';
        map[0][doorCol + 1] = '+';
        map[1][doorCol] = '+';
        map[1][doorCol + 1] = '+';

        int decoCount = 3 + random.nextInt(6);
        int placed = 0;
        while (placed < decoCount) {
            int row = 2 + random.nextInt(rows - 3);
            int col = 1 + random.nextInt(cols - 2);
            boolean nextToWall = row == 2 || row == rows - 2 || col == 1 || col == cols - 2;
            boolean inFrontOfDoor = row == 2 && (col == doorCol || col == doorCol + 1);
            boolean playerspawn = (row == 4 && col == 5) || (row == 4 && col == 6) || (row == 4 && col == 7) || (row == 5 && col == 5)|| (row == 5 && col == 6)|| (row == 5 && col == 7)|| (row == 6 && col == 5)|| (row == 6 && col == 6)|| (row == 6 && col == 7);

            if (map[row][col] == '.' && !inFrontOfDoor && !playerspawn) {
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
            default -> floor;
        };
    }

    // draws every tile on the map with floor underneath so decos have a bg
    public void draw(Graphics g) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = getTile(map[row][col]);
                if (tile != null) {
                    int x = col * tileSize;
                    int y = row * tileSize;
                    g.drawImage(floor.getImage(), x, y, tileSize, tileSize, null);
                    g.drawImage(tile.getImage(), x, y, tile.getImage().getWidth() * scale, tile.getImage().getHeight() * scale, null);
                }
            }
        }
    }

    // true if the cell is inside the room n not solid
    @Override
    public boolean isWalkable(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) {
            return false;
        }
        Tile tile = getTile(map[row][col]);
        return tile != null && !tile.isSolid();
    }

    // true if the box hits any solid tile
    public boolean hitsWall(Rectangle box) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = getTile(map[row][col]);
                if (tile != null && tile.isSolid()) {
                    Rectangle tileBox = new Rectangle(col * tileSize, row * tileSize, tile.getImage().getWidth() * scale, tile.getImage().getHeight() * scale);
                    if (box.intersects(tileBox)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public int getCols() {
        return cols;
    }

    @Override
    public int getRows() {
        return rows;
    }
}
