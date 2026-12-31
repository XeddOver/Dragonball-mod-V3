package dev.ultimateblock.dbz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Aspecto elegido: peinado (0 = ninguno), color de pelo y color de aura (índices). */
public record Look(int hair, int hairColor, int aura) {
    public static final Look DEFAULT = new Look(0, 0, 0);
    public static final String[] HAIRS = {"Ninguno", "Puntas", "Melena", "Cresta"};
    public static final int[] COLORS = {0x151515, 0xFFD028, 0x3060E0, 0xD02828, 0xF0F0F0, 0x8030C0, 0x30B050};
    public static final int[] AURAS = {0x40C8FF, 0xFF4040, 0x60FF60, 0xC060FF, 0xFFFFFF};

    public static final MapCodec<Look> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("hair").forGetter(Look::hair),
            Codec.INT.fieldOf("hairColor").forGetter(Look::hairColor),
            Codec.INT.fieldOf("aura").forGetter(Look::aura)
    ).apply(i, Look::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Look> STREAM = StreamCodec.of(
            (b, l) -> { b.writeVarInt(l.hair); b.writeVarInt(l.hairColor); b.writeVarInt(l.aura); },
            b -> new Look(b.readVarInt(), b.readVarInt(), b.readVarInt()));

    public Look cycle(int part) {
        return new Look(part == 0 ? (hair + 1) % HAIRS.length : hair,
                part == 1 ? (hairColor + 1) % COLORS.length : hairColor,
                part == 2 ? (aura + 1) % AURAS.length : aura);
    }
}
