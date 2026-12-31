package dev.ultimateblock.dbz;

import java.util.Locale;

/** Razas jugables con sus atributos iniciales: fuerza, defensa, resistencia, velocidad. */
public enum Race {
    SAIYAN(8, 4, 5, 5), HUMANO(5, 5, 6, 6), NAMEKIANO(4, 6, 9, 3), MAJIN(5, 8, 8, 1),
    FREEZER(7, 5, 3, 7), ANDROIDE(5, 9, 4, 4), KAIOSHIN(3, 4, 6, 9), DEMONIO(9, 3, 4, 6);

    public final int fuerza, defensa, resistencia, velocidad;

    Race(int fuerza, int defensa, int resistencia, int velocidad) {
        this.fuerza = fuerza;
        this.defensa = defensa;
        this.resistencia = resistencia;
        this.velocidad = velocidad;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
