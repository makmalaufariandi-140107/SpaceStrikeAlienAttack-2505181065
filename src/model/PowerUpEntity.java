package model;

public abstract class PowerUpEntity extends GameEntity {
    protected final String code;
    protected final String label;

    protected PowerUpEntity(String code, String label, double x, double y) {
        super(x, y, 0, 110, 15);
        this.code = code;
        this.label = label;
    }

    @Override
    public void update(double dt, int arenaWidth, int arenaHeight) {
        y += vy * dt;
        if (y > arenaHeight + 25) active = false;
    }

    public abstract void applyEffect(ShooterGameModel model);
    public String getCode() { return code; }
    public String getLabel() { return label; }
}