package model;

import java.util.*;

public class ShooterGameModel {
    public static final int ARENA_WIDTH = 820;
    public static final int ARENA_HEIGHT = 640;

    private final String callsign;
    private final String difficultyMode;
    private final EnemyFactory enemyFactory = new EnemyFactory();
    private final PowerUpFactory powerUpFactory = new PowerUpFactory();

    private double playerX = ARENA_WIDTH / 2.0;
    private double playerY = ARENA_HEIGHT - 95;
    private int playerHp = 100;
    private int maxHp = 100;
    private boolean shieldActive = false;
    private double tripleShotRemaining = 0.0;
    private int novaBombs = 2;

    private int score = 0;
    private int comboCount = 0;
    private int wave = 1;
    private int enemiesDefeatedInWave = 0;
    private boolean bossSpawnedInWave = false;
    private double spawnTimer = 0.0;
    private double fireCooldown = 0.0;
    private boolean gameOver = false;
    private String message = "Misi Space Strike dimulai! Tumpas invasi alien!";

    private final List<EnemyEntity> enemies = new ArrayList<>();
    private final List<PlayerProjectile> playerBullets = new ArrayList<>();
    private final List<EnemyProjectile> enemyBullets = new ArrayList<>();
    private final List<PowerUpEntity> powerUps = new ArrayList<>();
    private final Map<String, Integer> killBreakdown = new LinkedHashMap<>();

    private boolean sfxLaser, sfxHit, sfxExplosion, sfxPowerUp, sfxNova, sfxBossAlert, sfxWaveUp;
    private double lastExplosionX, lastExplosionY;
    private boolean lastExplosionBoss;

    public ShooterGameModel(String callsign, String difficultyMode) {
        this.callsign = callsign;
        this.difficultyMode = difficultyMode;
        if ("EASY".equalsIgnoreCase(difficultyMode)) {
            this.maxHp = 120;
            this.playerHp = 120;
            this.novaBombs = 3;
        } else if ("NIGHTMARE".equalsIgnoreCase(difficultyMode)) {
            this.maxHp = 85;
            this.playerHp = 85;
            this.novaBombs = 2;
        }
        setupWave(1);
    }

    public void setupWave(int targetWave) {
        this.wave = targetWave;
        this.enemiesDefeatedInWave = 0;
        this.bossSpawnedInWave = false;
        this.spawnTimer = 0.4;
        this.message = "Gelombang " + wave + " [" + difficultyMode + "] aktif!";
    }

    public double getEnemySpeedMultiplier() {
        switch (difficultyMode.toUpperCase()) {
            case "EASY": return 0.78 + (wave - 1) * 0.08;
            case "HARD": return 1.18 + (wave - 1) * 0.12;
            case "NIGHTMARE": return 1.35 + (wave - 1) * 0.14;
            default: return 1.0 + (wave - 1) * 0.10;
        }
    }

    private double getScoreMultiplier() {
        double modeMult = "NIGHTMARE".equalsIgnoreCase(difficultyMode) ? 1.5
                        : ("HARD".equalsIgnoreCase(difficultyMode) ? 1.25
                        : ("EASY".equalsIgnoreCase(difficultyMode) ? 0.8 : 1.0));
        double comboMult = 1.0 + Math.min(comboCount, 10) * 0.1;
        return modeMult * comboMult;
    }

    public void stepSimulation(double dt, boolean moveLeft, boolean moveRight, boolean moveUp, boolean moveDown, boolean firing) {
        sfxLaser = sfxHit = sfxExplosion = sfxPowerUp = sfxNova = sfxBossAlert = sfxWaveUp = false;
        if (gameOver) return;

        double moveSpeed = 310.0;
        if (moveLeft) playerX -= moveSpeed * dt;
        if (moveRight) playerX += moveSpeed * dt;
        if (moveUp) playerY -= moveSpeed * dt;
        if (moveDown) playerY += moveSpeed * dt;
        playerX = Math.max(36, Math.min(ARENA_WIDTH - 36, playerX));
        playerY = Math.max(70, Math.min(ARENA_HEIGHT - 45, playerY));

        if (tripleShotRemaining > 0) tripleShotRemaining = Math.max(0, tripleShotRemaining - dt);
        if (fireCooldown > 0) fireCooldown -= dt;
        if (firing && fireCooldown <= 0) {
            fireCooldown = 0.15;
            firePlayerWeapon();
        }

        updateSpawning(dt);
        updateEntities(dt);
        resolveCollisions();
        checkWaveProgression();
    }

