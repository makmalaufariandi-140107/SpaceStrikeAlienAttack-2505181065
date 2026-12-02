package model;

import java.util.Random;

/*
 * Dibantu AI: Factory Method untuk membuat variasi musuh alien dan bos sesuai gelombang
 * serta tingkat kesulitan tanpa mengulang logika instansiasi di controller atau view.
 */
public class EnemyFactory {
    private final Random random = new Random();

    public EnemyEntity createRegularEnemy(int wave, double speedMult, int arenaWidth) {
        double x = 50 + random.nextInt(Math.max(60, arenaWidth - 100));
        int hpScale = Math.max(1, wave / 2);
        int roll = random.nextInt(100);
        if (roll < 45) return new AlienScoutDrone(x, -25, speedMult, 2 + hpScale);
        if (roll < 78) return new AlienPhantomStriker(x, -25, speedMult, 3 + hpScale);
        return new AlienGunship(x, -30, speedMult, 5 + hpScale * 2);
    }

    public EnemyEntity createBoss(int wave, double speedMult, int arenaWidth) {
        double centerX = arenaWidth / 2.0;
        int bossHp = 45 + wave * 18;
        if ((wave / 2) % 2 == 1) return new NebulaBoss(centerX, -65, speedMult, bossHp);
        return new VoidLeviathanBoss(centerX, -70, speedMult, bossHp + 15);
    }

    public EnemyEntity createFromCode(String code, double x, double y, int hp, double speedMult, int wave) {
        switch (code) {
            case "GUNSHIP": return new AlienGunship(x, y, speedMult, hp);
            case "PHANTOM": return new AlienPhantomStriker(x, y, speedMult, hp);
            case "BOSS_NEBULA": return new NebulaBoss(x, y, speedMult, hp);
            case "BOSS_VOID": return new VoidLeviathanBoss(x, y, speedMult, hp);
            default: return new AlienScoutDrone(x, y, speedMult, hp);
        }
    }
}