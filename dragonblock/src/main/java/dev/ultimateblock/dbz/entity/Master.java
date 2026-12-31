package dev.ultimateblock.dbz.entity;

import dev.ultimateblock.dbz.DbzContent;
import dev.ultimateblock.dbz.DbzMod;
import dev.ultimateblock.dbz.Quest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Maestro de entrenamiento: entrega misiones y recompensas. */
public class Master extends PathfinderMob {
    public Master(EntityType<? extends Master> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8f));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            Quest q = p.getData(DbzMod.QUEST);
            if (q.done()) {
                p.setData(DbzMod.PLAYER_DATA, p.getData(DbzMod.PLAYER_DATA).gain(200));
                p.getInventory().add(new ItemStack(DbzContent.SENZU.get(), 3));
                p.setData(DbzMod.QUEST, new Quest(q.index() + 1, 0));
                p.displayClientMessage(Component.literal("Maestro: ¡Bien hecho! 200 XP y 3 semillas."), false);
                q = p.getData(DbzMod.QUEST);
            }
            p.displayClientMessage(Component.literal("Misión: " + Quest.NAMES[q.slot()]
                    + " (" + q.progress() + "/" + Quest.GOALS[q.slot()] + ")"), false);
        }
        return InteractionResult.SUCCESS;
    }
}
