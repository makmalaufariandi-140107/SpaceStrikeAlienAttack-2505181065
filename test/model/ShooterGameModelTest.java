package model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ShooterGameModelTest {

    @Test
    public void testBoundaryPlayerPositionClampedWithinArena() {
        ShooterGameModel model = new ShooterGameModel("AKMAL", "VETERAN");
        model.stepSimulation(5.0, true, false, true, false, false);
        assertTrue(model.getPlayerX() >= 36.0);
        assertTrue(model.getPlayerY() >= 70.0);

        model.stepSimulation(5.0, false, true, false, true, false);
        assertTrue(model.getPlayerX() <= ShooterGameModel.ARENA_WIDTH - 36.0);
        assertTrue(model.getPlayerY() <= ShooterGameModel.ARENA_HEIGHT - 45.0);
    }

    @Test
    public void testBoundaryNovaBombWhenEmptyReturnsFalse() {
        ShooterGameModel model = new ShooterGameModel("AKMAL", "VETERAN");
        assertTrue(model.activateNovaBomb());
        assertTrue(model.activateNovaBomb());
        assertEquals(0, model.getNovaBombs());
        assertFalse(model.activateNovaBomb());
    }

    @Test
    public void testDirectHitDestroysEnemyAndIncreasesScore() {
        ShooterGameModel model = new ShooterGameModel("AKMAL", "VETERAN");
        model.getEnemies().clear();
        EnemyEntity drone = new AlienScoutDrone(400, 300, 1.0, 1);
        model.getEnemies().add(drone);

        model.getPlayerBullets().add(new PlayerProjectile(400, 300, 0, -500, 1));
        model.stepSimulation(0.016, false, false, false, false, false);

        assertFalse(drone.isActive());
        assertTrue(model.getScore() > 0);
        assertEquals(1, model.getComboCount());
    }

    @Test
    public void testShieldAbsorbsIncomingProjectileDamage() {
        ShooterGameModel model = new ShooterGameModel("AKMAL", "VETERAN");
        int initialHp = model.getPlayerHp();
        model.activateShield();
        assertTrue(model.isShieldActive());

        model.getEnemyBullets().add(new EnemyProjectile(model.getPlayerX(), model.getPlayerY(), 0, 100, 20));
        model.stepSimulation(0.016, false, false, false, false, false);

        assertFalse(model.isShieldActive());
        assertEquals(initialHp, model.getPlayerHp());
    }

    @Test
    public void testZeroHealthTriggersGameOverState() {
        ShooterGameModel model = new ShooterGameModel("AKMAL", "NIGHTMARE");
        model.setPlayerHp(10);
        model.getEnemyBullets().add(new EnemyProjectile(model.getPlayerX(), model.getPlayerY(), 0, 100, 25));

        model.stepSimulation(0.016, false, false, false, false, false);

        assertEquals(0, model.getPlayerHp());
        assertTrue(model.isGameOver());
        assertFalse(model.activateNovaBomb());
    }
}