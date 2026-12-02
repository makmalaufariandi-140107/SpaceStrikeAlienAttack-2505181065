package model;

import java.util.List;

public class NebulaBoss extends EnemyEntity {
    public NebulaBoss(double x, double y, double speedMult, int maxHp) {
        super("BOSS_NEBULA", "Nebula Overlord", x, y, 90 * speedMult, 42 * speedMult, 52, maxHp, 400, true);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        if (y < 125) {
            y += vy * dt;
        } else {
            x += vx * dt;
            if (x < 85 || x > arenaWidth - 85) vx = -vx;
        }
        fireCooldown -= dt;
    }

    @Override
    public void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles) {
        if (fireCooldown <= 0 && active) {
            fireCooldown = 1.45;
            double baseAngle = Math.PI / 2.0;
            for (int i = -2; i <= 2; i++) {
                double ang = baseAngle + i * 0.24;
                outProjectiles.add(new EnemyProjectile(x, y + 36, Math.cos(ang) * 240, Math.sin(ang) * 240, 7));
            }
        }
    }
}