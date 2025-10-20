package ua.lpnu.droids.io;

import ua.lpnu.droids.log.BattleEvent;

import java.io.*;

public class BattleReplayer {
    public void replay(File file) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean inEvents = false;
            while ((line = br.readLine()) != null) {
                if (line.equals("events=")) { inEvents = true; continue; }
                if (!inEvents) continue;
                if (line.startsWith("winner=")) {
                    System.out.println("Winner: " + line.substring(7));
                    break;
                }
                BattleEvent e = BattleEvent.parse(line);
                String msg = String.format("[R%d] %s -> %s: %s %s (HP: %d)",
                        e.round, e.actor, e.target, e.action,
                        e.delta > 0 ? ("" + e.delta) : "", e.targetHpAfter);
                System.out.println(msg);
            }
        }
    }
}
