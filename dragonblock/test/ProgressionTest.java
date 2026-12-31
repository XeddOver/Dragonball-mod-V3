import dev.ultimateblock.dbz.*;

public class ProgressionTest {
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("OK " + name);
    }
    public static void main(String[] args) {
        check(Progression.addXp(1, 0, 59)[0] == 1, "no sube antes de tiempo");
        int[] r = Progression.addXp(1, 0, 60);
        check(r[0] == 2 && r[1] == 0 && r[2] == 3, "sube nivel y da 3 puntos");
        check(Progression.addXp(1, 0, 140)[0] == 3, "varios niveles de golpe");
        check(Progression.addXp(1, 0, Integer.MAX_VALUE)[0] == 100, "tope de nivel");
        check(Progression.addXp(5, 10, -50)[1] == 10, "XP negativa ignorada");
        check(Progression.powerLevel(1, 22) == 35, "poder de combate");
        check(Race.values().length == 8, "8 razas");
    }
}
