package ua.lpnu.droids.domain.types;

import ua.lpnu.droids.domain.Droid;
import ua.lpnu.droids.domain.Stats;

public class TankDroid extends Droid {
    public TankDroid(String name) {
        super(name, new Stats(40, 6, 0.80, 3, 8));
    }
}
