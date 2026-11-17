import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;

public class Knight {
    String folder = "Knight_Animations/";
    int baseSize = 32;
    int speed = 2;

    HashMap<String, Animation> animations = new HashMap<>();
    Animation current;
    String currentName = "";

    int x;
    int y;
    int scale;
    String facing = "down";
    boolean busy = false;
    boolean holdingBlock = false;
    String facingAfterAction = "";

    int maxHp = 100;
    int hp = maxHp;
    int damage = 50;
    boolean dead = false;
    boolean hitLanded = false;

    // makes the knight n loads all his anims
    Knight(int x, int y, int scale) {
        this.x = x;
        this.y = y;
        this.scale = scale;
        loadAnimations();
        play("idle_down");
    }

    // loads every strip from the Knight_Animations folder
    void loadAnimations() {
        String[] directions = {"up", "down", "left", "right"};

        for (String dir : directions) {
            BufferedImage[] run = loadimage.loadStrip(folder + "01_Run/run_" + dir + ".png");
            BufferedImage[] block = loadimage.loadStrip(folder + "02_Block/block_" + dir + ".png");
            BufferedImage[] attack = loadimage.loadStrip(folder + "05_Original_Attacks/attack_" + dir + ".png");
            BufferedImage[] hurt = loadimage.loadStrip(folder + "03_Hurt/hurt_" + dir + ".png");
            BufferedImage[] idle = {run[0]};

            animations.put("idle_" + dir, new Animation(idle, 1, true));
            animations.put("run_" + dir, new Animation(run, 8, true));
            animations.put("block_" + dir, new Animation(block, 8, false));
            animations.put("attack_" + dir, new Animation(attack, 5, false));
            animations.put("hurt_" + dir, new Animation(hurt, 5, false));
        }

        fixAttackOffsets();

        String[] corners = {"up_left", "up_right", "down_left", "down_right"};
        for (String corner : corners) {
            BufferedImage[] slash = loadimage.loadStrip(folder + "06_Corner_Attacks/corner_slash_" + corner + ".png");
            animations.put("corner_" + corner, new Animation(slash, 6, false));
        }

        animations.put("spin", new Animation(loadimage.loadStrip(folder + "04_Spin/spin_attack.png"), 2, false));
    }

    // shoves back anim frames that were offset in their pngs
    void fixAttackOffsets() {
        animations.get("attack_down").offsetY = new int[]{13, 11, 14};
        animations.get("attack_left").offsetX = new int[]{-8, -5, -5};
        animations.get("attack_right").offsetX = new int[]{8, 5, 5};
    }

    // swaps anim n restarts it if its new
    void play(String name) {
        if (name.equals(currentName)) {
            return;
        }
        current = animations.get(name);
        currentName = name;
        current.reset();
    }

    // starts an action like an attack but skips it if ones already going
    void startAction(String name, String endFacing) {
        if (busy) {
            return;
        }
        busy = true;
        hitLanded = false;
        facingAfterAction = endFacing;
        play(name);
    }

    // moves the knight but keeps action anims going while moving
    void move(int dx, int dy, Dungeon dungeon) {
        x += dx * speed;
        if (dungeon.hitsWall(hitbox())) {
            x -= dx * speed;
        }

        y += dy * speed;
        if (dungeon.hitsWall(hitbox())) {
            y -= dy * speed;
        }

        if (dx == 0 && dy == 0) {
            if (!busy) {
                play("idle_" + facing);
            }
            return;
        }

        if (dx < 0) {
            facing = "left";
        } else if (dx > 0) {
            facing = "right";
        } else if (dy < 0) {
            facing = "up";
        } else {
            facing = "down";
        }

        if (busy) {
            turnAction();
        } else {
            play("run_" + facing);
        }
    }

    // turns block/attack/hurt to face the new dir w/o restarting it
    void turnAction() {
        String action = currentName.split("_")[0];
        if (!action.equals("block") && !action.equals("attack") && !action.equals("hurt")) {
            return;
        }

        String newName = action + "_" + facing;
        if (newName.equals(currentName)) {
            return;
        }

        Animation next = animations.get(newName);
        next.currentFrame = current.currentFrame;
        next.counter = current.counter;
        current = next;
        currentName = newName;
        facingAfterAction = facing;
    }

