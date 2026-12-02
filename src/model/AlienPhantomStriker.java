package model;

import java.util.List;

public class AlienPhantomStriker extends EnemyEntity {
    public AlienPhantomStriker(double x, double y, double speedMult, int hp) {
        super("PHANTOM", "Alien Interceptor", x, y, 0, 155 * speedMult, 20, hp, 60, false);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        y += vy * dt;
        fireCooldown -= dt;
        if (y > arenaHeight + 30) active = false;
    }

    @Override
    public void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles) {
        if (fireCooldown <= 0 && active) {
            fireCooldown = 1.6;
            double angle = Math.atan2(playerY - y, playerX - x);
            outProjectiles.add(new EnemyProjectile(x, y + 14, Math.cos(angle) * 280, Math.sin(angle) * 280, 7));
        }
    }
}