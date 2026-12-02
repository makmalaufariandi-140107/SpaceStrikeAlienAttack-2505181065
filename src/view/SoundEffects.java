package view;

import java.util.Random;
import javax.sound.sampled.*;

/*
 * Dibantu AI: Synthesizer efek suara prosedural dan BGM loop terpisah untuk tembakan,
 * hit, ledakan bos, power-up, nova bomb, serta pergantian gelombang tanpa aset eksternal.
 */
public class SoundEffects {
    private static final float SAMPLE_RATE = 44100f;
    private static boolean sfxMuted = false;
    private static boolean bgmMuted = false;
    private static volatile boolean bgmRunning = false;
    private static Thread bgmThread;

    public static void setSfxMuted(boolean value) { sfxMuted = value; }
    public static boolean isSfxMuted() { return sfxMuted; }

    public static void setBgmMuted(boolean value) {
        bgmMuted = value;
        if (bgmMuted) {
            stopBgm();
        } else {
            startBgm();
        }
    }
    public static boolean isBgmMuted() { return bgmMuted; }

    public static synchronized void startBgm() {
        if (bgmMuted || bgmRunning) return;
        bgmRunning = true;
        bgmThread = new Thread(() -> {
            int[] melody = {220, 261, 329, 293, 220, 261, 392, 329};
            int idx = 0;
            while (bgmRunning && !bgmMuted && !Thread.currentThread().isInterrupted()) {
                int freq = melody[idx % melody.length];
                idx++;
                playToneBlocking(freq, 220, 0.08);
                try {
                    Thread.sleep(60);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            bgmRunning = false;
        }, "SpaceStrikeBgmWorker");
        bgmThread.setDaemon(true);
        bgmThread.start();
    }

    public static synchronized void stopBgm() {
        bgmRunning = false;
        if (bgmThread != null) {
            bgmThread.interrupt();
        }
    }

    public static void playLaser() { runSfxAsync(() -> sweep(960, 210, 85, 0.28, true)); }
    public static void playHit() { runSfxAsync(() -> sweep(260, 110, 65, 0.25, false)); }
    public static void playExplosion(boolean bigBoss) { runSfxAsync(() -> noiseBurst(bigBoss ? 620 : 280, bigBoss ? 0.55 : 0.40, 0.88)); }

    public static void playPowerUp() {
        runSfxAsync(() -> {
            sweep(523, 659, 75, 0.35, true);
            pause(15);
            sweep(784, 1046, 130, 0.38, true);
        });
    }

    public static void playNovaBomb() {
        runSfxAsync(() -> {
            sweep(140, 42, 240, 0.45, false);
            noiseBurst(450, 0.50, 0.85);
        });
    }

    public static void playBossAlert() {
        runSfxAsync(() -> {
            for (int i = 0; i < 2; i++) {
                sweep(620, 440, 140, 0.38, false);
                pause(40);
            }
        });
    }

    public static void playWaveClear() {
        runSfxAsync(() -> {
            int[] notes = {440, 554, 659, 880};
            for (int f : notes) {
                sweep(f, f, 95, 0.34, true);
                pause(20);
            }
        });
    }

    public static void playGameOver() {
        runSfxAsync(() -> {
            int[] notes = {392, 330, 262, 196};
            for (int f : notes) {
                sweep(f, f - 20, 180, 0.36, false);
                pause(25);
            }
        });
    }

    private static void playToneBlocking(double freq, int ms, double vol) {
        if (bgmMuted) return;
        int n = (int) ((ms / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double env = Math.sin(Math.PI * p);
            buf[i] = (byte) (Math.sin(phase) * env * vol * 127);
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
        }
        write(buf);
    }

    private static void runSfxAsync(Runnable r) {
        if (sfxMuted) return;
        Thread t = new Thread(r, "SpaceStrikeSfxWorker");
        t.setDaemon(true);
        t.start();
    }

    private static void sweep(double fStart, double fEnd, int ms, double vol, boolean sine) {
        int n = (int) ((ms / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double freq = fStart + (fEnd - fStart) * p;
            double env = 1.0 - p;
            double wave = sine ? Math.sin(phase) : Math.signum(Math.sin(phase));
            buf[i] = (byte) (wave * env * vol * 127);
            phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
        }
        write(buf);
    }

    private static void noiseBurst(int ms, double vol, double filterAlpha) {
        int n = (int) ((ms / 1000.0) * SAMPLE_RATE);
        byte[] buf = new byte[n];
        Random rand = new Random();
        double lp = 0;
        for (int i = 0; i < n; i++) {
            double p = (double) i / n;
            double env = Math.pow(1.0 - p, 1.6);
            double raw = rand.nextDouble() * 2.0 - 1.0;
            lp = lp * filterAlpha + raw * (1.0 - filterAlpha);
            buf[i] = (byte) (lp * 3.2 * env * vol * 127);
        }
        write(buf);
    }

    private static void write(byte[] buf) {
        AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
            line.open(fmt);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
        } catch (LineUnavailableException ignored) {
        }
    }

    private static void pause(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}