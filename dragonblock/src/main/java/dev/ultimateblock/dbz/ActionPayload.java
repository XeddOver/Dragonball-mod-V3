package dev.ultimateblock.dbz;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** action: 0 raza, 1 aspecto, 2 atributo, 3 cambiar técnica. El servidor valida el valor. */
public record ActionPayload(int action, int value) implements CustomPacketPayload {
    public static final Type<ActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> CODEC = StreamCodec.of(
            (b, p) -> { b.writeVarInt(p.action); b.writeVarInt(p.value); },
            b -> new ActionPayload(b.readVarInt(), b.readVarInt()));

    @Override
    public Type<ActionPayload> type() { return TYPE; }
}