    // normal poke attack whichever way hes facing
    void attack() {
        startAction("attack_" + facing, facing);
    }

    // diagonal sweep n he ends up facing where the slash finishes
    void cornerSlash(String corner) {
        String endFacing = switch (corner) {
            case "up_left" -> "left";
            case "up_right" -> "up";
            case "down_left" -> "down";
            default -> "right";
        };
        startAction("corner_" + corner, endFacing);
    }

    // shield up whichever way hes facing
    void block() {
        holdingBlock = true;
        startAction("block_" + facing, facing);
    }

    // shield down when u let go of block
    void stopBlock() {
        holdingBlock = false;
    }

    // 360 spin attack
    void spin() {
        startAction("spin", facing);
    }

    // hurt anim in the facing dir - this one cuts off whatevers playing
    void hurt() {
        busy = false;
        startAction("hurt_" + facing, facing);
    }

    // true on the frame an attack should actually do dmg
    boolean isHitFrame() {
        boolean attacking = currentName.startsWith("attack_") || currentName.startsWith("corner_");
        return attacking && current.currentFrame == 1;
    }

    // area the current swing hits, or null if its not a hit frame / already hit something
    Rectangle attackBox() {
        if (hitLanded) {
            return null;
        }
        int s = scale;
        int cx = x + 16 * s;
        int cy = y + 20 * s;

        if (currentName.equals("spin") && current.currentFrame > 0) {
            return new Rectangle(cx - 20 * s, cy - 20 * s, 40 * s, 40 * s);
        }
        if (!isHitFrame()) {
            return null;
        }
        if (currentName.startsWith("corner_")) {
            String[] dirs = currentName.substring(7).split("_");
            return reach(dirs[0], cx, cy).union(reach(dirs[1], cx, cy));
        }
        return reach(facing, cx, cy);
    }

    Rectangle reach(String dir, int cx, int cy) {
        int s = scale;
        return switch (dir) {
            case "up" -> new Rectangle(cx - 12 * s, cy - 20 * s, 24 * s, 20 * s);
            case "down" -> new Rectangle(cx - 12 * s, cy, 24 * s, 20 * s);
            case "left" -> new Rectangle(cx - 20 * s, cy - 12 * s, 20 * s, 24 * s);
            default -> new Rectangle(cx, cy - 12 * s, 20 * s, 24 * s);
        };
    }

    // blocked if the shield is up n facing the side the hit came from
    // returns true if the hit got blocked
    boolean takeHit(int amount, int fromX, int fromY) {
        if (dead) {
            return false;
        }
        if (holdingBlock && currentName.startsWith("block_") && directionTo(fromX, fromY).equals(facing)) {
            return true;
        }
        hp = Math.max(0, hp - amount);
        if (hp == 0) {
            dead = true;
        }
        hurt();
        return false;
    }

    String directionTo(int px, int py) {
        Rectangle feet = hitbox();
        int dx = px - (int) feet.getCenterX();
        int dy = py - (int) feet.getCenterY();
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0 ? "left" : "right";
        }
        return dy < 0 ? "up" : "down";
    }

    // the knights feet - the bit that bumps into walls
    Rectangle hitbox() {
        return new Rectangle(x + 10 * scale, y + 24 * scale, 12 * scale, 8 * scale);
    }

    // updates the anim n goes back to idle when an action's done
    void update() {
        current.update();

        if (holdingBlock && currentName.startsWith("block_")) {
            return;
        }

        if (busy && current.isFinished()) {
            busy = false;
            facing = facingAfterAction;
            play("idle_" + facing);
        }
    }

    // draws the knight - 64px frames get shifted back 16px so he stays put
    void draw(Graphics g) {
        BufferedImage frame = current.getFrame();
        int size = frame.getWidth();
        int offset = (baseSize - size) / 2;

        int drawX = x + (offset + current.offsetX[current.currentFrame]) * scale;
        int drawY = y + (offset + current.offsetY[current.currentFrame]) * scale;
        g.drawImage(frame, drawX, drawY, size * scale, size * scale, null);

        HealthBar.draw(g, x + 8 * scale, y, 16 * scale, hp, maxHp);
    }
}
