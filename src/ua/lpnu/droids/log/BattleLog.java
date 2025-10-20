package ua.lpnu.droids.log;

import java.util.*;

public class BattleLog {
    public final List<BattleEvent> events = new ArrayList<>();
    public String mode; // DUEL / TEAM
    public String arena = "DEFAULT";
    public String teamAName = "A";
    public String teamBName = "B";
    public String winner;
    public long seed;
}
