package ua.lpnu.droids.util;

import java.util.Random;

public class Rng {
    private final Random rnd;
    public Rng(long seed){ this.rnd = new Random(seed); }
    public double nextDouble(){ return rnd.nextDouble(); }
    public int nextInt(int bound ) { return rnd.nextInt(bound); }

}
