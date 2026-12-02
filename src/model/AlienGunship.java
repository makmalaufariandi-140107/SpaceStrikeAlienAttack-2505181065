package model;

import java.util.List;

public class AlienGunship extends EnemyEntity {
    public AlienGunship(double x, double y, double speedMult, int hp) {
        super("GUNSHIP", "Alien Cruiser", x, y, 65 * speedMult, 58 * speedMult, 24, hp, 75, false);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        x += vx * dt;
        y += vy * dt;
        if (x < 32 || x > arenaWidth - 32) vx = -vx;
        fireCooldown -= dt;
        if (y > arenaHeight + 35) active = false;
    }

    @Override
    public void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles) {
        if (fireCooldown <= 0 && active) {
            fireCooldown = 2.1;
            outProjectiles.add(new EnemyProjectile(x - 10, y + 18, 0, 250, 7));
            outProjectiles.add(new EnemyProjectile(x + 10, y + 18, 0, 250, 7));
        }
    }
}