    public void firePlayerWeapon() {
        if (gameOver) return;
        sfxLaser = true;
        playerBullets.add(new PlayerProjectile(playerX, playerY - 26, 0, -640, 1));
        if (tripleShotRemaining > 0) {
            playerBullets.add(new PlayerProjectile(playerX - 14, playerY - 18, -140, -610, 1));
            playerBullets.add(new PlayerProjectile(playerX + 14, playerY - 18, 140, -610, 1));
        }
    }

    public boolean activateNovaBomb() {
        if (gameOver || novaBombs <= 0) return false;
        novaBombs--;
        sfxNova = true;
        enemyBullets.clear();
        for (EnemyEntity e : enemies) {
            if (e.isActive()) {
                e.applyDamage(12);
                if (!e.isActive()) onEnemyDestroyed(e);
            }
        }
        enemies.removeIf(e -> !e.isActive());
        message = "NOVA BOMB meledak! Seluruh proyektil alien lenyap!";
        return true;
    }

    private void updateSpawning(double dt) {
        int neededBeforeBoss = 6 + wave * 2;
        boolean bossAlive = enemies.stream().anyMatch(e -> e.isActive() && e.isBoss());

        if (!bossSpawnedInWave && enemiesDefeatedInWave >= neededBeforeBoss && !bossAlive) {
            bossSpawnedInWave = true;
            EnemyEntity boss = enemyFactory.createBoss(wave, getEnemySpeedMultiplier(), ARENA_WIDTH);
            enemies.add(boss);
            sfxBossAlert = true;
            message = "PERINGATAN BOS: " + boss.getName() + " muncul!";
            return;
        }

        spawnTimer -= dt;
        if (spawnTimer <= 0 && !bossAlive) {
            spawnTimer = Math.max(0.45, 1.05 - wave * 0.06);
            enemies.add(enemyFactory.createRegularEnemy(wave, getEnemySpeedMultiplier(), ARENA_WIDTH));
        }
    }

    private void updateEntities(double dt) {
        for (PlayerProjectile b : playerBullets) b.update(dt, ARENA_WIDTH, ARENA_HEIGHT);
        for (EnemyProjectile eb : enemyBullets) eb.update(dt, ARENA_WIDTH, ARENA_HEIGHT);
        for (PowerUpEntity p : powerUps) p.update(dt, ARENA_WIDTH, ARENA_HEIGHT);

        for (EnemyEntity e : enemies) {
            e.update(dt, ARENA_WIDTH, ARENA_HEIGHT);
            e.shootPattern(playerX, playerY, enemyBullets);
        }

        playerBullets.removeIf(b -> !b.isActive());
        enemyBullets.removeIf(eb -> !eb.isActive());
        powerUps.removeIf(p -> !p.isActive());
        enemies.removeIf(e -> !e.isActive());
    }

    private void resolveCollisions() {
        for (PlayerProjectile b : playerBullets) {
            if (!b.isActive()) continue;
            for (EnemyEntity e : enemies) {
                if (e.isActive() && b.collidesWith(e.getX(), e.getY(), e.getHitboxRadius())) {
                    b.setActive(false);
                    e.applyDamage(b.getDamage());
                    sfxHit = true;
                    if (!e.isActive()) onEnemyDestroyed(e);
                    break;
                }
            }
        }

        for (EnemyProjectile eb : enemyBullets) {
            if (eb.isActive() && eb.collidesWith(playerX, playerY, 18)) {
                eb.setActive(false);
                damagePlayer(eb.getDamage());
            }
        }

        for (EnemyEntity e : enemies) {
            if (e.isActive() && e.collidesWith(playerX, playerY, 18)) {
                damagePlayer(20);
                if (!e.isBoss()) {
                    e.applyDamage(e.getHp());
                    onEnemyDestroyed(e);
                }
            }
        }

        for (PowerUpEntity p : powerUps) {
            if (p.isActive() && p.collidesWith(playerX, playerY, 20)) {
                p.setActive(false);
                p.applyEffect(this);
                sfxPowerUp = true;
                message = "Power-Up [" + p.getCode() + "] aktif!";
            }
        }
    }

