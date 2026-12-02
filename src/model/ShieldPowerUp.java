package model;

public class ShieldPowerUp extends PowerUpEntity {
    public ShieldPowerUp(double x, double y) { super("SHIELD", "S", x, y); }

    @Override
    public void applyEffect(ShooterGameModel model) { model.activateShield(); }
}  