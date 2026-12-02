package controller;

import dao.PilotDAO;
import dao.ScoreDAO;
import exception.SaveStateCorruptedException;
import exception.ShooterDatabaseException;
import model.*;
import view.ShooterArenaPanel;
import view.SoundEffects;
import java.io.*;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ShooterController implements Runnable {
    private final ShooterGameModel model;
    private final ShooterArenaPanel arenaPanel;
    private final ScoreDAO scoreDAO = new ScoreDAO();
    private final PilotDAO pilotDAO = new PilotDAO();

    private volatile boolean running = false;
    private boolean scorePersisted = false;
    private Thread gameThread;

    private boolean leftPressed, rightPressed, upPressed, downPressed, firePressed;

    public ShooterController(ShooterGameModel model, ShooterArenaPanel arenaPanel) {
        this.model = model;
        this.arenaPanel = arenaPanel;
    }

    public void updateKeys(Set<Integer> pressedKeys, boolean mouseFire) {
        leftPressed = pressedKeys.contains(java.awt.event.KeyEvent.VK_A) || pressedKeys.contains(java.awt.event.KeyEvent.VK_LEFT);
        rightPressed = pressedKeys.contains(java.awt.event.KeyEvent.VK_D) || pressedKeys.contains(java.awt.event.KeyEvent.VK_RIGHT);
        upPressed = pressedKeys.contains(java.awt.event.KeyEvent.VK_W) || pressedKeys.contains(java.awt.event.KeyEvent.VK_UP);
        downPressed = pressedKeys.contains(java.awt.event.KeyEvent.VK_S) || pressedKeys.contains(java.awt.event.KeyEvent.VK_DOWN);
        firePressed = pressedKeys.contains(java.awt.event.KeyEvent.VK_SPACE) || mouseFire;
    }

    public void triggerNova() {
        if (model.activateNovaBomb()) {
            arenaPanel.spawnExplosion(model.getPlayerX(), model.getPlayerY(), true);
            SoundEffects.playNovaBomb();
        }
    }

    public void startLoop() {
        if (running) return;
        running = true;
        gameThread = new Thread(this, "SpaceStrikeGameLoop");
        gameThread.start();
    }

    public void stopLoop() {
        running = false;
        if (gameThread != null) {
            gameThread.interrupt();
        }
    }

    @Override
    public void run() {
        long lastNanos = System.nanoTime();
        while (running && !Thread.currentThread().isInterrupted()) {
            long now = System.nanoTime();
            double dt = Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
            lastNanos = now;

            model.stepSimulation(dt, leftPressed, rightPressed, upPressed, downPressed, firePressed);
            dispatchAudioAndParticles();
            arenaPanel.updateParticles(dt);

            if (model.isGameOver() && !scorePersisted) {
                scorePersisted = true;
                SoundEffects.playGameOver();
                persistEndSessionAsync();
            }

            SwingUtilities.invokeLater(arenaPanel::repaint);
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void dispatchAudioAndParticles() {
        if (model.consumeSfxLaser()) SoundEffects.playLaser();
        if (model.consumeSfxHit()) SoundEffects.playHit();
        if (model.consumeSfxPowerUp()) SoundEffects.playPowerUp();
        if (model.consumeSfxBossAlert()) SoundEffects.playBossAlert();
        if (model.consumeSfxWaveUp()) SoundEffects.playWaveClear();
        if (model.consumeSfxExplosion()) {
            arenaPanel.spawnExplosion(model.getLastExplosionX(), model.getLastExplosionY(), model.isLastExplosionBoss());
            SoundEffects.playExplosion(model.isLastExplosionBoss());
        }
    }

    private void persistEndSessionAsync() {
        Thread dbThread = new Thread(() -> {
            try {
                pilotDAO.upsertPilot(model.getCallsign(), model.getDifficultyMode());
                scoreDAO.insertScore(new ScoreEntry(model.getCallsign(), model.getDifficultyMode(), model.getWave(), model.getScore()));
            } catch (ShooterDatabaseException ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(arenaPanel, ex.getMessage(), "Info Basis Data", JOptionPane.INFORMATION_MESSAGE));
            }
        });
        dbThread.setDaemon(true);
        dbThread.start();
    }

    public void exportSaveToCsv(File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("META," + model.getCallsign() + "," + model.getDifficultyMode() + "," +
                       model.getWave() + "," + model.getScore() + "," + model.getPlayerHp() + "," +
                       model.getNovaBombs() + "," + (model.isShieldActive() ? 1 : 0) + "," +
                       model.getPlayerX() + "," + model.getPlayerY());
            for (EnemyEntity e : model.getEnemies()) {
                pw.println("ENEMY," + e.getCode() + "," + e.getX() + "," + e.getY() + "," + e.getHp());
            }
        }
    }

    public ShooterGameModel importSaveFromCsv(File file) throws SaveStateCorruptedException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String meta = br.readLine();
            if (meta == null || !meta.startsWith("META,")) {
                throw new SaveStateCorruptedException("Header berkas simpanan tidak sesuai.", null);
            }
            String[] m = meta.split(",");
            ShooterGameModel restored = new ShooterGameModel(m[1], m[2]);
            restored.setupWave(Integer.parseInt(m[3]));
            restored.setScore(Integer.parseInt(m[4]));
            restored.setPlayerHp(Integer.parseInt(m[5]));
            restored.setNovaBombs(Integer.parseInt(m[6]));
            restored.setShieldActive("1".equals(m[7]));
            restored.setPlayerPosition(Double.parseDouble(m[8]), Double.parseDouble(m[9]));
            restored.getEnemies().clear();

            EnemyFactory factory = new EnemyFactory();
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if ("ENEMY".equals(parts[0]) && parts.length >= 5) {
                    EnemyEntity e = factory.createFromCode(
                            parts[1],
                            Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3]),
                            Integer.parseInt(parts[4]),
                            restored.getEnemySpeedMultiplier(),
                            restored.getWave()
                    );
                    restored.getEnemies().add(e);
                }
            }
            return restored;
        } catch (Exception ex) {
            throw new SaveStateCorruptedException("Berkas simpanan rusak atau tidak bisa dibaca.", ex);
        }
    }

    public List<ScoreEntry> fetchLeaderboard() throws ShooterDatabaseException {
        return scoreDAO.getTopScores(10);
    }
}