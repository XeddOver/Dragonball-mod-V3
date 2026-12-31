package dev.ultimateblock.dbz;

import java.util.function.Supplier;
import dev.ultimateblock.dbz.entity.Dinosaur;
import dev.ultimateblock.dbz.entity.Master;
import dev.ultimateblock.dbz.entity.Saibaman;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class DbzContent {
    private DbzContent() {}

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, DbzMod.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DbzMod.MOD_ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, DbzMod.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DbzMod.MOD_ID);

    public static final Supplier<EntityType<Saibaman>> SAIBAMAN = entity("saibaman", Saibaman::new, MobCategory.MONSTER, 0.6f, 1.5f);
    public static final Supplier<EntityType<Dinosaur>> DINOSAUR = entity("dinosaurio", Dinosaur::new, MobCategory.MONSTER, 1.2f, 1.6f);
    public static final Supplier<EntityType<Master>> MASTER = entity("maestro", Master::new, MobCategory.MISC, 0.6f, 1.8f);

    public static final DeferredItem<Item> SENZU = ITEMS.registerItem("senzu", SenzuItem::new);
    public static final DeferredItem<Item> CRYSTAL = ITEMS.registerSimpleItem("cristal_ki");
    public static final DeferredItem<Item> DRAGON_BALL = ITEMS.registerSimpleItem("bola_dragon");

    static {
        ITEMS.registerItem("huevo_saibaman", p -> new SpawnEggItem(SAIBAMAN.get(), p));
        ITEMS.registerItem("huevo_dinosaurio", p -> new SpawnEggItem(DINOSAUR.get(), p));
        ITEMS.registerItem("huevo_maestro", p -> new SpawnEggItem(MASTER.get(), p));
        TABS.register("principal", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.dbzblock"))
                .icon(() -> new ItemStack(DRAGON_BALL.get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(e -> out.accept(e.get())))
                .build());
    }

    public static final Supplier<SoundEvent> JUMP = sound("jump");
    public static final Supplier<SoundEvent> CHARGE = sound("charge");
    public static final Supplier<SoundEvent> TRANSFORM = sound("transform");
    public static final Supplier<SoundEvent> AIM = sound("aim");
    public static final Supplier<SoundEvent> FIRE = sound("fire");
    public static final Supplier<SoundEvent> FLY = sound("fly");

    private static <T extends Entity> Supplier<EntityType<T>> entity(String name, EntityType.EntityFactory<T> factory,
            MobCategory category, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, category).sized(width, height)
                .build(ResourceKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, name))));
    }

    private static Supplier<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(DbzMod.MOD_ID, name)));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        TABS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SAIBAMAN.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.32).build());
            e.put(DINOSAUR.get(), Zombie.createAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ATTACK_DAMAGE, 8).build());
            e.put(MASTER.get(), PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 200).build());
        });
        bus.addListener((RegisterSpawnPlacementsEvent e) -> {
            e.register(SAIBAMAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
            e.register(DINOSAUR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        });
    }
}
