package model;

public class EnemyProjectile extends GameEntity {
    private final int damage;

    public EnemyProjectile(double x, double y, double vx, double vy, int damage) {
        super(x, y, vx, vy, 6);
        this.damage = damage;
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        x += vx * dt;
        y += vy * dt;
        if (y > arenaHeight + 25 || y < -25 || x < -25 || x > arenaWidth + 25) active = false;
    }

    public int getDamage() { return damage; }
}