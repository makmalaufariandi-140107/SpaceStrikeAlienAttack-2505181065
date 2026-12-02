package model;

public class PilotProfile {
    private final int id;
    private final String callsign;
    private final String favoriteMode;

    public PilotProfile(int id, String callsign, String favoriteMode) {
        this.id = id;
        this.callsign = callsign;
        this.favoriteMode = favoriteMode;
    }

    public int getId() { return id; }
    public String getCallsign() { return callsign; }
    public String getFavoriteMode() { return favoriteMode; }
}