package ua.lpnu.droids.domain.types;

import ua.lpnu.droids.domain.Droid;
import ua.lpnu.droids.domain.Stats;
import ua.lpnu.droids.util.Rng;

public class SniperDroid extends Droid {
    public SniperDroid(String name) {
        super(name, new Stats(22, 12, 0.90, 0, 11));
    }

    @Override
    public int attack(Droid target, Rng rng) {
        if (!target.isAlive()) return 0;
        boolean hit = rng.nextDouble() < stats.accuracy;
        if (!hit) return -1;
        boolean crit = rng.nextDouble() < 0.15; // 15% крит
        int raw = crit ? (int)Math.round(stats.damage * 1.5) : stats.damage;
        int dealt = Math.max(0, raw - target.getStats().armor);
        target.getStats().hp = Math.max(0, target.getStats().hp - dealt);
        // кодуємо крит у старшому біті, щоб логер знав
        return crit ? (dealt | (1<<30)) : dealt;
    }
}
