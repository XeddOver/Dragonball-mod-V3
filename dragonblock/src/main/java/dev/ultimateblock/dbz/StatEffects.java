package dev.ultimateblock.dbz;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Convierte los atributos del personaje en modificadores reales de Minecraft. */
public final class StatEffects {
    private StatEffects() {}

    public static void apply(ServerPlayer player) {
        PlayerData d = player.getData(DbzMod.PLAYER_DATA);
        if (!d.hasRace()) return;
        set(player, Attributes.ATTACK_DAMAGE, "fuerza", d.fuerza() * 0.15, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.ARMOR, "defensa", Math.min(20, d.defensa() * 0.2), AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.MAX_HEALTH, "resistencia", d.resistencia() * 0.5, AttributeModifier.Operation.ADD_VALUE);
        set(player, Attributes.MOVEMENT_SPEED, "velocidad", Math.min(1.0, d.velocidad() * 0.005),
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void set(ServerPlayer player, Holder<Attribute> attribute, String name,
                            double value, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, name);
        instance.addOrReplacePermanentModifier(new AttributeModifier(id, value, operation));
    }
}
