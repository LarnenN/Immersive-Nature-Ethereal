package com.immersive_nature.ethereal;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Immersive Nature: Ethereal (deco): pretty things for Immersive Nature. The flower crown with its many looks, the ice
 * sickle and the golden moss clumps, which were part of the main mod up to version 2.4.0. Torchflowers, pitcher plants
 * and spore blossoms that grow by themselves are data for the main mod: data/immersive_nature_ethereal/block_growths.
 */
@Mod(Ethereal.MOD_ID)
public class Ethereal {

    public static final String MOD_ID = "immersive_nature_ethereal";
    /** Items and data of the main mod are found by their names: nothing of its code is needed. */
    public static final String MAIN_MOD = "immersive_nature";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MOD_ID);

    public static final RegistryObject<Item> FLOWER_CROWN = ITEMS.register("flower_crown", FlowerCrownItem::new);

    public static final RegistryObject<Item> ICE_SICKLE = ITEMS.register("ice_sickle", () -> new SwordItem(
            new ForgeTier(1, 3, 8, 1, 10, BlockTags.NEEDS_STONE_TOOL, () -> Ingredient.of(ofMainMod("icicle"))),
            5, -1, new Item.Properties()));

    public static final RegistryObject<Item> GOLDEN_MOSS_CLUMP = ITEMS.register("golden_moss_clump", () -> new Item(
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationMod(0.6f).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1).build())));

    public static final RegistryObject<Item> ENCHANTED_GOLDEN_MOSS_CLUMP = ITEMS.register("enchanted_golden_moss_clump", () ->
            new EnchantedMossItem(new Item.Properties().rarity(Rarity.EPIC).food(new FoodProperties.Builder()
                    .nutrition(6).saturationMod(0.8f).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1600, 2), 1)
                    .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 300, 1), 1)
                    .effect(() -> new MobEffectInstance(MobEffects.WATER_BREATHING, 1600, 2), 1).build())));

    /** The petals falling from the crown: "" = the ordinary one, else the name of a look. */
    public static final Map<String, RegistryObject<SimpleParticleType>> PETALS = new LinkedHashMap<>();

    static {
        PETALS.put("", PARTICLES.register("azalea_flower", () -> new SimpleParticleType(false)));
        for (String look : FlowerCrownItem.LOOKS) {
            PETALS.put(look, PARTICLES.register("flower_" + look, () -> new SimpleParticleType(false)));
        }
    }

    /** Loot tables of the game to which ours of the same name in loot_tables/injects are added. */
    private static final Set<String> LOOT = Set.of("gameplay/hero_of_the_village/weaponsmith_gift",
            "chests/buried_treasure", "chests/shipwreck_treasure");

    public Ethereal() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        PARTICLES.register(modBus);
        modBus.addListener(Ethereal::setup);
        modBus.addListener(Ethereal::fillCreativeTabs);
        MinecraftForge.EVENT_BUS.addListener(Ethereal::onJoin);
        MinecraftForge.EVENT_BUS.addListener(Ethereal::onLootTable);
        MinecraftForge.EVENT_BUS.addListener(Ethereal::onMissingItems);
        if (FMLEnvironment.dist.isClient()) EtherealClient.init(modBus);
    }

    public static ResourceLocation res(String name) {
        return new ResourceLocation(MOD_ID, name);
    }

    private static Item ofMainMod(String name) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(MAIN_MOD, name));
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> ComposterBlock.COMPOSTABLES.put(FLOWER_CROWN.get(), 0.8f));
    }

    private static void fillCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            putAfter(event, Items.TRIDENT, ICE_SICKLE.get());
            event.getEntries().putBefore(new ItemStack(Items.LEATHER_HELMET), new ItemStack(FLOWER_CROWN.get()),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            putAfter(event, ofMainMod("moss_clump"), GOLDEN_MOSS_CLUMP.get());
            putAfter(event, GOLDEN_MOSS_CLUMP.get(), ENCHANTED_GOLDEN_MOSS_CLUMP.get());
        }
    }

    private static void putAfter(BuildCreativeModeTabContentsEvent event, Item neighbour, Item item) {
        event.getEntries().putAfter(new ItemStack(neighbour), new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    /** Bees fly after a player who wears the crown. */
    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Bee bee) bee.goalSelector.addGoal(3, new FollowCrownGoal(bee));
    }

    /** The ice sickle as a gift of a thankful weaponsmith, golden moss in treasure chests. */
    private static void onLootTable(LootTableLoadEvent event) {
        String table = event.getName().getPath();
        if (!event.getName().getNamespace().equals("minecraft") || !LOOT.contains(table)) return;
        ResourceLocation ours = res("injects/" + table.substring(table.lastIndexOf('/') + 1));
        event.getTable().addPool(LootPool.lootPool().add(LootTableReference.lootTableReference(ours)).build());
    }

    /** Our items in worlds from before, when they belonged to the main mod, become those of this one. */
    private static void onMissingItems(MissingMappingsEvent event) {
        for (var old : event.getMappings(Registries.ITEM, MAIN_MOD)) {
            for (var item : ITEMS.getEntries()) {
                if (item.getId().getPath().equals(old.getKey().getPath())) old.remap(item.get());
            }
        }
    }
}
