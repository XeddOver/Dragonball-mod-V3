package dev.ultimateblock.dbz;


/** Técnicas: coste de Ki, ticks de carga, daño por impacto, radio visual, color y alcance. */
public record Tech(String name, int cost, int charge, float damage, double radius, int color, int range) {
    public static final Tech[] ALL = {
        new Tech("Kamehameha", 200, 15, 6, 1.0, 0x30B0FF, 32),
        new Tech("Galick Gun", 200, 15, 6, 1.0, 0xA030E0, 32),
        new Tech("Final Flash", 450, 35, 12, 1.8, 0xFFE030, 40),
        new Tech("Masenko", 120, 8, 4, 0.7, 0xFF9020, 24),
        new Tech("Death Beam", 80, 3, 5, 0.3, 0xFF2860, 40),
        new Tech("Big Bang Attack", 300, 25, 9, 2.2, 0x60E0FF, 24),
        new Tech("Makankosappo", 260, 28, 10, 0.5, 0xC0FF40, 48),
    };
}
