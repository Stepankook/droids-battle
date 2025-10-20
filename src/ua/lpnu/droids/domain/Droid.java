package ua.lpnu.droids.domain;

import ua.lpnu.droids.util.Rng;

public abstract class Droid {
    protected final String name;
    protected final Stats stats;

    protected Droid(String name, Stats stats) {
        this.name = name;
        this.stats = stats;
    }

    public String getName() { return name; }
    public Stats getStats() { return stats; }
    public boolean isAlive() { return stats.hp > 0; }

    /** Базова атака: перевірка влучання, плоска броня.
     *  Повертає -1 якщо промах; інакше фактичну шкоду.
     */
    public int attack(Droid target, Rng rng) {
        if (!target.isAlive()) return 0;
        boolean hit = rng.nextDouble() < stats.accuracy;
        if (!hit) return -1;
        int raw = stats.damage;
        int dealt = Math.max(0, raw - target.stats.armor);
        target.stats.hp = Math.max(0, target.stats.hp - dealt);
        return dealt;
    }

    public String describe() {
        return getClass().getSimpleName() + "(" + name + ")";
    }
}
