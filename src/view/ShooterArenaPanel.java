package view;

import model.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.JPanel;

public class ShooterArenaPanel extends JPanel {
    private static class Spark {
        double x, y, vx, vy, life;
        Color color;
        Spark(double x, double y, double vx, double vy, double life, Color color) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.life = life; this.color = color;
        }
    }

    private ShooterGameModel model;
    private final CharacterSpriteRenderer renderer = new CharacterSpriteRenderer();
    private final List<Spark> sparks = new ArrayList<>();
    private final List<Point> stars = new ArrayList<>();
    private final Random rand = new Random();

    public ShooterArenaPanel(ShooterGameModel model) {
        this.model = model;
        setPreferredSize(new Dimension(ShooterGameModel.ARENA_WIDTH, ShooterGameModel.ARENA_HEIGHT));
        setBackground(new Color(8, 16, 32));
        for (int i = 0; i < 60; i++) {
            stars.add(new Point(rand.nextInt(ShooterGameModel.ARENA_WIDTH), rand.nextInt(ShooterGameModel.ARENA_HEIGHT)));
        }
    }

    public void setModel(ShooterGameModel model) {
        this.model = model;
        sparks.clear();
        repaint();
    }

    public void spawnExplosion(double x, double y, boolean big) {
        int total = big ? 40 : 16;
        Color[] palette = {new Color(255, 238, 88), new Color(255, 112, 67), new Color(100, 255, 218)};
        synchronized (sparks) {
            for (int i = 0; i < total; i++) {
                double ang = rand.nextDouble() * Math.PI * 2;
                double spd = 40 + rand.nextDouble() * (big ? 210 : 120);
                sparks.add(new Spark(x, y, Math.cos(ang) * spd, Math.sin(ang) * spd, 0.45, palette[i % palette.length]));
            }
        }
    }

    public void updateParticles(double dt) {
        for (Point p : stars) {
            p.y += (int) Math.round(90 * dt);
            if (p.y > ShooterGameModel.ARENA_HEIGHT) {
                p.y = 0;
                p.x = rand.nextInt(ShooterGameModel.ARENA_WIDTH);
            }
        }
        synchronized (sparks) {
            Iterator<Spark> it = sparks.iterator();
            while (it.hasNext()) {
                Spark s = it.next();
                s.x += s.vx * dt;
                s.y += s.vy * dt;
                s.life -= dt;
                if (s.life <= 0) it.remove();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(new Color(24, 52, 88));
        for (Point p : stars) g2.fillOval(p.x, p.y, 3, 7);

        for (PowerUpEntity pu : model.getPowerUps()) renderer.drawPowerUp(g2, pu);
        for (EnemyEntity e : model.getEnemies()) renderer.drawEnemy(g2, e);

        g2.setColor(new Color(100, 255, 218));
        for (PlayerProjectile b : model.getPlayerBullets()) {
            g2.fillRoundRect((int) b.getX() - 3, (int) b.getY() - 9, 6, 16, 4, 4);
        }

        g2.setColor(new Color(255, 82, 82));
        for (EnemyProjectile eb : model.getEnemyBullets()) {
            g2.fillOval((int) eb.getX() - 5, (int) eb.getY() - 5, 10, 10);
        }

        if (!model.isGameOver()) renderer.drawHero(g2, model);

        synchronized (sparks) {
            for (Spark s : sparks) {
                g2.setColor(s.color);
                g2.fillOval((int) s.x - 3, (int) s.y - 3, 6, 6);
            }
        }

        drawHud(g2);
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(new Color(10, 22, 42, 220));
        g2.fillRect(0, 0, ShooterGameModel.ARENA_WIDTH, 46);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("HP:", 16, 28);

        g2.setColor(new Color(55, 65, 85));
        g2.fillRoundRect(44, 15, 120, 16, 6, 6);
        g2.setColor(model.getPlayerHp() > 35 ? new Color(105, 240, 174) : new Color(255, 82, 82));
        double hpRatio = (double) model.getPlayerHp() / Math.max(1, model.getMaxHp());
        g2.fillRoundRect(44, 15, (int) (120 * hpRatio), 16, 6, 6);

        g2.setColor(new Color(100, 255, 218));
        g2.drawString("BOMB [B]: " + model.getNovaBombs(), 180, 28);

        g2.setColor(new Color(255, 213, 79));
        g2.drawString("SKOR: " + model.getScore() + " | WAVE " + model.getWave() + " | x" + Math.max(1, model.getComboCount()), 290, 28);

        g2.setColor(new Color(180, 210, 240));
        g2.drawString(model.getCallsign() + " [" + model.getDifficultyMode() + "]", 580, 28);

        if (model.isGameOver()) {
            g2.setColor(new Color(4, 9, 18, 205));
            g2.fillRect(0, 0, ShooterGameModel.ARENA_WIDTH, ShooterGameModel.ARENA_HEIGHT);
            g2.setColor(new Color(255, 82, 82));
            g2.setFont(new Font("SansSerif", Font.BOLD, 34));
            g2.drawString("GAME OVER", ShooterGameModel.ARENA_WIDTH / 2 - 110, ShooterGameModel.ARENA_HEIGHT / 2 - 20);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("Skor Akhir: " + model.getScore() + " — Klik 'Mulai Ulang' untuk bermain lagi",
                    ShooterGameModel.ARENA_WIDTH / 2 - 195, ShooterGameModel.ARENA_HEIGHT / 2 + 20);
        }
    }
}