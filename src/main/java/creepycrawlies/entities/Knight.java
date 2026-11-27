package creepycrawlies.entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;

import creepycrawlies.graphics.Animation;
import creepycrawlies.graphics.HealthBar;
import creepycrawlies.graphics.ImageLoader;
import creepycrawlies.world.Dungeon;

public class Knight {
    private final String folder = "Knight_Animations/";
    private final int baseSize = 32;
    private final int speed = 2;

    private final HashMap<String, Animation> animations = new HashMap<>();
    private Animation current;
    private String currentName = "";

    private int x;
    private int y;
    private final int scale;
    private String facing = "down";
    private boolean busy = false;
    private boolean holdingBlock = false;
    private String facingAfterAction = "";

    private final int maxHp = 100;
    private int hp = maxHp;
    private final int damage = 50;
    private boolean dead = false;
    private boolean hitLanded = false;

    // makes the knight n loads all his anims
    public Knight(int x, int y, int scale) {
        this.x = x;
        this.y = y;
        this.scale = scale;
        loadAnimations();
        play("idle_down");
    }

    // loads every strip from the Knight_Animations folder
    private void loadAnimations() {
        String[] directions = {"up", "down", "left", "right"};

        for (String dir : directions) {
            BufferedImage[] run = ImageLoader.loadStrip(folder + "01_Run/run_" + dir + ".png");
            BufferedImage[] block = ImageLoader.loadStrip(folder + "02_Block/block_" + dir + ".png");
            BufferedImage[] attack = ImageLoader.loadStrip(folder + "05_Original_Attacks/attack_" + dir + ".png");
            BufferedImage[] hurt = ImageLoader.loadStrip(folder + "03_Hurt/hurt_" + dir + ".png");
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
            BufferedImage[] slash = ImageLoader.loadStrip(folder + "06_Corner_Attacks/corner_slash_" + corner + ".png");
            animations.put("corner_" + corner, new Animation(slash, 6, false));
        }

        animations.put("spin", new Animation(ImageLoader.loadStrip(folder + "04_Spin/spin_attack.png"), 2, false));
    }

    // shoves back anim frames that were offset in their pngs
    private void fixAttackOffsets() {
        animations.get("attack_down").setOffsetY(new int[]{13, 11, 14});
        animations.get("attack_left").setOffsetX(new int[]{-8, -5, -5});
        animations.get("attack_right").setOffsetX(new int[]{8, 5, 5});
    }

    // swaps anim n restarts it if its new
    private void play(String name) {
        if (name.equals(currentName)) {
            return;
        }
        current = animations.get(name);
        currentName = name;
        current.reset();
    }

    // starts an action like an attack but skips it if ones already going
    private void startAction(String name, String endFacing) {
        if (busy) {
            return;
        }
        busy = true;
        hitLanded = false;
        facingAfterAction = endFacing;
        play(name);
    }

    // moves the knight but keeps action anims going while moving
    public void move(int dx, int dy, Dungeon dungeon) {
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
    private void turnAction() {
        String action = currentName.split("_")[0];
        if (!action.equals("block") && !action.equals("attack") && !action.equals("hurt")) {
            return;
        }

        String newName = action + "_" + facing;
        if (newName.equals(currentName)) {
            return;
        }

        Animation next = animations.get(newName);
        next.copyProgressFrom(current);
        current = next;
        currentName = newName;
        facingAfterAction = facing;
    }

    // normal poke attack whichever way hes facing
    public void attack() {
        startAction("attack_" + facing, facing);
    }

    // diagonal sweep n he ends up facing where the slash finishes
    public void cornerSlash(String corner) {
        String endFacing = switch (corner) {
            case "up_left" -> "left";
            case "up_right" -> "up";
            case "down_left" -> "down";
            default -> "right";
        };
        startAction("corner_" + corner, endFacing);
    }

    // shield up whichever way hes facing
    public void block() {
        holdingBlock = true;
        startAction("block_" + facing, facing);
    }

    // shield down when u let go of block
    public void stopBlock() {
        holdingBlock = false;
    }

    // 360 spin attack
    public void spin() {
        startAction("spin", facing);
    }

    // hurt anim in the facing dir - this one cuts off whatevers playing
    public void hurt() {
        busy = false;
        startAction("hurt_" + facing, facing);
    }

    // true on the frame an attack should actually do dmg
    private boolean isHitFrame() {
        boolean attacking = currentName.startsWith("attack_") || currentName.startsWith("corner_");
        return attacking && current.getCurrentFrame() == 1;
    }

    // area the current swing hits, or null if its not a hit frame / already hit something
    public Rectangle attackBox() {
        if (hitLanded) {
            return null;
        }
        int s = scale;
        int cx = x + 16 * s;
        int cy = y + 20 * s;

        if (currentName.equals("spin") && current.getCurrentFrame() > 0) {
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

    private Rectangle reach(String dir, int cx, int cy) {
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
    public boolean takeHit(int amount, int fromX, int fromY) {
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

    public String directionTo(int px, int py) {
        Rectangle feet = hitbox();
        int dx = px - (int) feet.getCenterX();
        int dy = py - (int) feet.getCenterY();
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0 ? "left" : "right";
        }
        return dy < 0 ? "up" : "down";
    }

    // the knights feet - the bit that bumps into walls
    public Rectangle hitbox() {
        return new Rectangle(x + 10 * scale, y + 24 * scale, 12 * scale, 8 * scale);
    }

    // updates the anim n goes back to idle when an action's done
    public void update() {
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
    public void draw(Graphics g) {
        BufferedImage frame = current.getFrame();
        int size = frame.getWidth();
        int offset = (baseSize - size) / 2;

        int drawX = x + (offset + current.getOffsetX()) * scale;
        int drawY = y + (offset + current.getOffsetY()) * scale;
        g.drawImage(frame, drawX, drawY, size * scale, size * scale, null);

        HealthBar.draw(g, x + 8 * scale, y, 16 * scale, hp, maxHp);
    }

    // stops the current swing hitting the same enemy again on later frames
    public void markHitLanded() {
        hitLanded = true;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean isDead() {
        return dead;
    }

    public int getDamage() {
        return damage;
    }

    public int getHp() {
        return hp;
    }

    public String getFacing() {
        return facing;
    }

    public String getCurrentAnimationName() {
        return currentName;
    }
}
