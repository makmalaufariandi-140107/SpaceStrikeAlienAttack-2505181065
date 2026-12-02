package model;

public class PlayerProjectile extends GameEntity {
    private final int damage;

    public PlayerProjectile(double x, double y, double vx, double vy, int damage) {
        super(x, y, vx, vy, 5);
        this.damage = damage;
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        x += vx * dt;
        y += vy * dt;
        if (y < -20 || x < -20 || x > arenaWidth + 20) active = false;
    }

    public int getDamage() { return damage; }
}