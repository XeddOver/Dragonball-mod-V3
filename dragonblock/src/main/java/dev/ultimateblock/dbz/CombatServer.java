package dev.ultimateblock.dbz;

import java.util.Map;
import java.util.UUID;
import java.util.HashMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class CombatServer {
    private static final Map<UUID, InputPayload> INPUT = new HashMap<>();
    private static final Map<UUID, Boolean> LAST_TRANSFORM = new HashMap<>();
    private static final Map<UUID, Boolean> LAST_FLY = new HashMap<>();
    private static final ResourceLocation FORM = ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, "form");

    private CombatServer() {}

    public static void onInput(InputPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> INPUT.put(context.player().getUUID(), payload));
    }

    public static void forget(UUID id) {
        INPUT.remove(id);
        LAST_TRANSFORM.remove(id);
        LAST_FLY.remove(id);
    }

    public static void onAction(ActionPayload a, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            PlayerData d = player.getData(DbzMod.PLAYER_DATA);
            int v = a.value();
            if (a.action() == 0 && !d.hasRace() && v >= 0 && v < Race.values().length) {
                player.setData(DbzMod.PLAYER_DATA, PlayerData.start(Race.values()[v]));
                StatEffects.apply(player);
                player.setHealth(player.getMaxHealth());
            } else if (a.action() == 1 && v >= 0 && v < 3) {
                player.setData(DbzMod.LOOK, player.getData(DbzMod.LOOK).cycle(v));
            } else if (a.action() == 2 && v >= 0 && v < 4) {
                player.setData(DbzMod.PLAYER_DATA,
                        d.spend(new String[] {"fuerza", "defensa", "resistencia", "velocidad"}[v], 1));
                StatEffects.apply(player);
            } else if (a.action() == 3) {
                Combat c = player.getData(DbzMod.COMBAT);
                if (c.beam() > 0 || c.kame() > 0) return;
                int next = Math.floorMod(c.tech() + Integer.signum(v), Tech.ALL.length);
                player.setData(DbzMod.COMBAT, new Combat(c.ki(), c.charging(), 0, 0, c.form(), next, c.flying(), c.burst()));
            }
        });
    }

    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        InputPayload in = INPUT.getOrDefault(player.getUUID(), new InputPayload(false, false, false, false));
        Combat c = player.getData(DbzMod.COMBAT);
        PlayerData data = player.getData(DbzMod.PLAYER_DATA);
        ServerLevel level = (ServerLevel) player.level();
        Tech tech = Tech.ALL[Math.floorMod(c.tech(), Tech.ALL.length)];

        int ki = c.ki();
        int kame = c.kame();
        int beam = Math.max(0, c.beam() - 1);
        int form = c.form();
        int burst = Math.max(0, c.burst() - 1);
        boolean flying = c.flying();
        boolean charging = in.charge() && !in.fire() && beam == 0;

        if (charging) {
            ki = Math.min(Combat.MAX_KI, ki + 4);
            if (player.tickCount % 25 == 0) sound(level, player, DbzContent.CHARGE.get(), 1f);
        }
        boolean pressed = in.transform() && !LAST_TRANSFORM.getOrDefault(player.getUUID(), false);
        LAST_TRANSFORM.put(player.getUUID(), in.transform());
        if (pressed && data.hasRace()) {
            String[] forms = Forms.of(data.raza());
            int next = form + 1;
            if (next <= forms.length && data.nivel() >= Forms.LEVEL[next - 1] && ki >= 100) {
                form = next;
                burst = 30;
                sound(level, player, DbzContent.TRANSFORM.get(), 0.9f + form * 0.08f);
                player.displayClientMessage(Component.literal(forms[form - 1]), true);
            } else {
                form = 0;
            }
        }
        boolean flyPressed = in.fly() && !LAST_FLY.getOrDefault(player.getUUID(), false);
        LAST_FLY.put(player.getUUID(), in.fly());
        boolean freeFlight = player.isCreative() || player.isSpectator();
        if (flyPressed && data.hasRace() && !freeFlight) {
            flying = !flying && ki >= 50;
            setFlight(player, flying);
            if (flying) sound(level, player, DbzContent.FLY.get(), 1f);
        }
        if (player.tickCount % 4 == 0) ki = Math.max(0, ki - form * 2 - (flying ? 2 : 0));
        if (ki == 0) {
            form = 0;
            if (flying) {
                flying = false;
                setFlight(player, false);
            }
        }
        if (flying) {
            if (!player.getAbilities().mayfly) setFlight(player, true);
            player.fallDistance = 0;
        }

        if (in.fire() && beam == 0 && ki >= tech.cost() && data.hasRace()) {
            if (kame == 0) sound(level, player, DbzContent.AIM.get(), 1f);
            kame = Math.min(40, kame + 1);
        } else {
            if (kame >= tech.charge() && !in.fire()) {
                beam = 20;
                ki -= tech.cost();
                sound(level, player, DbzContent.FIRE.get(), 1f);
            }
            kame = 0;
        }
        if (beam > 0) damage(level, player, tech, tech.damage() + form * 2);

        setBonus(player, Attributes.ATTACK_DAMAGE, form * 3);
        setBonus(player, Attributes.ARMOR, form * 2);
        Combat next = new Combat(ki, charging, kame, beam, form, c.tech(), flying, burst);
        if (!next.equals(c)) player.setData(DbzMod.COMBAT, next);
    }

    private static void setFlight(ServerPlayer player, boolean on) {
        if (player.isCreative() || player.isSpectator()) return;
        player.getAbilities().mayfly = on;
        player.getAbilities().flying = on;
        player.onUpdateAbilities();
    }

    private static void setBonus(ServerPlayer player, Holder<Attribute> attribute, double value) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        if (value > 0) {
            instance.addOrUpdateTransientModifier(
                    new AttributeModifier(FORM, value, AttributeModifier.Operation.ADD_VALUE));
        } else {
            instance.removeModifier(FORM);
        }
    }

    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getData(DbzMod.COMBAT).ki() >= 100) {
            sound((ServerLevel) player.level(), player, DbzContent.JUMP.get(), 1f);
        }
    }

    private static void damage(ServerLevel level, ServerPlayer player, Tech tech, float amount) {
        Vec3 from = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = level.clip(new ClipContext(from, from.add(look.scale(tech.range())),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(from, end).inflate(1 + tech.radius()), e -> e != player && e.isAlive())) {
            if (target.getBoundingBox().inflate(tech.radius() * 0.6).clip(from, end).isPresent()) {
                target.hurtServer(level, player.damageSources().playerAttack(player), amount);
            }
        }
    }

    private static void sound(ServerLevel level, ServerPlayer p, SoundEvent sound, float pitch) {
        level.playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, 1f, pitch);
    }
}
