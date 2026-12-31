package dev.ultimateblock.dbz;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SenzuItem extends Item {
    public SenzuItem(Item.Properties properties) { super(properties); }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            Combat c = p.getData(DbzMod.COMBAT);
            p.setData(DbzMod.COMBAT, new Combat(Combat.MAX_KI, c.charging(), c.kame(), c.beam(),
                    c.form(), c.tech(), c.flying(), c.burst()));
            p.getItemInHand(hand).consume(1, p);
        }
        return InteractionResult.SUCCESS;
    }
}
