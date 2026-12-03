package creepycrawlies.game;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private Slime slime = new Slime(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW, scale);

    private boolean wHeld = false;
    private boolean aHeld = false;
    private boolean sHeld = false;
    private boolean dHeld = false;

    // sets up the panel + mouse clicks + the game loop at roughly 60 fps
    public Game() {
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);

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
        if (slime != null) {
            slime.update(knight, dungeon);

            Rectangle swing = knight.attackBox();
            if (swing != null && swing.intersects(slime.hitbox())) {
                slime.takeHit(knight.getDamage());
                knight.markHitLanded();
            }
            if (slime.isDead()) {
                slime = null;
            }
        }
        repaint();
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
        if (slime != null) slime.draw(g);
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
        slime = new Slime(Dungeon.SLIME_SPAWN_COL, Dungeon.SLIME_SPAWN_ROW, scale);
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
