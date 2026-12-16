package net.nathanthecraziest.spawnersplus.items;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.nathanthecraziest.spawnersplus.SpawnersPlus;
import net.nathanthecraziest.spawnersplus.items.custom.SpawnerSilencerItem;
import net.nathanthecraziest.spawnersplus.items.souls.ModSoulItem;

public class ModItems {

    public static final Item SPAWNER_FRAGMENT = registerItem("spawner_fragment", new Item(settings("spawner_fragment")));
    public static final Item ZOMBIE_SOUL = registerItem("zombie_soul", new ModSoulItem(settings("zombie_soul"), EntityTypes.ZOMBIE));
    public static final Item SKELETON_SOUL = registerItem("skeleton_soul", new ModSoulItem(settings("skeleton_soul"), EntityTypes.SKELETON));
    public static final Item SPIDER_SOUL = registerItem("spider_soul", new ModSoulItem(settings("spider_soul"), EntityTypes.SPIDER));
    public static final Item CAVE_SPIDER_SOUL = registerItem("cave_spider_soul", new ModSoulItem(settings("cave_spider_soul"), EntityTypes.CAVE_SPIDER));
    public static final Item BLAZE_SOUL = registerItem("blaze_soul", new ModSoulItem(settings("blaze_soul"), EntityTypes.BLAZE));
    public static final Item MAGMA_CUBE_SOUL = registerItem("magma_cube_soul", new ModSoulItem(settings("magma_cube_soul"), EntityTypes.MAGMA_CUBE));
    public static final Item SILVERFISH_SOUL = registerItem("silverfish_soul", new ModSoulItem(settings("silverfish_soul"), EntityTypes.SILVERFISH));
    public static final Item STRAY_SOUL = registerItem("stray_soul", new ModSoulItem(settings("stray_soul"), EntityTypes.STRAY));
    public static final Item WITHER_SKELETON_SOUL = registerItem("wither_skeleton_soul", new ModSoulItem(settings("wither_skeleton_soul"), EntityTypes.WITHER_SKELETON));
    public static final Item HUSK_SOUL = registerItem("husk_soul", new ModSoulItem(settings("husk_soul"), EntityTypes.HUSK));
    public static final Item DROWNED_SOUL = registerItem("drowned_soul", new ModSoulItem(settings("drowned_soul"), EntityTypes.DROWNED));
    public static final Item CREEPER_SOUL = registerItem("creeper_soul", new ModSoulItem(settings("creeper_soul"), EntityTypes.CREEPER));

    public static final Item SPAWNER_SILENCER = registerItem("spawner_silencer", new SpawnerSilencerItem(settings("spawner_silencer").rarity(Rarity.UNCOMMON)));
    private static Item.Properties settings(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SpawnersPlus.MOD_ID, name)));
    }
    private static Item registerItem(String name, Item item){
        return Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(SpawnersPlus.MOD_ID, name), item);
    }

    public static void registerModItems(){
        SpawnersPlus.LOGGER.debug("Registering Mod Items for " + SpawnersPlus.MOD_ID);
    }
}
