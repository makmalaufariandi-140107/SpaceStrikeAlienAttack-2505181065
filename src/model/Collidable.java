package model;

public interface Collidable {
    double getHitboxRadius();
    boolean collidesWith(double otherX, double otherY, double otherRadius);
}