package dev.ultimateblock.dbz.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Zombie;

public class Saibaman extends Zombie {
    public Saibaman(EntityType<? extends Saibaman> type, Level level) { super(type, level); }
    /** Sin variantes bebé heredadas del zombi. */
    @Override public void setBaby(boolean baby) {}
    @Override protected boolean isSunSensitive() { return false; }
    @Override protected boolean convertsInWater() { return false; }
}
