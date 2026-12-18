package creepycrawlies.game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import creepycrawlies.entities.Knight;
import creepycrawlies.entities.Slime;
import creepycrawlies.world.Dungeon;

public class Game extends JPanel implements KeyListener {
    private int scale = 3;
    private Knight knight = new Knight(250, 200, scale);
    private Dungeon dungeon = new Dungeon(scale);
    private List<Slime> slimes = new ArrayList<>();
    private Random random = new Random();

    // the loop ticks every 16ms so 188 ticks is about 3 seconds
    private static final int SLIME_SPAWN_TICKS = 188;
    // each wave spawns between 1 n this many slimes
    private static final int MAX_SLIMES_PER_WAVE = 3;
    private static final int MAX_SLIMES = 10;
    // slimes wont spawn closer than this many tiles to the knight
    private static final int SPAWN_SAFE_DISTANCE = 3;
    private int spawnTimer = 0;

    private boolean wHeld = false;
    private boolean aHeld = false;
    private boolean sHeld = false;
    private boolean dHeld = false;

    // sets up the panel + mouse clicks + the game loop at roughly 60 fps
    public Game() {
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);
        slimes.add(new Slime(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW, scale));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (knight.isDead()) return;
                if (SwingUtilities.isRightMouseButton(e)) {
                    knight.spin();
                } else {
                    attack();
                }
            }
        });

        Timer timer = new Timer(16, e -> gameLoop());
        timer.start();
    }

    // runs every tick : moves n updates the knight then redraws
    private void gameLoop() {
        if (knight.isDead()) {
            repaint();
            return;
        }

        int dx = 0;
        int dy = 0;
        if (aHeld) dx--;
        if (dHeld) dx++;
        if (wHeld) dy--;
        if (sHeld) dy++;

        knight.move(dx, dy, dungeon);
        knight.update();

        spawnTimer++;
        if (spawnTimer >= SLIME_SPAWN_TICKS) {
            spawnTimer = 0;
            int count = 1 + random.nextInt(MAX_SLIMES_PER_WAVE);
            for (int i = 0; i < count; i++) {
                spawnSlime();
            }
        }

        // 1 swing can hit every slime it touches, then its used up
        Rectangle swing = knight.attackBox();
        boolean hitAny = false;
        for (Slime slime : slimes) {
            slime.update(knight, dungeon);
            if (swing != null && swing.intersects(slime.hitbox())) {
                slime.takeHit(knight.getDamage());
                hitAny = true;
            }
        }
        if (hitAny) {
            knight.markHitLanded();
        }
        slimes.removeIf(Slime::isDead);
        repaint();
    }

    // puts a slime on a random free floor tile thats not right next to the knight
    private void spawnSlime() {
        if (slimes.size() >= MAX_SLIMES) return;

        int tileSize = 16 * scale;
        Rectangle feet = knight.hitbox();
        int knightCol = (int) feet.getCenterX() / tileSize;
        int knightRow = (int) feet.getCenterY() / tileSize;

        List<Point> options = new ArrayList<>();
        for (int row = 0; row < Dungeon.ROWS; row++) {
            for (int col = 0; col < Dungeon.COLS; col++) {
                if (!dungeon.isWalkable(col, row)) continue;
                int dist = Math.abs(col - knightCol) + Math.abs(row - knightRow);
                if (dist < SPAWN_SAFE_DISTANCE) continue;

                Rectangle cell = new Rectangle(col * tileSize, row * tileSize, tileSize, tileSize);
                boolean taken = false;
                for (Slime other : slimes) {
                    if (other.hitbox().intersects(cell)) {
                        taken = true;
                        break;
                    }
                }
                if (!taken) options.add(new Point(col, row));
            }
        }
        if (options.isEmpty()) return;

        Point tile = options.get(random.nextInt(options.size()));
        slimes.add(new Slime(tile.x, tile.y, scale));
    }

    // corner slash if 2 keys are held or else just a normal attack
    private void attack() {
        if (wHeld && aHeld) {
            knight.cornerSlash("up_left");
        } else if (wHeld && dHeld) {
            knight.cornerSlash("up_right");
        } else if (sHeld && aHeld) {
            knight.cornerSlash("down_left");
        } else if (sHeld && dHeld) {
            knight.cornerSlash("down_right");
        } else {
            knight.attack();
        }
    }

    // draws the map + knight + controls
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        dungeon.draw(g);
        for (Slime slime : slimes) slime.draw(g);
        knight.draw(g);

        if (knight.isDead()) {
            g.setColor(Color.RED);
            g.drawString("YOU DIED - press R to restart", getWidth() / 2 - 90, getHeight() / 2);
        }

        g.setColor(Color.WHITE);
        g.drawString("WASD: move   Left click: attack", 10, 20);
        g.drawString("Right click: spin   Q: block   H: damage test   R: new room", 10, 40);
        g.drawString("Animation: " + knight.getCurrentAnimationName(), 10, 60);
    }

    // handles key presses for movement n actions
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) wHeld = true;
        if (key == KeyEvent.VK_A) aHeld = true;
        if (key == KeyEvent.VK_S) sHeld = true;
        if (key == KeyEvent.VK_D) dHeld = true;

        if (key == KeyEvent.VK_Q) knight.block();
        if (key == KeyEvent.VK_H) knight.hurt();
        if (key == KeyEvent.VK_R) newRoom();
    }

    // new random room n puts the knight back in the middle - just for testing the gen
    private void newRoom() {
        dungeon.newRoom();
        if (knight.isDead()) {
            knight = new Knight(250, 200, scale);
        }
        knight.setPosition(250, 200);
        slimes.clear();
        slimes.add(new Slime(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW, scale));
        spawnTimer = 0;
    }

    // stops moving when u let go of a key
    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) wHeld = false;
        if (key == KeyEvent.VK_A) aHeld = false;
        if (key == KeyEvent.VK_S) sHeld = false;
        if (key == KeyEvent.VK_D) dHeld = false;

        if (key == KeyEvent.VK_Q) knight.stopBlock();
    }

    // not used but KeyListener needs it for some reason?? note : check docs later
    @Override
    public void keyTyped(KeyEvent e) {
    }

    // opens the game window
    public static void main(String[] args) {
        JFrame frame = new JFrame("Creepy Crawlies");
        frame.add(new Game());
        frame.setSize(640, 480);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
