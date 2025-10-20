package ua.lpnu.droids.domain;

import java.util.*;

public class Team {
    private final String name;
    private final List<Droid> members = new ArrayList<>();
    private int rrIndex = 0;

    public Team(String name) { this.name = name; }
    public String getName() { return name; }
    public List<Droid> getMembers() { return members; }
    public void add(Droid d) { members.add(d); }

    public boolean hasAlive() { return members.stream().anyMatch(Droid::isAlive); }

    public Droid lowestHpAlive() {
        return members.stream().filter(Droid::isAlive)
                .min(Comparator.comparingInt(o -> o.getStats().hp)).orElse(null);
    }

    public Droid roundRobinAlive() {
        int n = members.size();
        for (int i = 0; i < n; i++) {
            Droid d = members.get((rrIndex + i) % n);
            if (d.isAlive()) { rrIndex = (rrIndex + i + 1) % n; return d; }
        }
        return null;
    }
}
