package dev.ultimateblock.dbz;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /dbz raza <raza> | /dbz stats | /dbz asignar <atributo> <puntos> */
public final class DbzCommands {
    private DbzCommands() {}

    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> race = Commands.literal("raza");
        for (Race r : Race.values()) {
            race.then(Commands.literal(r.id()).executes(c -> choose(c.getSource(), r)));
        }
        LiteralArgumentBuilder<CommandSourceStack> assign = Commands.literal("asignar");
        for (String stat : new String[] {"fuerza", "defensa", "resistencia", "velocidad"}) {
            assign.then(Commands.literal(stat)
                    .then(Commands.argument("puntos", IntegerArgumentType.integer(1))
                            .executes(c -> assign(c.getSource(), stat,
                                    IntegerArgumentType.getInteger(c, "puntos")))));
        }
        event.getDispatcher().register(Commands.literal("dbz")
                .then(race)
                .then(assign)
                .then(Commands.literal("stats").executes(c -> stats(c.getSource()))));
    }

    private static int choose(CommandSourceStack source, Race race) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (player.getData(DbzMod.PLAYER_DATA).hasRace()) {
            source.sendFailure(Component.literal("Ya elegiste tu raza."));
            return 0;
        }
        player.setData(DbzMod.PLAYER_DATA, PlayerData.start(race));
        StatEffects.apply(player);
        player.setHealth(player.getMaxHealth());
        return stats(source);
    }

    private static int assign(CommandSourceStack source, String stat, int n) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerData d = player.getData(DbzMod.PLAYER_DATA);
        if (!d.hasRace() || n > d.puntos()) {
            source.sendFailure(Component.literal("Elige raza primero o revisa tus puntos disponibles."));
            return 0;
        }
        player.setData(DbzMod.PLAYER_DATA, d.spend(stat, n));
        StatEffects.apply(player);
        return stats(source);
    }

    private static int stats(CommandSourceStack source) throws CommandSyntaxException {
        PlayerData d = source.getPlayerOrException().getData(DbzMod.PLAYER_DATA);
        String text = d.hasRace()
                ? "Raza: %s | Nivel %d (XP %d/%d) | Poder %d\nFuerza %d, Defensa %d, Resistencia %d, Velocidad %d | Puntos: %d"
                        .formatted(d.raza(), d.nivel(), d.xp(), Progression.xpForNext(d.nivel()), d.power(),
                                d.fuerza(), d.defensa(), d.resistencia(), d.velocidad(), d.puntos())
                : "Sin raza. Usa /dbz raza <nombre>";
        source.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
