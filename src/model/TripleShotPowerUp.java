package model;

public class TripleShotPowerUp extends PowerUpEntity {
    public TripleShotPowerUp(double x, double y) { super("TRIPLE", "W", x, y); }

    @Override
    public void applyEffect(ShooterGameModel model) { model.activateTripleShot(8.0); }
}