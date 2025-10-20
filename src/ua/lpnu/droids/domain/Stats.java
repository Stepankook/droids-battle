package ua.lpnu.droids.domain;

public class Stats {
    public int maxHp;
    public int hp;
    public int damage;
    public double accuracy; // 0..1
    public int armor;       // плоске зниження шкоди
    public int speed;       // порядок ходу

    public Stats(int maxHp, int damage, double accuracy, int armor, int speed) {
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.damage = damage;
        this.accuracy = accuracy;
        this.armor = armor;
        this.speed = speed;
    }
}
