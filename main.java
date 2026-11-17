import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

// add j unit

public class main extends JPanel implements KeyListener {
    int scale = 3;
    Knight knight = new Knight(250, 200, scale);
    Dungeon dungeon = new Dungeon(scale);
    Slime slime = new Slime(3, 4, scale);

    boolean wHeld = false;
    boolean aHeld = false;
    boolean sHeld = false;
    boolean dHeld = false;

    // sets up the panel + mouse clicks + the game loop at roughly 60 fps
    main() {
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);

        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (knight.dead) return;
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
    void gameLoop() {
        if (knight.dead) {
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

            java.awt.Rectangle swing = knight.attackBox();
            if (swing != null && swing.intersects(slime.hitbox())) {
                slime.takeHit(knight.damage);
                knight.hitLanded = true;
            }
            if (slime.dead) {
                slime = null;
            }
        }
        repaint();
    }

    // corner slash if 2 keys are held or else just a normal attack
    void attack() {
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
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        dungeon.draw(g);
        if (slime != null) slime.draw(g);
        knight.draw(g);

        if (knight.dead) {
            g.setColor(Color.RED);
            g.drawString("YOU DIED - press R to restart", getWidth() / 2 - 90, getHeight() / 2);
        }

        g.setColor(Color.WHITE);
        g.drawString("WASD: move   Left click: attack", 10, 20);
        g.drawString("Right click: spin   Q: block   H: damage test   R: new room", 10, 40);
        g.drawString("Animation: " + knight.currentName, 10, 60);
    }

    // handles key presses for movement n actions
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
    void newRoom() {
        dungeon.newRoom();
        if (knight.dead) {
            knight = new Knight(250, 200, scale);
        }
        knight.x = 250;
        knight.y = 200;
        slime = new Slime(3, 4, scale);
    }

    // stops moving when u let go of a key
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_W) wHeld = false;
        if (key == KeyEvent.VK_A) aHeld = false;
        if (key == KeyEvent.VK_S) sHeld = false;
        if (key == KeyEvent.VK_D) dHeld = false;

        if (key == KeyEvent.VK_Q) knight.stopBlock();
    }

    // not used but KeyListener needs it for some reason?? note : check docs later
    public void keyTyped(KeyEvent e) {
    }

    // opens the game window
    public static void main(String[] args) {
        JFrame frame = new JFrame("Creepy Crawlies");
        frame.add(new main());
        frame.setSize(640, 480);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
