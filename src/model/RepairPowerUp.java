package model;

public class RepairPowerUp extends PowerUpEntity {
    public RepairPowerUp(double x, double y) { super("REPAIR", "+", x, y); }

    @Override
    public void applyEffect(ShooterGameModel model) { model.healPlayer(30); }
}