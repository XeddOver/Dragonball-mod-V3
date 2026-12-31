package dev.ultimateblock.dbz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Datos inmutables del personaje. raza vacía = todavía sin elegir. */
public record PlayerData(String raza, int nivel, int xp, int puntos,
                         int fuerza, int defensa, int resistencia, int velocidad) {

    public static final PlayerData EMPTY = new PlayerData("", 1, 0, 0, 0, 0, 0, 0);

    public static final MapCodec<PlayerData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("raza").forGetter(PlayerData::raza),
            Codec.INT.fieldOf("nivel").forGetter(PlayerData::nivel),
            Codec.INT.fieldOf("xp").forGetter(PlayerData::xp),
            Codec.INT.fieldOf("puntos").forGetter(PlayerData::puntos),
            Codec.INT.fieldOf("fuerza").forGetter(PlayerData::fuerza),
            Codec.INT.fieldOf("defensa").forGetter(PlayerData::defensa),
            Codec.INT.fieldOf("resistencia").forGetter(PlayerData::resistencia),
            Codec.INT.fieldOf("velocidad").forGetter(PlayerData::velocidad)
    ).apply(i, PlayerData::new));

    public boolean hasRace() {
        return !raza.isEmpty();
    }

    public static PlayerData start(Race r) {
        return new PlayerData(r.id(), 1, 0, 0, r.fuerza, r.defensa, r.resistencia, r.velocidad);
    }

    public PlayerData gain(int amount) {
        int[] r = Progression.addXp(nivel, xp, amount);
        return new PlayerData(raza, r[0], r[1], puntos + r[2], fuerza, defensa, resistencia, velocidad);
    }

    public PlayerData spend(String stat, int n) {
        if (n < 1 || n > puntos) return this;
        return new PlayerData(raza, nivel, xp, puntos - n,
                fuerza + (stat.equals("fuerza") ? n : 0),
                defensa + (stat.equals("defensa") ? n : 0),
                resistencia + (stat.equals("resistencia") ? n : 0),
                velocidad + (stat.equals("velocidad") ? n : 0));
    }

    public long power() {
        return Progression.powerLevel(nivel, fuerza + defensa + resistencia + velocidad);
    }
}
