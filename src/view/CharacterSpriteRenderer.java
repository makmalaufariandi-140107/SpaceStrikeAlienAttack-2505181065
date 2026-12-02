package view;

import model.*;
import java.awt.*;
import java.util.Random;

public class CharacterSpriteRenderer {
    private final Random rand = new Random();

    public void drawHero(Graphics2D g2, ShooterGameModel model) {
        int cx = (int) model.getPlayerX();
        int cy = (int) model.getPlayerY();

        int flame = 12 + rand.nextInt(10);
        g2.setColor(new Color(255, 143, 0));
        g2.fillPolygon(new int[]{cx - 9, cx + 9, cx}, new int[]{cy + 20, cy + 20, cy + 20 + flame}, 3);

        g2.setColor(new Color(2, 136, 209));
        g2.fillPolygon(new int[]{cx, cx - 32, cx - 10, cx + 10, cx + 32},
                       new int[]{cy - 12, cy + 16, cy + 22, cy + 22, cy + 16}, 5);

        g2.setColor(new Color(236, 239, 241));
        g2.fillPolygon(new int[]{cx, cx - 11, cx - 8, cx + 8, cx + 11},
                       new int[]{cy - 30, cy + 4, cy + 22, cy + 22, cy + 4}, 5);

        g2.setColor(new Color(13, 71, 161));
        g2.fillOval(cx - 7, cy - 12, 14, 18);
        g2.setColor(new Color(255, 213, 79));
        g2.fillOval(cx - 4, cy - 8, 8, 8);
        g2.setColor(new Color(100, 255, 218));
        g2.fillRect(cx - 3, cy - 5, 6, 3);

        if (model.isShieldActive()) {
            g2.setColor(new Color(79, 195, 247, 130));
            g2.drawOval(cx - 38, cy - 36, 76, 72);
        }
    }

    public void drawEnemy(Graphics2D g2, EnemyEntity enemy) {
        int x = (int) enemy.getX();
        int y = (int) enemy.getY();
        String code = enemy.getCode();

        if ("DRONE".equals(code)) {
            g2.setColor(new Color(229, 57, 53));
            g2.fillPolygon(new int[]{x, x - 20, x, x + 20}, new int[]{y + 18, y - 12, y - 4, y - 12}, 4);
            g2.setColor(new Color(255, 238, 88));
            g2.fillOval(x - 4, y - 4, 8, 8);
        } else if ("PHANTOM".equals(code)) {
            g2.setColor(new Color(0, 188, 212));
            g2.fillPolygon(new int[]{x, x - 24, x, x + 24}, new int[]{y + 22, y - 14, y - 2, y - 14}, 4);
            g2.setColor(new Color(255, 82, 82));
            g2.fillOval(x - 4, y - 5, 8, 8);
        } else if ("GUNSHIP".equals(code)) {
            g2.setColor(new Color(142, 36, 170));
            g2.fillRoundRect(x - 25, y - 16, 50, 32, 10, 10);
            g2.setColor(new Color(255, 23, 68));
            g2.fillRect(x - 9, y - 5, 18, 7);
        } else if ("BOSS_NEBULA".equals(code)) {
            g2.setColor(new Color(106, 27, 154));
            g2.fillOval(x - 52, y - 42, 104, 84);
            g2.setColor(new Color(255, 202, 40));
            g2.fillOval(x - 18, y - 10, 12, 12);
            g2.fillOval(x + 6, y - 10, 12, 12);
            drawBossHpBar(g2, x, y - 56, enemy.getHp(), enemy.getMaxHp(), new Color(255, 171, 0));
        } else if ("BOSS_VOID".equals(code)) {
            g2.setColor(new Color(183, 28, 28));
            g2.fillPolygon(new int[]{x, x - 64, x - 44, x + 44, x + 64},
                           new int[]{y + 48, y + 6, y - 44, y - 44, y + 6}, 5);
            g2.setColor(new Color(100, 255, 218));
            g2.fillRect(x - 22, y - 12, 14, 10);
            g2.fillRect(x + 8, y - 12, 14, 10);
            drawBossHpBar(g2, x, y - 58, enemy.getHp(), enemy.getMaxHp(), new Color(255, 23, 68));
        }
    }

    private void drawBossHpBar(Graphics2D g2, int x, int y, int hp, int maxHp, Color barColor) {
        int w = 120;
        g2.setColor(new Color(40, 40, 55));
        g2.fillRect(x - w / 2, y, w, 8);
        g2.setColor(barColor);
        g2.fillRect(x - w / 2, y, (int) (w * ((double) hp / Math.max(1, maxHp))), 8);
    }

    public void drawPowerUp(Graphics2D g2, PowerUpEntity p) {
        int x = (int) p.getX();
        int y = (int) p.getY();
        Color col = "TRIPLE".equals(p.getCode()) ? new Color(255, 193, 7)
                  : ("SHIELD".equals(p.getCode()) ? new Color(41, 182, 246) : new Color(102, 187, 106));
        g2.setColor(col);
        g2.fillOval(x - 14, y - 14, 28, 28);
        g2.setColor(Color.WHITE);
        g2.drawOval(x - 14, y - 14, 28, 28);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString(p.getLabel(), x - 5, y + 5);
    }
}