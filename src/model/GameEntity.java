package model;

public abstract class GameEntity implements Collidable {
    protected double x;
    protected double y;
    protected double vx;
    protected double vy;
    protected double radius;
    protected boolean active = true;

    protected GameEntity(double x, double y, double vx, double vy, double radius) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.radius = radius;
    }

    public abstract void update(double dt, int arenaWidth, int arenaHeight);

    @Override
    public double getHitboxRadius() {
        return radius;
    }

    @Override
    public boolean collidesWith(double otherX, double otherY, double otherRadius) {
        return Math.hypot(x - otherX, y - otherY) < (radius + otherRadius);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}