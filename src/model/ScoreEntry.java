package model;

public class ScoreEntry {
    private final String callsign;
    private final String difficultyMode;
    private final int waveReached;
    private final int score;

    public ScoreEntry(String callsign, String difficultyMode, int waveReached, int score) {
        this.callsign = callsign;
        this.difficultyMode = difficultyMode;
        this.waveReached = waveReached;
        this.score = score;
    }

    public String getCallsign() { return callsign; }
    public String getDifficultyMode() { return difficultyMode; }
    public int getWaveReached() { return waveReached; }
    public int getScore() { return score; }
}