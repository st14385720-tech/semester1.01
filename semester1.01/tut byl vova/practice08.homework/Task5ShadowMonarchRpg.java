package semester1.practice08.homework;

public class Task5ShadowMonarchRpg {
    private String name;
    private int level;
    protected int hp;
    protected int maxHp;
    protected int baseAttack;
    protected int defense;

    public Task5ShadowMonarchRpg(String name, int level, int maxHp, int baseAttack, int defense) {
        if (name != null && !name.isEmpty() && level > 0 && maxHp > 0 && baseAttack >= 0 && defense >= 0) {
            this.name = name;
            this.level = level;
            this.maxHp = maxHp;
            this.hp = maxHp;
            this.baseAttack = baseAttack;
            this.defense = defense;
        } else {
            throw new IllegalArgumentException("Неправильні характеристики!");
        }
    }

    public String getName() {
        return this.name;
    }

    public int getLevel() {
        return this.level;
    }

    public int getHp() {
        return this.hp;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public int getBaseAttack() {
        return this.baseAttack;
    }

    public int getDefense() {
        return this.defense;
    }

    public int takeDamage(int rawDamage) {
        int actual = Math.max(5, rawDamage - this.defense);
        this.hp = Math.max(0, this.hp - actual);
        return actual;
    }

    public int performAttack() {
        return this.baseAttack;
    }

    public boolean isAlive() {
        return this.hp > 0;
    }

    protected String buildHealthBar() {
        int filled = (int)((double)this.hp / (double)this.maxHp * (double)10.0F);
        String var10000 = "█".repeat(filled);
        return "[" + var10000 + "░".repeat(10 - filled) + "]";
    }

    public String toString() {
        String var10000 = this.name;
        return "DungeonEntity{name='" + var10000 + "', lvl=" + this.level + ", HP=" + this.buildHealthBar() + " " + this.hp + "/" + this.maxHp + ", ATK=" + this.baseAttack + ", DEF=" + this.defense + "}";
    }
}
