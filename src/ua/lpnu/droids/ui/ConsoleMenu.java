package ua.lpnu.droids.ui;

import ua.lpnu.droids.combat.DuelEngine;
import ua.lpnu.droids.combat.TeamBattleEngine;
import ua.lpnu.droids.domain.*;
import ua.lpnu.droids.domain.types.*;
import ua.lpnu.droids.io.BattleRecorder;
import ua.lpnu.droids.io.BattleReplayer;
import ua.lpnu.droids.log.BattleLog;
import ua.lpnu.droids.util.Ansi;
import ua.lpnu.droids.util.Rng;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class ConsoleMenu {
    private final List<Droid> pool = new ArrayList<>();
    private BattleLog lastLog;
    private final Scanner sc = new Scanner(System.in);

    public void run() {
        while (true) {
            System.out.println("\n" + Ansi.BOLD + "=== БИТВА ДРОЇДІВ ===" + Ansi.RESET);
            System.out.println("[1] Створити дроїда");
            System.out.println("[2] Показати список");
            System.out.println("[3] Бій 1×1");
            System.out.println("[4] Бій команда на команду");
            System.out.println("[5] Записати останній бій у файл");
            System.out.println("[6] Відтворити бій з файлу");
            System.out.println("[7] Показати збережені бої");
            System.out.println("[8] Відновити HP усім");
            System.out.println("[0] Вийти");
            System.out.print("Ваш вибір: ");
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1": createDroid(); break;
                    case "2": listDroids(); break;
                    case "3": duel(); break;
                    case "4": teamBattle(); break;
                    case "5": saveLast(); break;
                    case "6": replay(); break;
                    case "7": listSavedBattles(); break;
                    case "8": healAll(); break;
                    case "0": return;
                    default: System.out.println("Невірний вибір");
                }
            } catch (Exception ex) {
                System.out.println("Помилка: " + ex.getMessage());
            }
        }
    }

    private void createDroid() {
        System.out.println("Типи: 1) Assault  2) Tank  3) Sniper");
        System.out.print("Оберіть тип: ");
        String t = sc.nextLine().trim();
        System.out.print("Ім'я: ");
        String name = sc.nextLine().trim();
        Droid d;
        switch (t) {
            case "1": d = new AssaultDroid(name); break;
            case "2": d = new TankDroid(name); break;
            case "3": d = new SniperDroid(name); break;
            default: System.out.println("Невідомий тип"); return;
        }
        pool.add(d);
        System.out.println("Створено: " + d.describe());
    }

    private void listDroids() {
        if (pool.isEmpty()) { System.out.println("Список порожній"); return; }
        int i = 1;
        for (Droid d : pool) {
            Stats s = d.getStats();
            String bar = Ansi.bar(s.hp, s.maxHp, 20);
            System.out.printf(Locale.US,
                    "%2d) %-18s HP %s %3d/%3d  DMG %-2d  ACC %.0f%%  ARM %-2d  SPD %-2d%n",
                    i++, d.describe(), bar, s.hp, s.maxHp, s.damage, s.accuracy*100, s.armor, s.speed);
        }
    }

    private Droid pickFromPool(String prompt) {
        listDroids();
        if (pool.isEmpty()) return null;
        System.out.print(prompt + " (індекс): ");
        int idx = Integer.parseInt(sc.nextLine().trim());
        if (idx < 1 || idx > pool.size()) return null;
        return pool.get(idx - 1);
    }

    private void duel() {
        if (pool.size() < 2) { System.out.println("Створіть щонайменше 2 дроїди"); return; }
        Droid a = pickFromPool("Перший боєць");
        Droid b = pickFromPool("Другий боєць");
        if (a == null || b == null || a == b) { System.out.println("Невірний вибір"); return; }
        resetHp(a, b);
        long seed = System.currentTimeMillis();
        Rng rng = new Rng(seed);
        DuelEngine engine = new DuelEngine();
        BattleLog log = engine.fight(a, b, rng);
        log.seed = seed;
        renderLog(log);
        lastLog = log;
    }

    private void teamBattle() {
        if (pool.size() < 2) { System.out.println("Спершу створіть кілька дроїдів"); return; }

        Team A = new Team("Alpha");
        Team B = new Team("Beta");

        System.out.println("Формування команд: 1) Ручне  2) Рандом (поровну)  3) Рандом (за розміром)");
        System.out.print("> ");
        String mode = sc.nextLine().trim();

        long seed = System.currentTimeMillis();

        switch (mode) {
            case "1": {
                System.out.println("Введіть індекси через кому для Alpha:");
                listDroids();
                System.out.print("> ");
                String[] aIdx = sc.nextLine().trim().split(",");
                System.out.println("Тепер для Beta:");
                System.out.print("> ");
                String[] bIdx = sc.nextLine().trim().split(",");
                try { fillTeam(A, aIdx); fillTeam(B, bIdx); }
                catch (Exception e) { System.out.println("Невірні індекси"); return; }
                break;
            }
            case "2": {
                buildRandomSplit(A, B, seed);
                break;
            }
            case "3": {
                System.out.print("Розмір команди (к-сть дроїдів у кожній): ");
                int size = Integer.parseInt(sc.nextLine().trim());
                boolean ok = buildRandomFixed(A, B, size, seed);
                if (!ok) {
                    System.out.println("Недостатньо дроїдів у пулі для двох команд по " + size);
                    return;
                }
                break;
            }
            default:
                System.out.println("Невірний вибір");
                return;
        }

        if (!A.hasAlive() || !B.hasAlive()) { System.out.println("Команди порожні"); return; }

        // Показати склад команд
        printTeams(A, B);

        // reset HP
        for (Droid d : A.getMembers()) d.getStats().hp = d.getStats().maxHp;
        for (Droid d : B.getMembers()) d.getStats().hp = d.getStats().maxHp;

        Rng rng = new Rng(seed);
        System.out.println("Стратегія (RANDOM/LOWEST/ROUND): ");
        String strat = sc.nextLine().trim().toUpperCase(Locale.ROOT);
        TeamBattleEngine engine = new TeamBattleEngine();
        BattleLog log = engine.fight(A, B, rng, strat);
        log.seed = seed;
        renderLog(log);
        lastLog = log;
    }

    private void resetHp(Droid... ds) {
        for (Droid d : ds) d.getStats().hp = d.getStats().maxHp;
    }

    private void fillTeam(Team team, String[] idxs) {
        for (String s : idxs) {
            if (s.isBlank()) continue;
            int i = Integer.parseInt(s.trim());
            if (i < 1 || i > pool.size()) throw new IllegalArgumentException();
            team.add(pool.get(i - 1));
        }
    }

    private void renderLog(BattleLog log) {
        System.out.println("\n=== РЕЗУЛЬТАТИ БОЮ (" + log.mode + ") ===");
        for (var e : log.events) {
            String action = e.action;
            if ("MISS".equals(action)) action = Ansi.YELLOW + "MISS" + Ansi.RESET;
            if ("CRIT".equals(action)) action = Ansi.RED + "CRIT" + Ansi.RESET;
            System.out.printf("[R%02d] %-12s -> %-12s : %-5s %s (HP:%d)%n",
                    e.round, e.actor, e.target, action, e.delta > 0 ? ("" + e.delta) : "", e.targetHpAfter);
        }
        int fightIndex = getNextBattleIndexPreview();
        System.out.println(Ansi.BOLD + "WINNER: " + log.winner + Ansi.RESET + "  (бій " + fightIndex + ")\n");

    }
    // Отримує номер наступного файлу бою (бій_1, бій_2...) без створення
    private int getNextBattleIndexPreview() {
        File dir = new File("logs");
        if (!dir.exists()) return 1;
        int index = 1;
        while (new File(dir, "бій_" + index + ".log").exists()) {
            index++;
        }
        return index;
    }

    private void saveLast() throws IOException {
        if (lastLog == null) {
            System.out.println("Немає бою для збереження");
            return;
        }

        // створюємо папку "logs", якщо її ще нема
        File dir = new File("logs");
        if (!dir.exists()) dir.mkdir();

        // шукаємо наступний номер файлу
        int index = 1;
        while (new File(dir, "бій_" + index + ".log").exists()) {
            index++;
        }

        File file = new File(dir, "бій_" + index + ".log");

        new BattleRecorder().save(lastLog, file);
        System.out.println("Збережено у " + file.getPath());
    }

    private void replay() throws IOException {
        System.out.print("Файл для відтворення: ");
        String path = sc.nextLine().trim();
        new BattleReplayer().replay(new File(path));
    }

    // Перемішати копію пулу й розділити навпіл
    private void buildRandomSplit(Team A, Team B, long seed) {
        List<Droid> copy = new ArrayList<>(pool);
        Collections.shuffle(copy, new java.util.Random(seed));
        int mid = copy.size() / 2;
        for (int i = 0; i < copy.size(); i++) {
            (i < mid ? A : B).add(copy.get(i));
        }
    }

    // Зібрати випадкові команди фіксованого розміру без повторів
    private boolean buildRandomFixed(Team A, Team B, int size, long seed) {
        if (pool.size() < size * 2) return false;
        List<Droid> copy = new ArrayList<>(pool);
        Collections.shuffle(copy, new java.util.Random(seed));
        for (int i = 0; i < size; i++) A.add(copy.get(i));
        for (int i = size; i < size * 2; i++) B.add(copy.get(i));
        return true;
    }

    private void printTeams(Team A, Team B) {
        System.out.println("\nСклади команд:");
        System.out.println("Alpha:");
        for (Droid d : A.getMembers()) System.out.println("  - " + d.describe());
        System.out.println("Beta:");
        for (Droid d : B.getMembers()) System.out.println("  - " + d.describe());
        System.out.println();
    }
    private void listSavedBattles() {
        File dir = new File("logs");
        if (!dir.exists() || dir.listFiles() == null) {
            System.out.println("Немає збережених боїв");
            return;
        }

        File[] files = dir.listFiles((d, name) -> name.endsWith(".log"));
        if (files == null || files.length == 0) {
            System.out.println("Немає збережених боїв");
            return;
        }

        System.out.println("\n=== ЗБЕРЕЖЕНІ БОЇ ===");
        Arrays.sort(files, Comparator.comparing(File::getName));
        int i = 1;
        for (File f : files) {
            System.out.printf("%2d) %s%n", i++, f.getName());
        }

        // можеш одразу запропонувати вибір для replay
        System.out.print("\nВведіть номер бою для відтворення (0 — назад): ");
        String input = sc.nextLine().trim();
        if (input.equals("0") || input.isEmpty()) return;
        try {
            int index = Integer.parseInt(input);
            if (index < 1 || index > files.length) {
                System.out.println("Невірний номер");
                return;
            }
            new BattleReplayer().replay(files[index - 1]);
        } catch (Exception e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }
    private void healAll() {
        if (pool.isEmpty()) {
            System.out.println("Немає створених дроїдів");
            return;
        }
        for (Droid d : pool) {
            d.getStats().hp = d.getStats().maxHp;
        }
        System.out.println("Усі дроїди повністю відновлені!");
    }

}
