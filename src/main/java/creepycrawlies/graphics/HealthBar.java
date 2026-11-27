package creepycrawlies.graphics;

import java.awt.Color;
import java.awt.Graphics;

public class HealthBar {
    public static void draw(Graphics g, int x, int y, int width, int hp, int maxHp) {
        int height = 5;
        g.setColor(Color.BLACK);
        g.fillRect(x - 1, y - 1, width + 2, height + 2);
        g.setColor(new Color(90, 20, 20));
        g.fillRect(x, y, width, height);
        g.setColor(new Color(60, 200, 80));
        g.fillRect(x, y, width * hp / maxHp, height);
    }
}
