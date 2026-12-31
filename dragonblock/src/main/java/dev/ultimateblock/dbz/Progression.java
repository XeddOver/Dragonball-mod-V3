package dev.ultimateblock.dbz;

/** Reglas puras (sin clases de Minecraft), comprobables fuera del juego. */
public final class Progression {
    public static final int MAX_LEVEL = 100;
    public static final int POINTS_PER_LEVEL = 3;

    private Progression() {}

    public static int xpForNext(int level) {
        return 40 + 20 * level;
    }

    /** Devuelve {nivel, xp sobrante, puntos ganados}. */
    public static int[] addXp(int level, int xp, int gained) {
        long total = (long) xp + Math.max(0, gained);
        int points = 0;
        while (level < MAX_LEVEL && total >= xpForNext(level)) {
            total -= xpForNext(level);
            level++;
            points += POINTS_PER_LEVEL;
        }
        if (level >= MAX_LEVEL) total = 0;
        return new int[] {level, (int) total, points};
    }

    public static long powerLevel(int level, int statSum) {
        return Math.round((10 + statSum) * (1 + level * 0.1));
    }
}
