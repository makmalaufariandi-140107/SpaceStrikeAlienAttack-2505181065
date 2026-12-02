package model;

import java.util.List;

public class VoidLeviathanBoss extends EnemyEntity {
    private double spiralAngle = 0;

    public VoidLeviathanBoss(double x, double y, double speedMult, int maxHp) {
        super("BOSS_VOID", "Void Leviathan", x, y, 110 * speedMult, 48 * speedMult, 58, maxHp, 650, true);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        if (y < 135) {
            y += vy * dt;
        } else {
            x += vx * dt;
            if (x < 95 || x > arenaWidth - 95) vx = -vx;
        }
        spiralAngle += dt * 3.2;
        fireCooldown -= dt;
    }

    @Override
    public void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles) {
        if (fireCooldown <= 0 && active) {
            fireCooldown = 1.15;
            for (int k = 0; k < 2; k++) {
                double ang = spiralAngle + k * Math.PI;
                outProjectiles.add(new EnemyProjectile(x, y + 30, Math.cos(ang) * 230, Math.sin(ang) * 230, 7));
            }
            double aim = Math.atan2(playerY - y, playerX - x);
            outProjectiles.add(new EnemyProjectile(x, y + 34, Math.cos(aim) * 290, Math.sin(aim) * 290, 7));
        }
    }
}