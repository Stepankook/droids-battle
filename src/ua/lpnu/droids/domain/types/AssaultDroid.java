package ua.lpnu.droids.domain.types;

import ua.lpnu.droids.domain.Droid;
import ua.lpnu.droids.domain.Stats;

public class AssaultDroid extends Droid {
    public AssaultDroid(String name) {
        super(name, new Stats(30, 9, 0.85, 1, 10));
    }
}
