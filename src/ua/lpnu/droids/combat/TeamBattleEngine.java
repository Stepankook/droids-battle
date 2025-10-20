package ua.lpnu.droids.combat;

import ua.lpnu.droids.domain.*;
import ua.lpnu.droids.log.*;
import ua.lpnu.droids.util.Rng;

import java.util.*;

public class TeamBattleEngine {

    public BattleLog fight(Team A, Team B, Rng rng, String targeting) {
        BattleLog log = new BattleLog();
        log.mode = "TEAM";
        log.teamAName = A.getName();
        log.teamBName = B.getName();

        int round = 1;
        while (A.hasAlive() && B.hasAlive()) {
            List<Droid> order = new ArrayList<>();
            for (Droid d : A.getMembers()) if (d.isAlive()) order.add(d);
            for (Droid d : B.getMembers()) if (d.isAlive()) order.add(d);
            order.sort(Comparator.comparingInt(o -> -o.getStats().speed));

            for (Droid actor : order) {
                if (!actor.isAlive()) continue;
                Team enemy = A.getMembers().contains(actor) ? B : A;
                Droid target = pickTarget(enemy, targeting, rng);
                if (target == null) continue;

                int dealt = actor.attack(target, rng);
                if (dealt == -1) {
                    log.events.add(new BattleEvent(round, actor.getName(), "MISS", target.getName(), 0, target.getStats().hp));
                } else if (dealt >= (1<<30)) {
                    int pure = dealt & ~(1<<30);
                    log.events.add(new BattleEvent(round, actor.getName(), "CRIT", target.getName(), pure, target.getStats().hp));
                } else {
                    log.events.add(new BattleEvent(round, actor.getName(), "ATTACK", target.getName(), dealt, target.getStats().hp));
                }
                if (!enemy.hasAlive()) break;
            }
            round++;
        }
        log.winner = A.hasAlive() ? A.getName() : B.getName();
        return log;
    }

    private Droid pickTarget(Team enemy, String targeting, Rng rng) {
        switch (targeting == null ? "RANDOM" : targeting.toUpperCase(Locale.ROOT)) {
            case "LOWEST": return enemy.lowestHpAlive();
            case "ROUND" : return enemy.roundRobinAlive();
            default:
                List<Droid> alive = new ArrayList<>();
                for (Droid d : enemy.getMembers()) if (d.isAlive()) alive.add(d);
                if (alive.isEmpty()) return null;
                return alive.get(rng.nextInt(alive.size()));
        }
    }
}
