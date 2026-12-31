package dev.ultimateblock.dbz;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record InputPayload(boolean charge, boolean fire, boolean transform, boolean fly) implements CustomPacketPayload {
    public static final Type<InputPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "input"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InputPayload> CODEC = StreamCodec.of(
            (b, p) -> { b.writeBoolean(p.charge); b.writeBoolean(p.fire); b.writeBoolean(p.transform); b.writeBoolean(p.fly); },
            b -> new InputPayload(b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readBoolean()));

    @Override
    public Type<InputPayload> type() { return TYPE; }
}