    private void onEnemyDestroyed(EnemyEntity e) {
        comboCount++;
        enemiesDefeatedInWave++;
        score += (int) Math.round(e.getBaseScore() * getScoreMultiplier());
        killBreakdown.merge(e.getCode(), 1, Integer::sum);

        sfxExplosion = true;
        lastExplosionX = e.getX();
        lastExplosionY = e.getY();
        lastExplosionBoss = e.isBoss();

        if (e.isBoss() || comboCount % 4 == 0) {
            powerUps.add(powerUpFactory.createRandomPowerUp(e.getX(), e.getY()));
        }
    }

    private void damagePlayer(int dmg) {
        comboCount = 0;
        if (shieldActive) {
            shieldActive = false;
            sfxHit = true;
            message = "Perisai energi menahan serangan alien!";
            return;
        }
        playerHp -= dmg;
        sfxExplosion = true;
        lastExplosionX = playerX;
        lastExplosionY = playerY;
        if (playerHp <= 0) {
            playerHp = 0;
            gameOver = true;
            message = "Pesawat tempur hancur! Misi berakhir.";
        }
    }

    private void checkWaveProgression() {
        boolean bossAlive = enemies.stream().anyMatch(e -> e.isActive() && e.isBoss());
        if (bossSpawnedInWave && !bossAlive) {
            score += (int) Math.round(200 * getScoreMultiplier());
            sfxWaveUp = true;
            setupWave(wave + 1);
        }
    }

    public List<ScoreEntry> getSortedKillsSummary() {
        List<ScoreEntry> summary = new ArrayList<>();
        killBreakdown.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> summary.add(new ScoreEntry(callsign, difficultyMode, wave, entry.getValue())));
        return summary;
    }

    public void activateTripleShot(double seconds) { this.tripleShotRemaining = seconds; }
    public void activateShield() { this.shieldActive = true; }
    public void healPlayer(int amount) { this.playerHp = Math.min(maxHp, playerHp + amount); }

    public String getCallsign() { return callsign; }
    public String getDifficultyMode() { return difficultyMode; }
    public double getPlayerX() { return playerX; }
    public double getPlayerY() { return playerY; }
    public void setPlayerPosition(double x, double y) { this.playerX = x; this.playerY = y; }
    public int getPlayerHp() { return playerHp; }
    public void setPlayerHp(int hp) { this.playerHp = hp; }
    public int getMaxHp() { return maxHp; }
    public boolean isShieldActive() { return shieldActive; }
    public void setShieldActive(boolean active) { this.shieldActive = active; }
    public double getTripleShotRemaining() { return tripleShotRemaining; }
    public int getNovaBombs() { return novaBombs; }
    public void setNovaBombs(int bombs) { this.novaBombs = bombs; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getComboCount() { return comboCount; }
    public int getWave() { return wave; }
    public boolean isGameOver() { return gameOver; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<EnemyEntity> getEnemies() { return enemies; }
    public List<PlayerProjectile> getPlayerBullets() { return playerBullets; }
    public List<EnemyProjectile> getEnemyBullets() { return enemyBullets; }
    public List<PowerUpEntity> getPowerUps() { return powerUps; }
    public Map<String, Integer> getKillBreakdown() { return killBreakdown; }

    public boolean consumeSfxLaser() { return sfxLaser; }
    public boolean consumeSfxHit() { return sfxHit; }
    public boolean consumeSfxExplosion() { return sfxExplosion; }
    public boolean consumeSfxPowerUp() { return sfxPowerUp; }
    public boolean consumeSfxNova() { return sfxNova; }
    public boolean consumeSfxBossAlert() { return sfxBossAlert; }
    public boolean consumeSfxWaveUp() { return sfxWaveUp; }
    public double getLastExplosionX() { return lastExplosionX; }
    public double getLastExplosionY() { return lastExplosionY; }
    public boolean isLastExplosionBoss() { return lastExplosionBoss; }
}