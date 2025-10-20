package ua.lpnu.droids.combat;

import ua.lpnu.droids.domain.Droid;
import ua.lpnu.droids.log.*;
import ua.lpnu.droids.util.Rng;

public class DuelEngine {

    public BattleLog fight(Droid a, Droid b, Rng rng) {
        BattleLog log = new BattleLog();
        log.mode = "DUEL";

        int round = 1;
        boolean aTurn = a.getStats().speed >= b.getStats().speed; // швидший починає

        while (a.isAlive() && b.isAlive()) {
            if (aTurn && a.isAlive()) doAttack(log, round, a, b, rng);
            if (!aTurn && b.isAlive()) doAttack(log, round, b, a, rng);
            aTurn = !aTurn;
            if (!aTurn) round++; // після пари ходів — новий раунд
        }
        log.winner = a.isAlive() ? a.getName() : b.getName();
        return log;
    }

    private void doAttack(BattleLog log, int round, Droid attacker, Droid target, Rng rng) {
        int dealt = attacker.attack(target, rng);
        if (dealt == -1) {
            log.events.add(new BattleEvent(round, attacker.getName(), "MISS", target.getName(), 0, target.getStats().hp));
        } else if (dealt >= (1<<30)) {
            int pure = dealt & ~(1<<30);
            log.events.add(new BattleEvent(round, attacker.getName(), "CRIT", target.getName(), pure, target.getStats().hp));
        } else {
            log.events.add(new BattleEvent(round, attacker.getName(), "ATTACK", target.getName(), dealt, target.getStats().hp));
        }
    }
}
