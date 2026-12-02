package model;

import java.util.List;

public abstract class EnemyEntity extends GameEntity {
    protected String code;
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int baseScore;
    protected double fireCooldown;
    protected boolean boss;

    protected EnemyEntity(String code, String name, double x, double y, double vx, double vy,
                          double radius, int hp, int baseScore, boolean boss) {
        super(x, y, vx, vy, radius);
        this.code = code;
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.baseScore = baseScore;
        this.boss = boss;
        this.fireCooldown = 1.2;
    }

    public abstract void shootPattern(double playerX, double playerY, List<EnemyProjectile> outProjectiles);

    public void applyDamage(int dmg) {
        hp -= dmg;
        if (hp <= 0) {
            hp = 0;
            active = false;
        }
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getBaseScore() { return baseScore; }
    public boolean isBoss() { return boss; }
}