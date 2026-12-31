package dev.ultimateblock.dbz;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Estado de combate sincronizado. */
public record Combat(int ki, boolean charging, int kame, int beam, int form, int tech, boolean flying, int burst) {
    public static final int MAX_KI = 1000;
    public static final Combat IDLE = new Combat(0, false, 0, 0, 0, 0, false, 0);

    public static final MapCodec<Combat> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("ki").forGetter(Combat::ki),
            Codec.INT.fieldOf("tech").forGetter(Combat::tech)
    ).apply(i, (ki, tech) -> new Combat(ki, false, 0, 0, 0, tech, false, 0)));

    public static final StreamCodec<RegistryFriendlyByteBuf, Combat> STREAM = StreamCodec.of(
            (b, c) -> { b.writeVarInt(c.ki); b.writeBoolean(c.charging); b.writeVarInt(c.kame); b.writeVarInt(c.beam);
                        b.writeVarInt(c.form); b.writeVarInt(c.tech); b.writeBoolean(c.flying); b.writeVarInt(c.burst); },
            b -> new Combat(b.readVarInt(), b.readBoolean(), b.readVarInt(), b.readVarInt(),
                    b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readVarInt()));
}
