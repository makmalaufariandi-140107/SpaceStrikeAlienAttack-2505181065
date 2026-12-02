package model;

import java.util.List;

public class AlienScoutDrone extends EnemyEntity {
    private double phase = 0;

    public AlienScoutDrone(double x, double y, double speedMult, int hp) {
        super("DRONE", "Alien Scout Drone", x, y, 0, 95 * speedMult, 18, hp, 30, false);
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        phase += dt * 4.0;
        x += Math.sin(phase) * 110 * dt;
        y += vy * dt;
        x = Math.max(24, Math.min(arenaWidth - 24, x));
        if (y > arenaHeight + 30) active = false;
    }

    @Override
    public void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles) {
    }
}