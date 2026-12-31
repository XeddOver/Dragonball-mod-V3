package dev.ultimateblock.dbz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Misión actual del maestro y progreso. */
public record Quest(int index, int progress) {
    public static final Quest START = new Quest(0, 0);
    public static final String[] NAMES = {"Derrota 5 Saibaman", "Derrota 3 dinosaurios", "Derrota 12 Saibaman"};
    public static final String[] TARGETS = {"saibaman", "dinosaurio", "saibaman"};
    public static final int[] GOALS = {5, 3, 12};

    public static final MapCodec<Quest> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("index").forGetter(Quest::index),
            Codec.INT.fieldOf("progress").forGetter(Quest::progress)
    ).apply(i, Quest::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Quest> STREAM = StreamCodec.of(
            (b, q) -> { b.writeVarInt(q.index); b.writeVarInt(q.progress); },
            b -> new Quest(b.readVarInt(), b.readVarInt()));

    public int slot() { return index % NAMES.length; }
    public boolean done() { return progress >= GOALS[slot()]; }
}
