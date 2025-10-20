package ua.lpnu.droids.log;

public class BattleEvent {
    public final int round;
    public final String actor;
    public final String action; // ATTACK / MISS / CRIT
    public final String target;
    public final int delta;     // величина шкоди/лікування
    public final int targetHpAfter;

    public BattleEvent(int round, String actor, String action, String target, int delta, int targetHpAfter) {
        this.round = round; this.actor = actor; this.action = action; this.target = target;
        this.delta = delta; this.targetHpAfter = targetHpAfter;
    }

    @Override public String toString() {
        return round + ";" + actor + ";" + action + ";" + target + ";" + delta + ";" + targetHpAfter;
    }

    public static BattleEvent parse(String line) {
        String[] p = line.split(";");
        return new BattleEvent(
                Integer.parseInt(p[0]), p[1], p[2], p[3], Integer.parseInt(p[4]), Integer.parseInt(p[5])
        );
    }
}
