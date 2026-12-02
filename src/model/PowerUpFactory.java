package model;

import java.util.Random;

public class PowerUpFactory {
    private final Random random = new Random();

    public PowerUpEntity createRandomPowerUp(double x, double y) {
        int pick = random.nextInt(3);
        if (pick == 0) return new TripleShotPowerUp(x, y);
        if (pick == 1) return new ShieldPowerUp(x, y);
        return new RepairPowerUp(x, y);
    }
}