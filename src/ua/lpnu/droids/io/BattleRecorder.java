package ua.lpnu.droids.io;

import ua.lpnu.droids.log.*;

import java.io.*;

public class BattleRecorder {
    public void save(BattleLog log, File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("version=1");
            pw.println("mode=" + log.mode);
            pw.println("arena=" + log.arena);
            pw.println("teamA=" + log.teamAName);
            pw.println("teamB=" + log.teamBName);
            pw.println("seed=" + log.seed);
            pw.println("events=");
            for (BattleEvent e : log.events) pw.println(e);
            pw.println("winner=" + log.winner);
        }
    }
}
