package dev.ultimateblock.dbz;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(DbzMod.MOD_ID)
public final class DbzMod {
    public static final String MOD_ID = "dbzblock";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    public static final Supplier<AttachmentType<PlayerData>> PLAYER_DATA = ATTACHMENTS.register(
            "player_data", () -> AttachmentType.builder(() -> PlayerData.EMPTY)
                    .serialize(PlayerData.CODEC)
                    .sync(ByteBufCodecs.fromCodecWithRegistries(PlayerData.CODEC.codec()))
                    .copyOnDeath()
                    .build());

    public static final Supplier<AttachmentType<Combat>> COMBAT = ATTACHMENTS.register(
            "combat", () -> AttachmentType.builder(() -> Combat.IDLE)
                    .serialize(Combat.CODEC)
                    .sync(Combat.STREAM)
                    .build());

    public static final Supplier<AttachmentType<Look>> LOOK = ATTACHMENTS.register(
            "look", () -> AttachmentType.builder(() -> Look.DEFAULT)
                    .serialize(Look.CODEC).sync(Look.STREAM).copyOnDeath().build());

    public static final Supplier<AttachmentType<Quest>> QUEST = ATTACHMENTS.register(
            "quest", () -> AttachmentType.builder(() -> Quest.START)
                    .serialize(Quest.CODEC).sync(Quest.STREAM).copyOnDeath().build());

    public DbzMod(IEventBus modBus) {
        DbzContent.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener((RegisterPayloadHandlersEvent event) -> event.registrar("1")
                .playToServer(InputPayload.TYPE, InputPayload.CODEC, CombatServer::onInput)
                .playToServer(ActionPayload.TYPE, ActionPayload.CODEC, CombatServer::onAction));
        NeoForge.EVENT_BUS.addListener(CombatServer::onJump);
        NeoForge.EVENT_BUS.addListener(CombatServer::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) ->
                CombatServer.forget(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(DbzCommands::register);
        NeoForge.EVENT_BUS.addListener(DbzMod::onLogin);
        NeoForge.EVENT_BUS.addListener(DbzMod::onRespawn);
        NeoForge.EVENT_BUS.addListener(DbzMod::onDeath);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StatEffects.apply(player);
            // El vuelo no se guarda en Combat, pero las habilidades vanilla sí: se retira al entrar
            if (!player.isCreative() && !player.isSpectator() && player.getAbilities().mayfly) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            if (!player.getData(PLAYER_DATA).hasRace()) {
                player.displayClientMessage(Component.literal("Pulsa M para elegir tu raza y tu aspecto"), false);
            }
        }
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StatEffects.apply(player);
            player.setHealth(player.getMaxHealth());
        }
    }

    /** XP por derrotar criaturas; las muertes de jugadores no puntúan para evitar granjas en PvP. */
    private static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || event.getEntity() instanceof net.minecraft.world.entity.player.Player) return;
        PlayerData before = player.getData(PLAYER_DATA);
        if (!before.hasRace()) return;
        PlayerData after = before.gain(Math.round(event.getEntity().getMaxHealth()));
        player.setData(PLAYER_DATA, after);
        Quest quest = player.getData(QUEST);
        if (!quest.done() && BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).getPath()
                .equals(Quest.TARGETS[quest.slot()])) {
            player.setData(QUEST, new Quest(quest.index(), quest.progress() + 1));
        }
        if (after.nivel() > before.nivel()) {
            player.displayClientMessage(Component.literal("¡Nivel " + after.nivel() + "!"), false);
        }
    }
}
