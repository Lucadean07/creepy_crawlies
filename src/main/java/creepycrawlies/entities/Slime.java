package creepycrawlies.entities;

import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import creepycrawlies.ai.Node;
import creepycrawlies.graphics.Animation;
import creepycrawlies.graphics.HealthBar;
import creepycrawlies.graphics.ImageLoader;
import creepycrawlies.world.Dungeon;

public class Slime {
    private String sheetPath = "GB Paper Dungeon/Characters/Enemies/Slime Paper GB.png";
    private int scale;
    private int tileSize;
    private int speed = 2;
    private int waitTime = 40;

    private Animation idle;
    private Animation hop;
    private Animation current;

    private int x;
    private int y;
    private int targetX;
    private int targetY;
    private boolean hopping = false;
    private int waitTimer = 0;

    private int maxHp = 100;
    private int hp = maxHp;
    private int damage = 10;
    private boolean dead = false;
    private int stunTime = 60;
    private int stunTimer = 0;
    private int attackCooldown = 60;
    private int attackTimer = 0;
    private int moveSpeed = speed;
    private int knockbackSpeed = 6;
    private int knockbackStun = 20;

    // x n y are the top left of the tile the slime sits on
    public Slime(int col, int row, int scale) {
        this.scale = scale;
        tileSize = 16 * scale;
        x = col * tileSize;
        y = row * tileSize;
        loadAnimations();
        current = idle;
    }

    // each frame is 1 tile wide n 2 tiles tall
    private void loadAnimations() {
        BufferedImage sheet = ImageLoader.loadImage(sheetPath);

        BufferedImage[] idleFrames = {
            ImageLoader.cutBigTile(sheet, 0, 0, 1, 2),
            ImageLoader.cutBigTile(sheet, 1, 0, 1, 2),
        };
        BufferedImage[] hopFrames = {
            ImageLoader.cutBigTile(sheet, 2, 0, 1, 2),
            ImageLoader.cutBigTile(sheet, 3, 0, 1, 2),
        };

        idle = new Animation(idleFrames, 15, true);
        hop = new Animation(hopFrames, 6, false);
    }

    // waits a bit then hops 1 tile along the path to the knight
    public void update(Knight knight, Dungeon dungeon) {
        current.update();
        if (attackTimer > 0) attackTimer--;

        // finish the hop even when stunned so it stays lined up w the tiles
        if (hopping) {
            moveTowardTarget();
        }

        if (stunTimer > 0) {
            stunTimer--;
            return;
        }

        tryAttack(knight, dungeon);
        if (hopping) {
            return;
        }

        waitTimer++;
        if (waitTimer < waitTime) {
            return;
        }
        waitTimer = 0;

        Point start = new Point(x / tileSize, y / tileSize);
        Point goal = knightTile(knight);
        ArrayList<Point> path = findPath(start, goal, dungeon);
        if (path.isEmpty()) {
            return;
        }

        Point next = path.get(0);
        targetX = next.x * tileSize;
        targetY = next.y * tileSize;
        hopping = true;
        current = hop;
        current.reset();
    }

    // slides toward the target tile n lands when it gets there
    private void moveTowardTarget() {
        // clamped so it cant overshoot the target
        if (x < targetX) x += Math.min(moveSpeed, targetX - x);
        if (x > targetX) x -= Math.min(moveSpeed, x - targetX);
        if (y < targetY) y += Math.min(moveSpeed, targetY - y);
        if (y > targetY) y -= Math.min(moveSpeed, y - targetY);

        if (x == targetX && y == targetY) {
            hopping = false;
            moveSpeed = speed;
            current = idle;
            current.reset();
        }
    }

    private void tryAttack(Knight knight, Dungeon dungeon) {
        Rectangle body = hitbox();
        if (attackTimer == 0 && body.intersects(knight.hitbox())) {
            boolean blocked = knight.takeHit(damage, (int) body.getCenterX(), (int) body.getCenterY());
            attackTimer = attackCooldown;
            if (blocked) {
                knockback(knight, dungeon);
            }
        }
    }

    // shoved 1 tile away from the knight if that tile isnt a wall
    private void knockback(Knight knight, Dungeon dungeon) {
        String dir = knight.directionTo((int) hitbox().getCenterX(), (int) hitbox().getCenterY());
        int col = Math.round((float) x / tileSize);
        int row = Math.round((float) y / tileSize);
        switch (dir) {
            case "up" -> row--;
            case "down" -> row++;
            case "left" -> col--;
            default -> col++;
        }
        if (!dungeon.isWalkable(col, row)) {
            return;
        }
        targetX = col * tileSize;
        targetY = row * tileSize;
        hopping = true;
        moveSpeed = knockbackSpeed;
        stunTimer = knockbackStun;
        current = idle;
    }

    public void takeHit(int amount) {
        hp = Math.max(0, hp - amount);
        if (hp == 0) {
            dead = true;
        }
        stunTimer = stunTime;
        waitTimer = 0;
    }

    public Rectangle hitbox() {
        return new Rectangle(x + 2 * scale, y + 2 * scale, tileSize - 4 * scale, tileSize - 4 * scale);
    }

    // the tile the knights feet are on
    private Point knightTile(Knight knight) {
        Rectangle feet = knight.hitbox();
        int col = (int) feet.getCenterX() / tileSize;
        int row = (int) feet.getCenterY() / tileSize;
        return new Point(col, row);
    }

    private ArrayList<Point> findPath(Point start, Point goal, Dungeon dungeon) {
      
        ArrayList<Point> path = new ArrayList<>();

        ArrayList<Node> open = new ArrayList<>();
        boolean[][] closed = new boolean[dungeon.getCols()][dungeon.getRows()];
        int[] dirCols = {1, -1, 0, 0, 1, 1, -1, -1};
        int[] dirRows = {0, 0, 1, -1, 1, -1, 1, -1};

        int startH = heuristic(start.x, start.y, goal);
        Node startNode = new Node(start.x, start.y, 0, startH, null);
        open.add(startNode);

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

            for (int i = 0; i < 8; i++) {
                int c = node.getCol() + dirCols[i];
                int r = node.getRow() + dirRows[i];
                if (!dungeon.isWalkable(c, r) || closed[c][r]) continue;

                // diagonal movement: costs 14 vs 10 straight, n cant cut past a wall corner
                boolean diagonal = dirCols[i] != 0 && dirRows[i] != 0;
                if (diagonal && (!dungeon.isWalkable(node.getCol() + dirCols[i], node.getRow()) || !dungeon.isWalkable(node.getCol(), node.getRow() + dirRows[i]))) continue;

                int h = heuristic(c, r, goal);
                open.add(new Node(c, r, node.getG() + (diagonal ? 14 : 10), h, node));
            }
        }
        return path;
    }

    private int heuristic(int col, int row, Point goal) {
        int dx = Math.abs(col - goal.x);
        int dy = Math.abs(row - goal.y);
        return 10 * Math.max(dx, dy) + 4 * Math.min(dx, dy);
    }

    // the sprite is 2 tiles tall so it gets drawn 1 tile up
    public void draw(Graphics g) {
        // flickers while stunned
        if (stunTimer == 0 || (stunTimer / 5) % 2 == 0) {
            g.drawImage(current.getFrame(), x, y - tileSize, tileSize, tileSize * 2, null);
        }
        HealthBar.draw(g, x + 2 * scale, y - 6, tileSize - 4 * scale, hp, maxHp);
    }

    public boolean isDead() {
        return dead;
    }
}
